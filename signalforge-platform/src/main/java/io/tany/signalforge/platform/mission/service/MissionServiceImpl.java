package io.tany.signalforge.platform.mission.service;

import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.platform.mission.Repository.MissionRepository;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;
import io.tany.signalforge.platform.mission.entity.Mission;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class MissionServiceImpl implements MissionService {
    private final MissionRepository missionRepository;

    @Autowired
    public MissionServiceImpl(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Override
    public MissionResponse createMission(CreateMissionRequest request) {

        Mission mission = new Mission();

        mission.setTitle(request.getTitle());
        mission.setObjective(request.getObjective());

        mission.setStatus(MissionStatus.CREATED);

        mission.setCreatedAt(Instant.now());
        mission.setUpdatedAt(Instant.now());

        Mission savedMission = missionRepository.save(mission);
        return MissionResponse.from(savedMission);
    }

    @Override
    public MissionResponse updateMission(UpdateMissionRequest request) {

        UUID missionId = request.getMissionId();

        Mission existingMission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

            existingMission.setTitle(request.getTitle());
            existingMission.setObjective(request.getObjective());
            existingMission.setUpdatedAt(Instant.now());
            missionRepository.save(existingMission);

        return MissionResponse.from(existingMission);
    }

    @Override
    public MissionResponse getMission(UUID id) {
        Mission mission =
                missionRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Mission not found"));

        return MissionResponse.from(mission);
    }

    @Override
    public void deleteMission(UUID id) {
        Mission mission =
                missionRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Mission not found"));

        missionRepository.delete(mission);
    }

    @Override
    public List<MissionResponse> getAllMissions() {
        List<Mission> missions = missionRepository.findAll();
        return missions.stream().map(MissionResponse::from).toList();
    }
}
