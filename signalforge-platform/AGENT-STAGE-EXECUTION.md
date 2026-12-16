# Agent stage execution history

Each runtime invocation creates an `agent_stage_executions` row before the call. It stores the mission and workflow IDs, stage, attempt number, input JSON, status, output, error message and timestamps. The stage execution UUID is sent to the runtime as `executionId` for correlation.

Attempts are numbered per workflow and stage. A database lock on the workflow serializes attempt creation and prevents overlapping running stages. The start and finish records use independent transactions so runtime exceptions retain their history. Workflow execution still follows the existing stage sequence.

Read history with `GET /api/v1/workflow/{missionId}/stage-executions`. Results include all workflow attempts for that mission in chronological order. Unknown missions return an empty list.

The stored inputs and outputs may contain sensitive mission documents. Restrict access to the history endpoint and database in deployments. An abrupt process termination can leave a RUNNING row. Investigate the runtime invocation and reconcile the row and workflow state before starting another attempt.

The platform's existing Hibernate schema update setting creates the table. Production deployments should manage schema changes through migrations.