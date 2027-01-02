package io.tany.signalforge.platform.agentworkflow.service;

import io.tany.signalforge.agent.runtime.client.AgentRuntimeClient;
import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.common.exception.AgentExecutionException;
import io.tany.signalforge.common.exception.WorkflowNotFoundException;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import io.tany.signalforge.platform.workflow.repository.WorkflowRepository;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import io.tany.signalforge.platform.mission.service.MissionService;
import org.springframework.stereotype.Service;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageStatus;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AgentWorkflowServiceImpl implements AgentWorkflowService {

    private static final String AGENT_STATUS_COMPLETED = "COMPLETED";
    private static final String AGENT_STATUS_FAILED = "FAILED";

    private final WorkflowRepository workflowRepository;
    private final WorkflowService workflowService;
    private final AgentRuntimeClient agentRuntimeClient;
    private final MissionService missionService;
    private final AgentStageExecutionService stageExecutions;

    public AgentWorkflowServiceImpl(WorkflowRepository workflowRepository, WorkflowService workflowService,
                                    AgentRuntimeClient agentRuntimeClient, MissionService missionService,
                                    AgentStageExecutionService stageExecutions) {
        this.workflowRepository = workflowRepository;
        this.workflowService = workflowService;
        this.agentRuntimeClient = agentRuntimeClient;
        this.missionService = missionService;
        this.stageExecutions = stageExecutions;
    }

    @Override
    public AgentResponse executeStage(UUID missionId, WorkflowStage stage) {
        WorkflowExecution workflowExecution = getLatestWorkflowExecution(missionId);
        validateWorkflowIsRunning(workflowExecution, missionId);

        WorkflowStage expectedStage = resolveCurrentStage(workflowExecution);

        if (stage != expectedStage) {
            throw new IllegalStateException("Cannot execute stage " + stage + " for mission id: " + missionId
                            + ". Expected stage: " + expectedStage
            );
        }

        return executeStageInternal(missionId, stage, workflowExecution, false);
    }

    @Override
    public AgentResponse executeNextStage(UUID missionId) {
        WorkflowExecution workflowExecution = getLatestWorkflowExecution(missionId);
        validateWorkflowIsRunning(workflowExecution, missionId);

        WorkflowStage nextStage = resolveCurrentStage(workflowExecution);

        return executeStageInternal(missionId, nextStage, workflowExecution, false);
    }

    @Override
    public AgentResponse retryStage(UUID missionId, WorkflowStage stage) {
        WorkflowExecution workflowExecution = getLatestWorkflowExecution(missionId);
        validateWorkflowIsRunning(workflowExecution, missionId);

        if (!isAgentExecutableStage(stage)) {
            throw new IllegalStateException("Stage is not executable by an agent: " + stage);
        }

        return executeStageInternal(missionId, stage, workflowExecution, true);
    }

    private AgentResponse executeStageInternal(UUID missionId, WorkflowStage stage,
                                               WorkflowExecution workflowExecution, boolean retry) {
        var mission = missionService.getMission(missionId);
        var started = stageExecutions.startWithInputs(missionId, workflowExecution.getId(), stage,
                mission.getObjective(), runtimeVariables(mission.getDocumentText()), retry);
        var executionId = started.id();
        workflowExecution.setCurrentStage(stage);

        AgentResponse response;
        try {
            response = agentRuntimeClient.executeAgent(missionId, stage, executionId,
                    mission.getObjective(), started.variables());
            applyAgentResponse(missionId, stage, workflowExecution, response);
        } catch (RuntimeException e) {
            try {
                markWorkflowFailed(missionId, workflowExecution, "Agent workflow stage failed: " + e.getMessage());
            } finally {
                stageExecutions.finish(executionId, AgentStageStatus.FAILED, null, e.getMessage(), null);
            }
            throw e;
        }
        boolean completed = AGENT_STATUS_COMPLETED.equals(normalizeAgentStatus(response.getStatus()));
        stageExecutions.finish(executionId, completed ? AgentStageStatus.COMPLETED : AgentStageStatus.FAILED,
                response.getOutput(), completed ? null : response.getOutput(), response.getSources());
        return response;
    }

    private java.util.Map<String, Object> runtimeVariables(String documentText) {
        if (documentText == null || documentText.isBlank()) {
            return java.util.Map.of();
        }
        return java.util.Map.of("documentText", documentText);
    }

    private void applyAgentResponse(UUID missionId,
                                    WorkflowStage stage,
                                    WorkflowExecution workflowExecution,
                                    AgentResponse agentResponse) {
        String normalizedStatus = normalizeAgentStatus(agentResponse.getStatus());

        workflowExecution.setOutput(agentResponse.getOutput());

        if (AGENT_STATUS_COMPLETED.equals(normalizedStatus)) {
            handleCompletedStage(missionId, stage, workflowExecution);
            return;
        }

        if (AGENT_STATUS_FAILED.equals(normalizedStatus)) {
            markWorkflowFailed(missionId, workflowExecution, agentResponse.getOutput());
            return;
        }

        throw new AgentExecutionException(
                "Unsupported agent status received from agent runtime: " + agentResponse.getStatus()
        );
    }

    private void handleCompletedStage(UUID missionId,
                                      WorkflowStage completedStage,
                                      WorkflowExecution workflowExecution) {
        WorkflowStage nextStage = nextStageAfter(completedStage);

        if (nextStage == null) {
            workflowRepository.save(workflowExecution);
            workflowService.completeWorkflow(missionId);
            return;
        }

        workflowExecution.setStatus(WorkflowStatus.RUNNING);
        workflowExecution.setCurrentStage(nextStage);
        workflowExecution.setCompletedAt(null);
        workflowRepository.save(workflowExecution);
    }

    private WorkflowExecution getLatestWorkflowExecution(UUID missionId) {
        return workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException(
                        "Workflow not found for mission id: " + missionId
                ));
    }

    private void validateWorkflowIsRunning(WorkflowExecution workflowExecution, UUID missionId) {
        if (workflowExecution.getStatus() != WorkflowStatus.RUNNING) {
            throw new IllegalStateException(
                    "Cannot execute agent stage for mission id: " + missionId
                            + ". Workflow must be RUNNING, current status: " + workflowExecution.getStatus()
            );
        }
    }

    private WorkflowStage resolveCurrentStage(WorkflowExecution workflowExecution) {
        if (workflowExecution.getCurrentStage() == null) {
            return WorkflowStage.RESEARCH;
        }

        if (!isAgentExecutableStage(workflowExecution.getCurrentStage())) {
            throw new IllegalStateException(
                    "Current workflow stage is not executable by an agent: "
                            + workflowExecution.getCurrentStage()
            );
        }

        return workflowExecution.getCurrentStage();
    }

    private WorkflowStage nextStageAfter(WorkflowStage completedStage) {
        return switch (completedStage) {
            case RESEARCH -> WorkflowStage.FACT_CHECK;
            case FACT_CHECK -> WorkflowStage.WRITING;
            case WRITING -> null;
            case APPROVAL, PUBLISHING -> throw new IllegalStateException(
                    "Stage is not part of the agent workflow: " + completedStage
            );
        };
    }

    private boolean isAgentExecutableStage(WorkflowStage stage) {
        return stage == WorkflowStage.RESEARCH
                || stage == WorkflowStage.FACT_CHECK
                || stage == WorkflowStage.WRITING;
    }

    private String normalizeAgentStatus(String status) {
        if (status == null || status.isBlank()) {
            return "";
        }

        return status.trim().toUpperCase(Locale.ROOT);
    }

    private void markWorkflowFailed(UUID missionId, WorkflowExecution workflowExecution, String output) {
        workflowExecution.setStatus(WorkflowStatus.FAILED);
        workflowExecution.setCompletedAt(Instant.now());
        workflowExecution.setOutput(output);
        workflowRepository.save(workflowExecution);

        workflowService.updateWorkflow(missionId, WorkflowStatus.FAILED);
    }
}
