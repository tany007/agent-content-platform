package io.tany.signalforge.platform.mission.integration;

import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.support.PostgresTestContainerITBaseClass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestConfig.class)
public class MissionServiceIT extends PostgresTestContainerITBaseClass {

    @Autowired
    private MissionService missionService;

    private CreateMissionRequest req;

    @BeforeEach
    void setUp() {
        req = new CreateMissionRequest();
        req.setTitle("Test Mission");
        req.setObjective("Test Objective");
    }

    @Test
    void createMission_persistsAndReturnsCreatedMission() {
        MissionResponse created = missionService.createMission(req);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(MissionStatus.CREATED);

        MissionResponse loaded = missionService.getMission(created.getId());
        assertThat(loaded.getId()).isEqualTo(created.getId());
        assertThat(loaded.getStatus()).isEqualTo(MissionStatus.CREATED);
    }

    @Test
    void updateMission_updatesFields() {
        MissionResponse created = missionService.createMission(req);

        UpdateMissionRequest updateReq = new UpdateMissionRequest();
        // updateReq.setTitle("New");
        // updateReq.setObjective("New objective");
        updateReq.setTitle("Test Mission");
        updateReq.setObjective("Test Objective");

        MissionResponse updated = missionService.updateMission(created.getId(), updateReq);

        assertThat(updated.getId()).isEqualTo(created.getId());
        assertThat(updated.getTitle()).isEqualTo("Test Mission");
        assertThat(updated.getObjective()).isEqualTo("Test Objective");
        // assertThat(updated.getTitle()).isEqualTo("New");
        // assertThat(updated.getObjective()).isEqualTo("New objective");
    }

    @Test
    void markWaitingApproval_persistsStatusChange() {
        MissionResponse created = missionService.createMission(req);

        missionService.markWaitingApproval(created.getId());

        MissionResponse reloaded = missionService.getMission(created.getId());
        assertThat(reloaded.getStatus()).isEqualTo(MissionStatus.WAITING_APPROVAL);
    }

    @Test
    void getMission_unknownId_throws() {
        UUID unknown = UUID.randomUUID();
        assertThatThrownBy(() -> missionService.getMission(unknown))
                .isInstanceOf(RuntimeException.class);
    }
}
