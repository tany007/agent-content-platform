package io.tany.signalforge.platform.publishing.integration;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.service.PublishingService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class PublishingServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private PublishingService publishingService;

    @Autowired
    private MissionService missionService;

    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private ApprovalService approvalService;

    @Test
    void startPublishing_andLoadLatestByMissionId() {

        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Workflow comes before approval/publishing
        workflowService.startWorkflow(missionId);

        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Test comments");

        var createdApproval = approvalService.createApproval(approvalRequest);
        assertThat(createdApproval).isNotNull();
        assertThat(createdApproval.getApprovalId()).isNotNull();
        assertThat(createdApproval.getMissionId()).isEqualTo(missionId);

        // approve() expects approvalId (not missionId)
        approvalService.approve(createdApproval.getApprovalId());

        PublishRequest publishRequest = new PublishRequest();
        publishRequest.setMissionId(missionId);
        publishRequest.setPlatform(PublishingPlatform.TWITTER);

        var publishResponse = publishingService.publish(publishRequest);
        assertThat(publishResponse).isNotNull();

        // getPublishedContent() expects publishId (not missionId)
        var published = publishingService.getPublishedContent(publishResponse.getPublishId());

        assertThat(published).isNotNull();
        assertThat(published.getMissionId()).isEqualTo(missionId);
        assertThat(published.getPublishedAt()).isNotNull();
    }
}