package io.tany.signalforge.platform.approval.integration;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.contracts.enums.MissionStatus;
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
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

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
        assertThat(approval.getStatus()).isEqualTo(ApprovalStatus.PENDING);
        assertThat(approval.getApprovedAt()).isNull();

        var workflow = workflowService.getWorkflow(missionId);

        assertThat(workflow).isNotNull();
        assertThat(workflow.getMissionId()).isEqualTo(missionId);
        assertThat(workflow.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(workflow.getStartedAt()).isNotNull();
    }

    @Test
    void cannot_approve_without_waiting_approval() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Test comments");

        var createdApproval = approvalService.createApproval(approvalRequest);

        // Attempt to approve before the mission is WAITING_APPROVAL
        assertThatThrownBy(() -> approvalService.approve(createdApproval.getApprovalId()))
                .isInstanceOf(io.tany.signalforge.common.exception.IllegalMissionStateException.class);
    }

    @Test
    void reject_approval_flow() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start and complete workflow to get to WAITING_APPROVAL
        workflowService.startWorkflow(missionId);
        workflowService.completeWorkflow(missionId);

        // Verify mission is in WAITING_APPROVAL state
        var missionAfterWorkflow = missionService.getMission(missionId);
        assertThat(missionAfterWorkflow.getStatus()).isEqualTo(MissionStatus.WAITING_APPROVAL);

        // Create approval
        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Initial approval request");

        var createdApproval = approvalService.createApproval(approvalRequest);
        assertThat(createdApproval).isNotNull();
        assertThat(createdApproval.getApprovalId()).isNotNull();
        assertThat(createdApproval.getMissionId()).isEqualTo(missionId);

        // Reject the approval
        approvalService.reject(createdApproval.getApprovalId(), "Content needs revision");

        // Verify approval status is REJECTED
        var rejectedApproval = approvalService.getApproval(missionId);
        assertThat(rejectedApproval).isNotNull();
        assertThat(rejectedApproval.getMissionId()).isEqualTo(missionId);
        assertThat(rejectedApproval.getStatus()).isEqualTo(ApprovalStatus.REJECTED);
        assertThat(rejectedApproval.getComments()).isEqualTo("Content needs revision");

        // Verify mission status is REJECTED
        var rejectedMission = missionService.getMission(missionId);
        assertThat(rejectedMission.getStatus()).isEqualTo(MissionStatus.REJECTED);
    }
}
