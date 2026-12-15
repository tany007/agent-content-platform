package io.tany.signalforge.platform.approval.integration;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestConfig.class)
public class ApprovalServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private MissionService missionService;

    @Autowired
    WorkflowService workflowService;

    /**
     * Test creating an approval after workflow completion
     */

    @Test
    void createApproval_andLoadByMissionId() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();
        assertThat(mission.getStatus()).isEqualTo(MissionStatus.CREATED);

        // Start a workflow before moving to approval to mirror domain-flow
        workflowService.startWorkflow(missionId);

        var workflowAfterStart = workflowService.getWorkflow(missionId);
        assertThat(workflowAfterStart.getStatus()).isEqualTo(WorkflowStatus.RUNNING);

        var missionAfterStart = missionService.getMission(missionId);
        assertThat(missionAfterStart.getStatus()).isEqualTo(MissionStatus.IN_PROGRESS);

        // Complete workflow to move mission to WAITING_APPROVAL
        workflowService.completeWorkflow(missionId);

        var workflowAfterCompletion = workflowService.getWorkflow(missionId);
        assertThat(workflowAfterCompletion.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);

        var missionAfterCompletion = missionService.getMission(missionId);
        assertThat(missionAfterCompletion.getStatus()).isEqualTo(MissionStatus.WAITING_APPROVAL);

        // Create approval
        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Test comments");

        assertThat(approvalRequest.getMissionId()).isEqualTo(missionId);
        assertThat(approvalRequest.getComments()).isEqualTo("Test comments");

        var createdApproval = approvalService.createApproval(approvalRequest);
        assertThat(createdApproval).isNotNull();
        assertThat(createdApproval.getApprovalId()).isNotNull();
        assertThat(createdApproval.getStatus()).isEqualTo(ApprovalStatus.PENDING);

        // Load approval
        var approval = approvalService.getApproval(missionId);

        assertThat(approval).isNotNull();
        assertThat(approval.getMissionId()).isEqualTo(missionId);
        assertThat(approval.getStatus()).isEqualTo(ApprovalStatus.PENDING);
        assertThat(approval.getApprovedAt()).isNull();

    }

    /**
     * Test that approval cannot happen when mission is not in WAITING_APPROVAL state
     */
    @Test
    void cannot_approve_without_waiting_approval_state() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Mission is in CREATED state, not WAITING_APPROVAL
        assertThat(mission.getStatus()).isEqualTo(MissionStatus.CREATED);

        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Test comments");

        var createdApproval = approvalService.createApproval(approvalRequest);

        // Attempt to approve before the mission is WAITING_APPROVAL
        assertThatThrownBy(() -> approvalService.approve(createdApproval.getApprovalId()))
                .isInstanceOf(io.tany.signalforge.common.exception.IllegalMissionStateException.class)
                .hasMessageContaining("PENDING state");
    }

    /**
     * Test approval acceptance flow
     */
    @Test
    void approve_approval_flow() {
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
        approvalRequest.setComments("Approved - ready for publishing");

        var createdApproval = approvalService.createApproval(approvalRequest);
        assertThat(createdApproval).isNotNull();
        assertThat(createdApproval.getApprovalId()).isNotNull();
        assertThat(createdApproval.getMissionId()).isEqualTo(missionId);
        assertThat(createdApproval.getStatus()).isEqualTo(ApprovalStatus.PENDING);

        // Approve the approval
        approvalService.approve(createdApproval.getApprovalId());

        // Verify approval status is APPROVED
        var approvedApproval = approvalService.getApproval(missionId);
        assertThat(approvedApproval).isNotNull();
        assertThat(approvedApproval.getMissionId()).isEqualTo(missionId);
        assertThat(approvedApproval.getStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(approvedApproval.getApprovedAt()).isNotNull();

        // Verify mission status is APPROVED
        var approvedMission = missionService.getMission(missionId);
        assertThat(approvedMission.getStatus()).isEqualTo(MissionStatus.APPROVED);
    }


    /**
     * Test approval rejection flow
     */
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
        assertThat(createdApproval.getStatus()).isEqualTo(ApprovalStatus.PENDING);

        // Reject the approval
        approvalService.reject(createdApproval.getApprovalId(), "Content needs significant revision");

        // Verify approval status is REJECTED
        var rejectedApproval = approvalService.getApproval(missionId);
        assertThat(rejectedApproval).isNotNull();
        assertThat(rejectedApproval.getMissionId()).isEqualTo(missionId);
        assertThat(rejectedApproval.getStatus()).isEqualTo(ApprovalStatus.REJECTED);
        assertThat(rejectedApproval.getComments()).isEqualTo("Content needs significant revision");

        // Verify mission status is REJECTED
        var rejectedMission = missionService.getMission(missionId);
        assertThat(rejectedMission.getStatus()).isEqualTo(MissionStatus.REJECTED);
    }

    /**
     * Test approval history retrieval
     */
    @Test
    void getApprovalHistory_returns_all_approvals_for_mission() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start and complete workflow
        workflowService.startWorkflow(missionId);
        workflowService.completeWorkflow(missionId);

        // Create first approval
        ApprovalRequest firstApprovalRequest = new ApprovalRequest();
        firstApprovalRequest.setMissionId(missionId);
        firstApprovalRequest.setComments("First approval attempt");

        var firstApproval = approvalService.createApproval(firstApprovalRequest);

        // Reject first approval
        approvalService.reject(firstApproval.getApprovalId(), "Needs revision");

        // Start workflow again
        workflowService.startWorkflow(missionId);
        workflowService.completeWorkflow(missionId);

        // Create second approval
        ApprovalRequest secondApprovalRequest = new ApprovalRequest();
        secondApprovalRequest.setMissionId(missionId);
        secondApprovalRequest.setComments("Second approval attempt");

        var secondApproval = approvalService.createApproval(secondApprovalRequest);

        // Approve second approval
        approvalService.approve(secondApproval.getApprovalId());

        // Get approval history
        var approvalHistory = approvalService.getApprovalHistory(missionId);

        assertThat(approvalHistory).isNotNull();
        assertThat(approvalHistory.size()).isGreaterThanOrEqualTo(2);

        // Find the approved and rejected statuses
        var hasApproved = approvalHistory.stream().anyMatch(a -> a.getStatus() == ApprovalStatus.APPROVED);
        var hasRejected = approvalHistory.stream().anyMatch(a -> a.getStatus() == ApprovalStatus.REJECTED);

        assertThat(hasApproved).isTrue();
        assertThat(hasRejected).isTrue();
    }
}
