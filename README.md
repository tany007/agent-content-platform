# Signalforge Agent Content Platform

## Overview

Signalforge Agent Content Platform is the orchestration and business workflow service for an agent-driven content production system.

Its responsibility is to:

- accept and manage content missions
- track mission lifecycle and status
- start and manage workflow executions
- coordinate stage-by-stage agent execution
- collect agent output at workflow-level
- route completed work into approval
- publish approved content to downstream channels
- persist audit/history data in PostgreSQL
- expose the contract that the separate `agent-runtime` service must satisfy

In short:

- **this platform is the system of record and orchestration layer**
- **the agent-runtime is the execution engine for AI/agent stages**

The platform owns workflow state, approvals, publishing records, and mission state transitions.  
The runtime owns actual execution of agent stages such as research, fact-checking, and writing.

---

## High-Level Purpose

The project models a content pipeline where a content request goes through several stages:

1. **Mission is created**
2. **Workflow is started**
3. **Agent stages are executed**
    - `RESEARCH`
    - `FACT_CHECK`
    - `WRITING`
4. **Workflow completes**
5. **Mission enters approval**
6. **Mission is approved or rejected**
7. **Approved mission is published**
8. **Publishing status is tracked**
9. **Mission ends in final state such as `PUBLISHED` or `FAILED`**

This lets the platform separate:

- orchestration/business state
- persistence and auditability
- external agent execution
- approval workflow
- publishing workflow

---

## Technology Stack

- **Java 21**
- **Spring Boot**
- **Spring Data JPA / Hibernate**
- **PostgreSQL**
- **REST over HTTP**
- **JUnit + Spring Boot Test**
- **Testcontainers** for integration tests

---

## Repository Role in the Larger System

This repository is the **platform service**.

It communicates with a separate runtime component through an HTTP client abstraction:

- `AgentRuntimeClient`
- `HttpAgentRuntimeClient`

That means the platform does **not** execute agents directly.  
Instead, it sends an execution request to the agent-runtime and receives the result.

The other developer building the runtime should think of this platform as:

- the workflow owner
- the mission owner
- the lifecycle and status manager
- the caller/client of runtime execution endpoints

---

# Core Domain Concepts

## 1. Mission

A **mission** is the top-level business object representing a content objective or request.

Examples of mission behavior inferred from the current code and tests:

- created with title/objective
- transitions through statuses
- tied to workflows, approvals, and publishing records

Common mission lifecycle state observed in the project:

- `IN_PROGRESS`
- `WAITING_APPROVAL`
- `APPROVED`
- `REJECTED`
- `FAILED`
- `PUBLISHED`

### Mission responsibilities

- define what content is being produced
- act as the parent ID for workflow, approval, and publishing operations
- reflect business outcome of the end-to-end process

---

## 2. Workflow Execution

A **workflow execution** is a tracked attempt to process a mission through the content generation pipeline.

A mission can have multiple workflow executions over time, for example:

- first attempt fails
- second attempt succeeds

### Important workflow characteristics

- each execution has a unique ID
- tied to a `missionId`
- stores `attemptNumber`
- stores workflow status
- stores current stage
- stores timestamps
- stores text output returned from agent execution

### Current agent-executable stages

The workflow currently models these stages:

- `RESEARCH`
- `FACT_CHECK`
- `WRITING`

Non-agent workflow-related stages also exist conceptually:

- `APPROVAL`
- `PUBLISHING`

These are not agent-executed stages in the current implementation.

---

## 3. Approval

Approval is the human/business gate after content generation completes.

Observed flow:

- workflow completes
- mission becomes `WAITING_APPROVAL`
- approval record is created
- approval can be:
    - approved
    - rejected

### Approval outcomes

- if approved -> mission becomes `APPROVED`
- if rejected -> mission becomes `REJECTED`

This makes approval a distinct lifecycle phase between generation and publishing.

---

## 4. Publishing

Publishing records track downstream distribution of approved content.

The publishing service:

- only allows publishing when mission is already `APPROVED`
- creates a publishing record
- tracks publishing status transitions

Observed publishing states:

- `PENDING`
- `PUBLISHING`
- `PUBLISHED`
- `FAILED`

Publishing is tracked independently from mission, but mission status is updated as publishing progresses/fails/completes.

---

# Package Structure

The current package structure is organized around domain modules.

## Application bootstrap

- `io.tany.signalforge.platform`

Contains the main Spring Boot application entrypoint.

### Main class

- `SignalforgeApplication`

