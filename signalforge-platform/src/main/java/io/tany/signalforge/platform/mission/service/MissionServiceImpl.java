package io.tany.signalforge.platform.mission.service;

import io.tany.signalforge.common.exception.MissionNotFoundException;
import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.platform.mission.repository.MissionRepository;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;
import io.tany.signalforge.platform.mission.entity.Mission;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MissionServiceImpl implements MissionService {
    private final MissionRepository missionRepository;

    public MissionServiceImpl(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Override
    public MissionResponse createMission(CreateMissionRequest request) {

        Mission mission = new Mission();

        mission.setTitle(request.getTitle());
        mission.setObjective(request.getObjective());
        mission.setDocumentText(request.getDocumentText());

        mission.setStatus(MissionStatus.CREATED);

        mission.setCreatedAt(Instant.now());
        mission.setUpdatedAt(Instant.now());

        Mission savedMission = missionRepository.save(mission);
        return MissionResponse.from(savedMission);
    }

    @Override
    public MissionResponse updateMission(UUID missionId, UpdateMissionRequest request) {
        if (request.getTitle() == null && request.getObjective() == null) {
            throw new IllegalArgumentException("Mission title and objective must be provided");
        }

        Mission existingMission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found with id: "+ missionId));

            existingMission.setTitle(request.getTitle());
            existingMission.setObjective(request.getObjective());
            existingMission.setUpdatedAt(Instant.now());

            Mission updatedMission = missionRepository.save(existingMission);
            return MissionResponse.from(updatedMission);
    }

    @Override
    public MissionResponse getMission(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        return MissionResponse.from(mission);
    }

    @Override
    public void deleteMission(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        missionRepository.delete(mission);
    }

    @Override
    public List<MissionResponse> getAllMissions() {
        List<Mission> missions = missionRepository.findAll();
        return missions.stream().map(MissionResponse::from).toList();
    }

    @Override
    public void markInProgress(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        mission.setStatus(MissionStatus.IN_PROGRESS);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }

    @Override
    public void markWaitingApproval(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        mission.setStatus(MissionStatus.WAITING_APPROVAL);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }

    @Override
    public void markApproved(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));
        mission.setStatus(MissionStatus.APPROVED);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }

    @Override
    public void markRejected(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        mission.setStatus(MissionStatus.REJECTED);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }

    @Override
    public void markPublished(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        mission.setStatus(MissionStatus.PUBLISHED);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }

    @Override
    public void markFailed(UUID missionId) {
        Mission mission =
                missionRepository.findById(missionId)
                        .orElseThrow(() -> new MissionNotFoundException("Mission not found : " + missionId));

        mission.setStatus(MissionStatus.FAILED);
        mission.setUpdatedAt(Instant.now());
        missionRepository.save(mission);
    }
}
