package io.tany.signalforge.platform.workflow.integration;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class WorkflowServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private MissionService missionService;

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
    }
}
