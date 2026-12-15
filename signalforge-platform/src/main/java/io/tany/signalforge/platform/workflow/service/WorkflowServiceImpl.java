package io.tany.signalforge.platform.workflow.service;

import io.tany.signalforge.common.exception.WorkflowAlreadyRunningException;
import io.tany.signalforge.common.exception.WorkflowNotFoundException;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.workflow.dto.WorkflowResponse;
import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import io.tany.signalforge.platform.workflow.repository.WorkflowRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowRepository workflowRepository;

    private final MissionService missionService;

    public WorkflowServiceImpl(WorkflowRepository workflowRepository, MissionService missionService) {
        this.workflowRepository = workflowRepository;
        this.missionService = missionService;
    }

    @Override
    public WorkflowResponse startWorkflow(UUID missionId) {

        // If a workflow already exists for this mission and is currently running, reject
        workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .ifPresent(existing -> {
                    if (existing.getStatus() == WorkflowStatus.RUNNING) {
                        throw new WorkflowAlreadyRunningException(
                                "Workflow is already running for mission id: " + missionId);
                    }
                });

        int nextAttemptNumber = workflowRepository.findTopByMissionIdOrderByAttemptNumberDesc(missionId)
                .map(existing -> existing.getAttemptNumber() + 1)
                .orElse(1);

        missionService.markInProgress(missionId);

        WorkflowExecution workflowExecution = new WorkflowExecution();
        workflowExecution.setMissionId(missionId);
        workflowExecution.setAttemptNumber(nextAttemptNumber);
        workflowExecution.setStatus(WorkflowStatus.RUNNING);
        workflowExecution.setStartedAt(Instant.now());
        workflowExecution.setCompletedAt(null);
        workflowExecution.setCurrentStage(WorkflowStage.RESEARCH);

        WorkflowExecution saved = workflowRepository.save(workflowExecution);
        return WorkflowResponse.from(saved);
    }

    @Override
    public WorkflowResponse completeWorkflow(UUID missionId) {
        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));
        workflowExecution.setStatus(WorkflowStatus.COMPLETED);
        workflowExecution.setCompletedAt(Instant.now());
        missionService.markWaitingApproval(missionId);
        return WorkflowResponse.from(workflowRepository.save(workflowExecution));
    }

    @Override
    public WorkflowResponse getWorkflow(UUID missionId) {
        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));
        return WorkflowResponse.from(workflowExecution);

    }

    @Override
    public WorkflowResponse updateWorkflow(UUID missionId, WorkflowStatus status) {
        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));
        workflowExecution.setStatus(status);

        if (status == WorkflowStatus.COMPLETED || status == WorkflowStatus.FAILED) {
            workflowExecution.setCompletedAt(Instant.now());
        }

        WorkflowExecution saved = workflowRepository.save(workflowExecution);

        if (status == WorkflowStatus.COMPLETED) {
            missionService.markWaitingApproval(missionId);
        } else if (status == WorkflowStatus.FAILED) {
            missionService.markFailed(missionId);
        }

        return WorkflowResponse.from(saved);
    }


    @Override
    public WorkflowResponse failWorkflow(UUID missionId) {
        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));
        workflowExecution.setStatus(WorkflowStatus.FAILED);
        workflowExecution.setCompletedAt(Instant.now());
        return WorkflowResponse.from(workflowRepository.save(workflowExecution));
    }

    /*@Override
    public AgentResponse runStage(UUID missionId, WorkflowStage stage) {

        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));

        try {
            // Call the agent runtime client
            UUID agentExecutionId = UUID.randomUUID();

            // Call the agent runtime client
            AgentResponse response = httpAgentRuntimeClient.executeAgent(
                            missionId,
                            WorkflowStage.RESEARCH,
                            workflowExecution.getId()
                    );

            // Update workflow status based on agent response
            // TODO: Make response status enum
            if ("COMPLETED".equals(response.getStatus())) {
                // Agent completed successfully, update workflow to next stage or mark as waiting for approval
                // For now, let's assume research leads to waiting for approval
                workflowExecution.setStatus(WorkflowStatus.COMPLETED); // Or a more specific status like WAITING_FOR_APPROVAL
                workflowExecution.setCompletedAt(Instant.now());
                missionService.markWaitingApproval(missionId); // Example state transition
            } else {
                // Agent failed
                workflowExecution.setStatus(WorkflowStatus.FAILED);
                workflowExecution.setCompletedAt(Instant.now());
                workflowExecution.setOutput(response.getOutput()); // Store agent output if it's an error message
                missionService.markFailed(missionId);
            }
            // You might want to save the agentResponse details (output, etc.) to the WorkflowExecution entity as well.
            // Example: workflowExecution.setAgentOutput(agentResponse.getOutput());

        } catch (AgentExecutionException e) {
            // Handle errors during agent execution
            workflowExecution.setStatus(WorkflowStatus.FAILED);
            workflowExecution.setCompletedAt(Instant.now());
            workflowExecution.setOutput("Agent execution failed: " + e.getMessage()); // Log the error
            missionService.markFailed(missionId);
            // Log the exception details here for debugging
            System.err.println("Agent execution failed for mission " + missionId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }*/
}
