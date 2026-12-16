package io.tany.signalforge.platform;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.service.PublishingService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Import(TestConfig.class)
class SignalforgeApplicationTests extends PostgresTestContainerITBaseClass {

	@Autowired
	private MissionService missionService;

	@Autowired
	private WorkflowService workflowService;

	@Autowired
	private ApprovalService approvalService;

	@Autowired
	private PublishingService publishingService;

	@Test
	void fullFlow_createMission_startWorkflow_createAndApproveApproval_publish() {
		// Create mission
		CreateMissionRequest createMissionRequest = new CreateMissionRequest();
		createMissionRequest.setTitle("Test Mission");
		createMissionRequest.setObjective("Test Objective");

		var mission = missionService.createMission(createMissionRequest);
		assertThat(mission).isNotNull();

		var missionId = mission.getId();
		assertThat(missionId).isNotNull();

		// Start workflow
		workflowService.startWorkflow(missionId);

		var workflow = workflowService.getWorkflow(missionId);
		assertThat(workflow).isNotNull();
		assertThat(workflow.getMissionId()).isEqualTo(missionId);
		assertThat(workflow.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
		assertThat(workflow.getStartedAt()).isNotNull();

		var missionAfterWorkflow = missionService.getMission(missionId);

		assertThat(missionAfterWorkflow.getStatus()).isEqualTo(MissionStatus.IN_PROGRESS);

		// Complete the Workflow
		workflowService.completeWorkflow(missionId);

		assertThat(missionService.getMission(missionId).getStatus()).isEqualTo(MissionStatus.WAITING_APPROVAL);

		// Create approval and approve (approve expects approvalId)
		ApprovalRequest approvalRequest = new ApprovalRequest();
		approvalRequest.setMissionId(missionId);
		approvalRequest.setComments("Approved for publishing");

		var createdApproval = approvalService.createApproval(approvalRequest);
		assertThat(createdApproval).isNotNull();
		assertThat(createdApproval.getApprovalId()).isNotNull();
		assertThat(createdApproval.getMissionId()).isEqualTo(missionId);

		approvalService.approve(createdApproval.getApprovalId());

		var approval = approvalService.getApproval(missionId);
		assertThat(approval).isNotNull();
		assertThat(approval.getMissionId()).isEqualTo(missionId);
		assertThat(approval.getStatus()).isEqualTo(ApprovalStatus.APPROVED);
		assertThat(approval.getApprovedAt()).isNotNull();

		assertThat(missionService.getMission(missionId).getStatus()).isEqualTo(MissionStatus.APPROVED);

		// Publish
		PublishRequest publishRequest = new PublishRequest();
		publishRequest.setMissionId(missionId);
		publishRequest.setPlatform(PublishingPlatform.TWITTER);

		var publishResponse = publishingService.publish(publishRequest);
		assertThat(publishResponse).isNotNull();

		// Prefer loading by missionId to avoid coupling to response field naming (id vs publishId)
		var publishedList = publishingService.getPublishedContentByMissionId(missionId);
		assertThat(publishedList).isNotNull();
		assertThat(publishedList.size()).isGreaterThan(0);

		var published = publishedList.get(0);
		assertThat(published).isNotNull();
		assertThat(published.getMissionId()).isEqualTo(missionId);
		assertThat(published.getPublishedAt()).isNotNull();

		publishingService.markPublished(publishResponse.getPublishId());

		assertThat(missionService.getMission(missionId).getStatus()).isEqualTo(MissionStatus.PUBLISHED);
	}
}