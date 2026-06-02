package io.tany.signalforge.platform.mission.service;

import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;
import io.tany.signalforge.platform.mission.entity.Mission;

import java.util.List;
import java.util.UUID;

public interface MissionService {
    MissionResponse createMission(CreateMissionRequest request);
    MissionResponse updateMission(UpdateMissionRequest request);
    MissionResponse getMission(UUID id);
    void deleteMission(UUID id);
    List<MissionResponse> getAllMissions();
}