This bootstraps the Spring context and explicitly scans:

- `io.tany.signalforge.platform`
- `io.tany.signalforge.agent.runtime.client`

This second scan is important because the HTTP client implementation for agent-runtime lives outside the platform package tree.

---

## Agent runtime client integration

- `io.tany.signalforge.agent.runtime.client`

This package provides the integration boundary between platform and runtime.

### Key classes

- `AgentRuntimeClient`
- `HttpAgentRuntimeClient`
- runtime request/response DTOs

### Responsibilities

- define the interface the platform uses to invoke runtime
- package the execution request
- call runtime over HTTP
- map runtime response into platform-consumable DTOs
- convert HTTP/integration failures into platform exceptions

This package is effectively the runtime adapter layer.

---

## Mission module

- likely under `io.tany.signalforge.platform.mission`

Typical responsibilities:

- create mission
- fetch mission
- update mission state
- transition mission status during workflow, approval, and publishing

Although not all mission code is shown here, tests and service usage make it clear the mission module acts as the central aggregate/state manager.

---

## Workflow module

- `io.tany.signalforge.platform.workflow`

This handles workflow execution records and workflow lifecycle operations.

Likely sub-packages:

- `entity`
- `repository`
- `service`
- `dto`

### Key responsibilities

- start workflow
- get latest workflow by mission
- retry workflow attempts
- complete workflow
- fail workflow
- update workflow status
- persist workflow history

### Important classes

- `WorkflowExecution`
- `WorkflowService`
- `WorkflowServiceImpl`

---

## Agent workflow orchestration module

- `io.tany.signalforge.platform.agentworkflow`

This is distinct from the base workflow module.

The purpose of this module is to run **agent-driven stage execution** inside a workflow.

### Important classes

- `AgentWorkflowService`
- `AgentWorkflowServiceImpl`

### Responsibilities

- execute a specific workflow stage
- execute next stage
- retry a failed or selected stage
- call `AgentRuntimeClient`
- apply runtime response
- advance workflow to next stage
- fail workflow if runtime execution fails

This module is the core orchestration layer that bridges:

- persistent workflow state
- external runtime execution
- business state transitions

---

## Approval module

- likely under `io.tany.signalforge.platform.approval`

Responsibilities inferred from tests:

- create approval request
- approve by approval ID
- reject with comments
- fetch approval by mission ID
- move mission state accordingly

Approval is downstream of workflow completion.

---

## Publishing module

- `io.tany.signalforge.platform.publishing`

Likely sub-packages:

- `entity`
- `repository`
- `service`
- `dto`

### Important class shown

- `PublishingServiceImpl`

### Responsibilities

- create publish request
- enforce mission must be `APPROVED`
- track publishing status changes
- look up publishing by ID or mission/platform
- mark publishing in-progress, published, or failed
- update mission state on the final outcomes

---

## Common / shared

- likely `io.tany.signalforge.common.exception`
- likely contracts/enums packages

Responsibilities:

- domain exceptions
- shared enums
- workflow stage definitions
- mission/publishing/workflow status definitions

---

## Test support

Examples shown indicate dedicated test-support infrastructure, including:

- test configuration for mock runtime client
- PostgreSQL testcontainer base classes
- integration tests per module

This is useful for validating orchestration behavior independently of the real runtime.

---

# Architecture

## Architectural style

This project follows a modular layered architecture with domain-oriented packaging:

- **Controller/API layer** (implied though not shown here)
- **Service layer**
- **Persistence layer**
- **Integration client layer**
- **Shared contracts/enums/exceptions**

The most important architectural distinction is:

### Platform vs Runtime split

#### Platform owns
- mission state
- workflow execution history
- approval
- publishing
- retries/attempt tracking
- final business truth

#### Runtime owns
- execution of agent stages
- returning output/status for each stage execution

---

## Layer responsibilities

### 1. Service layer

Contains business logic and orchestration.

Examples:
- start workflow
- validate mission state before publishing
- advance stages
- transition mission/workflow states
- interpret runtime result

### 2. Repository layer

Persists entities such as:
- workflow executions
- publishing records
- likely missions
- likely approvals

### 3. Integration layer

`HttpAgentRuntimeClient` calls the external runtime service with a structured payload.

### 4. Persistence layer

JPA/Hibernate persists business entities into PostgreSQL.

---

# Data Model

## Workflow Execution Table

The `WorkflowExecution` entity makes the workflow persistence model clear.

### Fields

