package io.tany.signalforge.agent.runtime.client;

import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.contracts.workflow.WorkflowStage;


import java.util.UUID;
import java.util.Map;

public interface AgentRuntimeClient {

    AgentResponse executeAgent(
            UUID missionId,
            WorkflowStage stage,
            UUID workflowExecutionId,
            String input,
            Map<String, Object> variables);
}
