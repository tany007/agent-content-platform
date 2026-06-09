package io.tany.signalforge.platform.mission.service;

import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;

import java.util.List;
import java.util.UUID;

public interface MissionService {

    MissionResponse createMission(CreateMissionRequest request);

    MissionResponse updateMission(UUID missionId, UpdateMissionRequest request);

    MissionResponse getMission(UUID id);

    void deleteMission(UUID id);

    List<MissionResponse> getAllMissions();

    void markInProgress(UUID missionId);

    void markWaitingApproval(UUID missionId);

    void markApproved(UUID missionId);

    void markRejected(UUID missionId);

    void markPublished(UUID missionId);

    void markFailed(UUID missionId);
}