- `id` - unique execution ID
- `missionId` - parent mission identifier
- `attemptNumber` - workflow retry/attempt number
- `status` - workflow status
- `currentStage` - current stage in the pipeline
- `startedAt` - workflow start timestamp
- `completedAt` - workflow completion timestamp
- `output` - text output from runtime/agent result

### Constraint

A unique constraint exists on:

- `missionId`
- `attemptNumber`

This ensures each mission cannot have duplicate attempt numbers.

### Why this matters

This supports:
- workflow history
- retry visibility
- auditability
- deterministic lookup of latest attempt

---

## Likely additional tables

Based on service usage and tests, the platform almost certainly persists additional entities for:

### Missions
Expected fields include:
- ID
- title
- objective
- status
- created/updated timestamps

### Approvals
Expected fields include:
- approval ID
- mission ID
- status
- comments
- approved/rejected timestamps

### Published content
Expected fields include:
- publish ID
- mission ID
- platform
- status
- published timestamp

---

# Database

## Primary database

- **PostgreSQL**
- default local development config points to:
    - host: `localhost`
    - port: `5432`
    - database: `postgres`

## ORM configuration

The application uses:
- Spring Data JPA
- Hibernate
- PostgreSQL dialect
- `ddl-auto: update`

### Implications

For local development:
- schema is auto-updated by Hibernate
- convenient for iterative development

For production later:
- a migration tool such as Flyway or Liquibase would be better than `ddl-auto: update`

---

# Workflow and State Machine

## Mission lifecycle

The mission lifecycle currently looks approximately like this:

```text
CREATED -> IN_PROGRESS -> WAITING_APPROVAL -> APPROVED -> PUBLISHED
```

Failure/alternate branches:

```text
IN_PROGRESS -> FAILED WAITING_APPROVAL -> REJECTED APPROVED -> publishing failure -> FAILED
```

Exact initial status depends on the mission service implementation, but the transitions above are clearly supported by the current services/tests.

---

## Workflow lifecycle

A workflow execution typically transitions like:

```text
RUNNING -> COMPLETED RUNNING -> FAILED
```

Multiple attempts are supported:

```text
attempt 1 -> FAILED attempt 2 -> RUNNING/COMPLETED
```

---

## Agent stage progression

The current agent stage progression in `AgentWorkflowServiceImpl` is:

```text
RESEARCH -> FACT_CHECK -> WRITING -> workflow complete
```

When the final stage completes:
- the workflow is completed
- mission is moved to `WAITING_APPROVAL`

### Non-agent stages

These stages exist conceptually but are not executed via the runtime:

- `APPROVAL`
- `PUBLISHING`

---

# Runtime Integration Contract

This is the most important section for the developer building `agent-runtime`.

## Platform-side runtime client

The platform invokes runtime through this interface:

```java
AgentResponse executeAgent(UUID missionId, WorkflowStage stage, UUID workflowExecutionId);
```

This means runtime execution is always contextualized with:

- `missionId`
- `stage`
- `workflowExecutionId`

---

## HTTP endpoint currently called by the platform

The current HTTP client builds a request to:

```text
POST {agent.runtime.base.url}/agents/execute
```

Example fully resolved local URL:

```text
POST http://localhost:9000/agents/execute
```

---

## Request payload expected by runtime

The request DTO contains:

- `missionId`
- `agentType`
- `executionId`

### Shape

```json
{"missionId": " ", "agentType": "RESEARCH", "executionId": "  " }
```

### Notes

- `agentType` maps to the workflow stage
- current known values:
    - `RESEARCH`
    - `FACT_CHECK`
    - `WRITING`

---

## Response payload expected from runtime

The response is expected to map into `AgentResponse`.

From usage in platform logic, the response must contain at least:

- `missionId`
- `agentType`
- `executionId`
- `status`
- `output`

### Expected status values

The platform currently recognizes:

- `COMPLETED`
- `FAILED`

Status matching is normalized to uppercase.

### Example successful response

```json
{ "missionId": " ", "agentType": "RESEARCH", "executionId": "  ", "status": "COMPLETED", "output": "Research output text" }
```

### Example failed response

```json
{ "missionId": " ", "agentType": "RESEARCH", "executionId": "  ", "status": "FAILED", "output": "Reason for failure or validation issue"}
```


### Important runtime behavior requirement

If runtime returns a status other than `COMPLETED` or `FAILED`, the platform currently treats it as unsupported and marks the workflow as failed.

---

# End-to-End Data Flow

## 1. Mission creation

A user/system creates a mission.

Platform actions:
- persist mission
- assign mission ID
- set initial mission state

