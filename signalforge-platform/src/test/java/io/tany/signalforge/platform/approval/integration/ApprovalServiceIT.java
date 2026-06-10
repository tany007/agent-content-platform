package io.tany.signalforge.platform.approval.integration;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
public class ApprovalServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private MissionService missionService;

    @Autowired
    WorkflowService workflowService;

    @Test
    void startApproval_andLoadLatestByMissionId() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start a workflow before moving to approval to mirror domain-flow
        workflowService.startWorkflow(missionId);

        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Test comments");

        assertThat(approvalRequest.getMissionId()).isEqualTo(missionId).isNotNull();
        assertThat(approvalRequest.getComments()).isEqualTo("Test comments").isNotNull();

        approvalService.createApproval(approvalRequest);

        var approval = approvalService.getApproval(missionId);

        assertThat(approval).isNotNull();
        assertThat(approval.getMissionId()).isEqualTo(missionId);
        assertThat(approval.getStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(approval.getApprovedAt()).isNotNull();

        var workflow = workflowService.getWorkflow(missionId);

        assertThat(workflow).isNotNull();
        assertThat(workflow.getMissionId()).isEqualTo(missionId);
        assertThat(workflow.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(workflow.getStartedAt()).isNotNull();

    }
}
