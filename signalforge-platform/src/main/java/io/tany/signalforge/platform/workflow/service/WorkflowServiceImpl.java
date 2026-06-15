package io.tany.signalforge.platform.workflow.service;

import io.tany.signalforge.common.exception.WorkflowNotFoundException;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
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
                        throw new io.tany.signalforge.common.exception.WorkflowAlreadyRunningException(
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
}