Output:
- mission record exists in DB

---

## 2. Workflow start

A workflow is started for a mission.

Platform actions:
- ensure no active running workflow already exists for the mission
- compute next attempt number
- mark mission `IN_PROGRESS`
- create workflow execution record
- initialize current stage as `RESEARCH`

Output:
- new workflow execution row
- mission becomes `IN_PROGRESS`

---

## 3. Stage execution via runtime

The platform executes a stage using `AgentWorkflowService`.

Platform actions:
- load latest workflow
- ensure workflow is `RUNNING`
- determine current/next stage
- save current stage to DB
- call runtime over HTTP

HTTP call:
- `POST /agents/execute`

Runtime actions:
- run the stage-specific agent
- return output and status

Platform response handling:
- if `COMPLETED`:
    - save output
    - advance to next stage
    - or complete workflow if last stage
- if `FAILED`:
    - mark workflow failed
    - update mission as failed
- if unsupported status or exception:
    - mark workflow failed

---

## 4. Workflow completion

When final stage completes (`WRITING`), the platform:

- marks workflow `COMPLETED`
- sets completion timestamp
- marks mission `WAITING_APPROVAL`

Output:
- workflow closed
- mission waiting for business approval

---

## 5. Approval

An approval record is created against the mission.

### Approve path
Platform actions:
- approval marked `APPROVED`
- mission marked `APPROVED`

### Reject path
Platform actions:
- approval marked `REJECTED`
- mission marked `REJECTED`

---

## 6. Publishing

Publishing can only begin for approved missions.

Platform actions on publish request:
- verify mission is `APPROVED`
- create published content record
- set publishing status `PENDING`

Further status transitions:
- `markPublishing(...)`
- `markPublished(...)`
- `markFailed(...)`

Mission transitions accordingly:
- on publish success -> mission `PUBLISHED`
- on publish failure -> mission `FAILED`

---

# Service Responsibilities

## WorkflowService

Handles high-level workflow execution lifecycle.

### Responsibilities
- start workflow
- fetch latest workflow
- update workflow status
- complete workflow
- fail workflow
- preserve workflow history by attempts

### Notes
Current implementation initializes workflows but does not itself execute stages.  
Stage execution is handled by `AgentWorkflowServiceImpl`.

---

## AgentWorkflowService

Handles stage-by-stage agent execution orchestration.

### Responsibilities
- execute explicit stage
- execute next stage
- retry stage
- validate workflow is in correct state
- interpret runtime response
- move to next stage or fail

This is the key platform service that the runtime will interact with indirectly through HTTP.

---

## PublishingService

Handles publishing record lifecycle.

### Responsibilities
- create publishing request
- enforce approval precondition
- query publishing records
- update publishing progress state
- synchronize mission status with publishing outcome

---

## MissionService

Used by multiple modules for status transitions.

### Observed responsibilities
- create mission
- get mission
- mark in progress
- mark waiting approval
- mark approved
- mark rejected
- mark failed
- mark published

MissionService is the central state transition authority across modules.

---

# API Surface

The actual controller classes were not included here, so the exact public REST endpoints of the platform are not listed with certainty.

However, the internal service API strongly suggests the platform likely exposes endpoints in these domains:

- missions
- workflows
- approvals
- publishing
- possibly agent workflow execution

If the next developer needs the platform-facing runtime integration only, the most important known API call is the outgoing one from platform to runtime:

## Outgoing call to runtime

### Execute agent stage

```http
POST /agents/execute Content-Type: application/json
```

#### Request body

```json
{ "missionId": " ", "agentType": "RESEARCH", "executionId": "  " }
```

#### Response body

```json
{ "missionId": " ", "agentType": "RESEARCH", "executionId": "  ", "status": "COMPLETED", "output": "..." }
```


---

# Error Handling Semantics

## Runtime call failures

`HttpAgentRuntimeClient` converts failures into `AgentExecutionException`, including:

- non-200/invalid responses
- HTTP client errors
- general runtime communication exceptions

The orchestration layer then marks workflow as failed.

## Unsupported runtime status

If runtime returns a status other than recognized values:
- workflow is marked failed
- mission is transitioned accordingly through workflow failure logic
- exception is raised

## Invalid business state examples

The platform rejects invalid flows such as:
- starting a second running workflow for the same mission
- publishing a mission that is not approved
- executing an agent stage when workflow is not `RUNNING`
- executing a stage out of order

---

# Test Strategy and What It Tells Us

The integration tests give a very clear picture of intended business flow.

