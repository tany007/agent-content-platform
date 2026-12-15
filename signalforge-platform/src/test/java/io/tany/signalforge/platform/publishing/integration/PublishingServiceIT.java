package io.tany.signalforge.platform.publishing.integration;

import io.tany.signalforge.common.exception.IllegalMissionStateException;
import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.dto.PublishResponse;
import io.tany.signalforge.platform.publishing.service.PublishingService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestConfig.class)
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

        // Complete workflow to transition mission to WAITING_APPROVAL
        workflowService.completeWorkflow(missionId);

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

    @Test
    void cannot_publish_before_approval() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start and complete workflow to get to WAITING_APPROVAL
        workflowService.startWorkflow(missionId);
        workflowService.completeWorkflow(missionId);

        // Attempt to publish before approval
        PublishRequest publishRequest = new PublishRequest();
        publishRequest.setMissionId(missionId);
        publishRequest.setPlatform(PublishingPlatform.TWITTER);

        assertThatThrownBy(() -> publishingService.publish(publishRequest))
                .isInstanceOf(IllegalMissionStateException.class);
    }

    @Test
    void publish_to_multiple_platforms() {
        CreateMissionRequest createMissionRequest = new CreateMissionRequest();
        createMissionRequest.setTitle("Test Mission");
        createMissionRequest.setObjective("Test Objective");

        var mission = missionService.createMission(createMissionRequest);
        var missionId = mission.getId();

        // Start and complete workflow, then approve
        workflowService.startWorkflow(missionId);
        workflowService.completeWorkflow(missionId);

        ApprovalRequest approvalRequest = new ApprovalRequest();
        approvalRequest.setMissionId(missionId);
        approvalRequest.setComments("Approved for multi-platform publishing");

        var createdApproval = approvalService.createApproval(approvalRequest);
        approvalService.approve(createdApproval.getApprovalId());

        // Publish to GitHub
        PublishRequest githubRequest = new PublishRequest();
        githubRequest.setMissionId(missionId);
        githubRequest.setPlatform(PublishingPlatform.GITHUB);

        var githubResponse = publishingService.publish(githubRequest);
        assertThat(githubResponse).isNotNull();
        assertThat(githubResponse.getMissionId()).isEqualTo(missionId);

        // Publish to Twitter
        PublishRequest twitterRequest = new PublishRequest();
        twitterRequest.setMissionId(missionId);
        twitterRequest.setPlatform(PublishingPlatform.TWITTER);

        var twitterResponse = publishingService.publish(twitterRequest);
        assertThat(twitterResponse).isNotNull();
        assertThat(twitterResponse.getMissionId()).isEqualTo(missionId);

        // Publish to Medium
        PublishRequest mediumRequest = new PublishRequest();
        mediumRequest.setMissionId(missionId);
        mediumRequest.setPlatform(PublishingPlatform.MEDIUM);

        var mediumResponse = publishingService.publish(mediumRequest);
        assertThat(mediumResponse).isNotNull();
        assertThat(mediumResponse.getMissionId()).isEqualTo(missionId);

        // Verify 1:N relationship - one mission has 3 published contents
        var publishedContents = publishingService.getPublishedContentByMissionId(missionId);
        assertThat(publishedContents).hasSize(3);

        // Verify each platform is represented
        List<PublishingPlatform> platforms = publishedContents.stream()
                .map(PublishResponse::getPlatform)
                .toList();

        assertThat(platforms).containsExactlyInAnyOrder(
                PublishingPlatform.GITHUB,
                PublishingPlatform.TWITTER,
                PublishingPlatform.MEDIUM
        );


        // Verify we can find content by mission and platform
        var githubContent = publishingService.findByMissionIdAndPlatform(missionId, PublishingPlatform.GITHUB);
        assertThat(githubContent).isPresent();
        assertThat(githubContent.get().getPlatform()).isEqualTo(PublishingPlatform.GITHUB);

        var twitterContent = publishingService.findByMissionIdAndPlatform(missionId, PublishingPlatform.TWITTER);
        assertThat(twitterContent).isPresent();
        assertThat(twitterContent.get().getPlatform()).isEqualTo(PublishingPlatform.TWITTER);

        var mediumContent = publishingService.findByMissionIdAndPlatform(missionId, PublishingPlatform.MEDIUM);
        assertThat(mediumContent).isPresent();
        assertThat(mediumContent.get().getPlatform()).isEqualTo(PublishingPlatform.MEDIUM);
    }
}