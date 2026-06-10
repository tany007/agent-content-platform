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

        missionService.markInProgress(missionId);

        WorkflowExecution workflowExecution = new WorkflowExecution();

        workflowExecution.setMissionId(missionId);
        workflowExecution.setStatus(WorkflowStatus.RUNNING);
        workflowExecution.setStartedAt(Instant.now());

        WorkflowExecution saved = workflowRepository.save(workflowExecution);
        return WorkflowResponse.from(saved);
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
        workflowExecution.setCompletedAt(Instant.now());
        return WorkflowResponse.from(workflowRepository.save(workflowExecution));
    }

    @Override
    public WorkflowResponse completeWorkflow(UUID missionId) {
        WorkflowExecution workflowExecution = workflowRepository.findTopByMissionIdOrderByStartedAtDesc(missionId)
                .orElseThrow(() -> new WorkflowNotFoundException("Workflow not found for mission id: " + missionId));
        workflowExecution.setStatus(WorkflowStatus.COMPLETED);
        workflowExecution.setCompletedAt(Instant.now());
        return WorkflowResponse.from(workflowRepository.save(workflowExecution));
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