## Confirmed business flows

### Workflow tests confirm:
- start workflow
- latest workflow lookup
- prevent duplicate running workflow
- fail workflow
- retry workflow with new attempt number
- complete workflow and move mission to waiting approval

### Approval tests confirm:
- create approval after workflow completion
- approve path moves mission to approved
- reject path moves mission to rejected

### Full flow test confirms:
- mission creation
- workflow start
- workflow completion
- approval creation and approval
- publishing creation
- publish finalization
- mission becomes published

---

# Expected Runtime Responsibilities

For the developer building `agent-runtime`, the platform currently expects the runtime to do the following:

## Required capabilities

1. Expose an HTTP endpoint:
    - `POST /agents/execute`

2. Accept:
    - mission ID
    - agent type/stage
    - execution ID

3. Execute stage-specific logic for:
    - `RESEARCH`
    - `FACT_CHECK`
    - `WRITING`

4. Return:
    - same mission/execution context
    - final status
    - output text

5. Use status values the platform can understand:
    - `COMPLETED`
    - `FAILED`

## Strongly recommended runtime behavior

- echo back identifiers from request
- keep output deterministic and debuggable
- include useful failure reasons in `output`
- return fast, explicit error payloads
- maintain logs keyed by `executionId`

---

# Configuration

## Database config

The platform is configured to use PostgreSQL via Spring datasource settings.

## Runtime base URL config

The platform expects:

```yaml
agent: runtime: base: url: [http://localhost:9000](http://localhost:9000)
```


This property is required by `HttpAgentRuntimeClient`.

---

# Local Development Notes

## What the platform needs to start

- PostgreSQL running locally
- correct datasource config
- runtime base URL configured
- runtime available if real stage execution is being invoked

## Tests

Integration tests use:
- Spring Boot test context
- test support configuration
- mocked runtime client
- PostgreSQL container support

This allows workflow/business logic to be tested even when a real runtime is not available.

---

# Known Design Observations

These are not blockers, but they are useful for future collaboration.

## 1. Platform and runtime are intentionally decoupled
Good separation of concerns:
- platform orchestrates
- runtime executes

## 2. Interface-based runtime dependency exists
`AgentRuntimeClient` is the right abstraction boundary.

## 3. Some services still depend on concrete runtime implementation
A better long-term pattern is to depend on `AgentRuntimeClient` everywhere instead of `HttpAgentRuntimeClient` directly.

## 4. Workflow output is currently stored as text
This is fine for early iterations, but richer structured outputs may eventually require:
- JSONB
- separate output tables
- artifact storage

## 5. Status contracts should stay stable
The runtime should avoid inventing new status values unless the platform is updated accordingly.

---

# Example End-to-End Sequence

```text
Client/User -> Platform: create mission Platform -> DB: save mission
Client/User -> Platform: start workflow Platform -> DB: save workflow execution (attempt 1, stage RESEARCH, RUNNING) Platform -> DB: mission = IN_PROGRESS
Platform -> Runtime: POST /agents/execute (RESEARCH) Runtime -> Platform: COMPLETED + output Platform -> DB: workflow currentStage = FACT_CHECK
Platform -> Runtime: POST /agents/execute (FACT_CHECK) Runtime -> Platform: COMPLETED + output Platform -> DB: workflow currentStage = WRITING
Platform -> Runtime: POST /agents/execute (WRITING) Runtime -> Platform: COMPLETED + output Platform -> DB: workflow = COMPLETED Platform -> DB: mission = WAITING_APPROVAL
Client/User -> Platform: create approval Client/User -> Platform: approve Platform -> DB: approval = APPROVED Platform -> DB: mission = APPROVED
Client/User -> Platform: publish Platform -> DB: publish record = PENDING
Publishing subsystem/operator -> Platform: mark published Platform -> DB: publish record = PUBLISHED Platform -> DB: mission = PUBLISHED
```

---

# Summary

Signalforge Agent Content Platform is the orchestration backbone for an agent-based content production system.

It provides:

- mission management
- workflow execution tracking
- stage orchestration
- integration with external agent runtime
- approval workflow
- publishing workflow
- persistent audit/history in PostgreSQL

The key contract for the upcoming runtime service is simple and important:

- accept stage execution requests from platform
- process `RESEARCH`, `FACT_CHECK`, `WRITING`
- return `COMPLETED` or `FAILED`
- include output and identifiers in the response

If the runtime honors that contract, the platform can manage the rest of the end-to-end lifecycle reliably.

