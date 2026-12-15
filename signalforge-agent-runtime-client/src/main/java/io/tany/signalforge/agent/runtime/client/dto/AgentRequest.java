package io.tany.signalforge.agent.runtime.client.dto;

import io.tany.signalforge.contracts.workflow.WorkflowStage;
import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRequest {
    private UUID missionId;
    private WorkflowStage agentType; // e.g., "RESEARCH", "VALIDATION", "WRITER"
    private UUID executionId;
    private String input;
    private Map<String, Object> variables;
}
