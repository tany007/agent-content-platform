package io.tany.signalforge.agent.runtime.client.dto;

import io.tany.signalforge.contracts.workflow.WorkflowStage;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResponse {
    private UUID missionId;
    private WorkflowStage agentType;
    private UUID executionId;
    private String status; // e.g., "COMPLETED", "FAILED"
    private String output;
    private String sources;
}
