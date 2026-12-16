# Workflow

A Workflow is the execution of a mission. It Orchestrates the execution of agents.

## The Workflow module should answer:

* What is running?
* What completed?
* What failed?
* Which stage is active?
* How long did it take?

## Flow Diagram

Mission
    │
    ▼
Research Agent
    │
    ▼
Fact Check Agent
    │
    ▼
Writer Agent
    │
    ▼
Approval
    │
    ▼
Publish


## How Workflow Interacts with Mission

*Imagine*:

Mission Created 
    │
    ▼
Workflow Started
    │
    ▼
Mission -> IN_PROGRESS

*Later*:

Workflow Completed
    │
    ▼
Mission -> WAITING_APPROVAL

*If the workflow fails*:

Workflow Failed
    │
    ▼
Mission -> FAILED

So Workflow Service will eventually update Mission status.

Once the Python agent runtime is integrated, then add:

`WorkflowStageExecution` 
to track:

Research Agent -> 12 sec
Fact Check Agent -> 5 sec
Writer Agent -> 18 sec

That's when stage-level execution data starts providing real value.