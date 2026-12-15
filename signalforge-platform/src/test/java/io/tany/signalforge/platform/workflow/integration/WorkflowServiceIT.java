package io.tany.signalforge.platform.workflow.integration;

import io.tany.signalforge.common.exception.MissionNotFoundException;
import io.tany.signalforge.common.exception.WorkflowAlreadyRunningException;
import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.repository.WorkflowRepository;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestConfig.class)
public class WorkflowServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private MissionService missionService;

    @Autowired
    private WorkflowRepository workflowRepository;

    @Test
    void startWorkflow_andLoadLatestByMissionId() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        workflowService.startWorkflow(missionId);

        var latest = workflowService.getWorkflow(missionId);
        assertThat(latest).isNotNull();
        assertThat(latest.getMissionId()).isEqualTo(missionId);
        assertThat(latest.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(latest.getStartedAt()).isNotNull();
        assertThat(latest.getCurrentStage()).isEqualTo(WorkflowStage.RESEARCH);
        assertThat(latest.getCompletedAt()).isNull();

    }

    @Test
    void workflow_cannot_be_started_for_invalid_mission() {
        UUID nonExistentMissionId = UUID.randomUUID();

        assertThatThrownBy(() -> workflowService.startWorkflow(nonExistentMissionId))
                .isInstanceOf(MissionNotFoundException.class);
    }

    @Test
    void starting_same_mission_twice_should_throw_WorkflowAlreadyRunningException() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // The First start should succeed
        workflowService.startWorkflow(missionId);

        // Second start should throw
        assertThatThrownBy(() -> workflowService.startWorkflow(missionId))
                .isInstanceOf(WorkflowAlreadyRunningException.class);
    }

    @Test
    void workflow_failure_flow() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start workflow
        workflowService.startWorkflow(missionId);

        // Verify the workflow is running and the mission is in progress
        var runningWorkflow = workflowService.getWorkflow(missionId);
        assertThat(runningWorkflow).isNotNull();
        assertThat(runningWorkflow.getMissionId()).isEqualTo(missionId);
        assertThat(runningWorkflow.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(runningWorkflow.getStartedAt()).isNotNull();
        assertThat(runningWorkflow.getCurrentStage()).isEqualTo(WorkflowStage.RESEARCH);
        assertThat(runningWorkflow.getCompletedAt()).isNull(); // check on this

        var missionInProgress = missionService.getMission(missionId);
        assertThat(missionInProgress.getStatus()).isEqualTo(MissionStatus.IN_PROGRESS);

        // Fail the workflow
        workflowService.updateWorkflow(missionId, WorkflowStatus.FAILED);

        // Verify the workflow status is FAILED
        var failedWorkflow = workflowService.getWorkflow(missionId);
        assertThat(failedWorkflow).isNotNull();
        assertThat(failedWorkflow.getMissionId()).isEqualTo(missionId);
        assertThat(failedWorkflow.getStatus()).isEqualTo(WorkflowStatus.FAILED);
        assertThat(failedWorkflow.getCompletedAt()).isNotNull();

        // Verify mission status is FAILED
        var failedMission = missionService.getMission(missionId);
        assertThat(failedMission.getStatus()).isEqualTo(MissionStatus.FAILED);
    }

    @Test
    void workflow_retry_should_create_new_execution_and_preserve_history() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        workflowService.startWorkflow(missionId);
        workflowService.updateWorkflow(missionId, WorkflowStatus.FAILED);

        workflowService.startWorkflow(missionId);

        var runningWorkflow = workflowService.getWorkflow(missionId);
        assertThat(runningWorkflow).isNotNull();
        assertThat(runningWorkflow.getMissionId()).isEqualTo(missionId);
        assertThat(runningWorkflow.getAttemptNumber()).isEqualTo(2);
        assertThat(runningWorkflow.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(runningWorkflow.getStartedAt()).isNotNull();
        assertThat(runningWorkflow.getCompletedAt()).isNull();
        assertThat(runningWorkflow.getCurrentStage()).isEqualTo(WorkflowStage.RESEARCH);

        workflowService.completeWorkflow(missionId);

        var completedWorkflow = workflowService.getWorkflow(missionId);
        assertThat(completedWorkflow).isNotNull();
        assertThat(completedWorkflow.getMissionId()).isEqualTo(missionId);
        assertThat(completedWorkflow.getAttemptNumber()).isEqualTo(2);
        assertThat(completedWorkflow.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(completedWorkflow.getStartedAt()).isNotNull();
        assertThat(completedWorkflow.getCompletedAt()).isNotNull();

        var executions = workflowRepository.findAllByMissionIdOrderByStartedAtDesc(missionId);

        assertThat(executions).hasSize(2);

        assertThat(executions.get(0).getAttemptNumber()).isEqualTo(2);
        assertThat(executions.get(0).getStatus()).isEqualTo(WorkflowStatus.COMPLETED);

        assertThat(executions.get(1).getAttemptNumber()).isEqualTo(1);
        assertThat(executions.get(1).getStatus()).isEqualTo(WorkflowStatus.FAILED);
    }

    @Test
    void workflow_complete_transitions_mission_to_waiting_approval() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Complete Workflow Test");
        createMissionRequest.setObjective("Test workflow completion transition");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        workflowService.startWorkflow(missionId);

        var missionAfterStart = missionService.getMission(missionId);
        assertThat(missionAfterStart.getStatus()).isEqualTo(MissionStatus.IN_PROGRESS);

        workflowService.completeWorkflow(missionId);

        var completedWorkflow = workflowService.getWorkflow(missionId);
        assertThat(completedWorkflow.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(completedWorkflow.getCompletedAt()).isNotNull();

        var missionAfterCompletion = missionService.getMission(missionId);
        assertThat(missionAfterCompletion.getStatus()).isEqualTo(MissionStatus.WAITING_APPROVAL);
    }

}
