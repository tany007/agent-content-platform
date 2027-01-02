package io.tany.signalforge.platform.agentworkflow.repository;

import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageExecution;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgentStageExecutionRepository extends JpaRepository<AgentStageExecution, UUID> {
    Optional<AgentStageExecution> findTopByWorkflowIdAndStageAndStatusOrderByAttemptNumberDesc(
            UUID workflowId, WorkflowStage stage, AgentStageStatus status);
    Optional<AgentStageExecution> findTopByWorkflowIdAndStageOrderByAttemptNumberDesc(UUID workflowId, WorkflowStage stage);
    boolean existsByWorkflowIdAndStatus(UUID workflowId, AgentStageStatus status);
    List<AgentStageExecution> findAllByMissionIdOrderByStartedAtAscAttemptNumberAsc(UUID missionId);
}
