package io.tany.signalforge.platform.approval.service;

import io.tany.signalforge.common.exception.ApprovalNotFoundException;
import io.tany.signalforge.common.exception.IllegalMissionStateException;
import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.dto.ApprovalResponse;
import io.tany.signalforge.platform.approval.entity.Approval;
import io.tany.signalforge.platform.approval.repository.ApprovalRepository;
import io.tany.signalforge.platform.mission.service.MissionService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApprovalServiceImpl implements ApprovalService {

    private final MissionService missionService;
    private final ApprovalRepository approvalRepository;

    public ApprovalServiceImpl(MissionService missionService, ApprovalRepository approvalRepository) {
        this.missionService = missionService;
        this.approvalRepository = approvalRepository;
    }

    @Override
    public ApprovalResponse createApproval(ApprovalRequest request) {
        Approval approval = new Approval();

        approval.setMissionId(request.getMissionId());
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setComments(request.getComments());
        approval.setApprovedAt(null);

        Approval savedApproval = approvalRepository.save(approval);
        return ApprovalResponse.from(savedApproval);
    }

    @Override
    public ApprovalResponse getApproval(UUID missionId) {
        Approval approval = approvalRepository.findByMissionId(missionId)
                .orElseThrow(() -> new ApprovalNotFoundException(missionId));

        return ApprovalResponse.from(approval);
    }

    @Override
    public List<ApprovalResponse> getApprovalHistory(UUID missionId) {
        return approvalRepository.findAllByMissionIdOrderByApprovedAtDesc(missionId)
                .stream()
                .map(ApprovalResponse::from)
                .toList();
    }

    @Override
    public void approve(UUID approvalId) {
        Approval approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new ApprovalNotFoundException("Approval not found for approvalId: " + approvalId));

        // Ensure mission is in a correct state before approving
        var mission = missionService.getMission(approval.getMissionId());
        if (mission.getStatus() != MissionStatus.WAITING_APPROVAL) {
            throw new IllegalMissionStateException("Cannot approve: mission must be in PENDING state, current: " + mission.getStatus());
        }

        approval.setStatus(ApprovalStatus.APPROVED);
        approval.setApprovedAt(Instant.now());
        approvalRepository.save(approval);
        missionService.markApproved(approval.getMissionId());
    }

    @Override
    public void reject(UUID approvalId, String comments) {
        Approval approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new ApprovalNotFoundException("Approval not found for approvalId: " + approvalId));

        approval.setStatus(ApprovalStatus.REJECTED);
        approval.setComments(comments);
        approvalRepository.save(approval);
        missionService.markRejected(approval.getMissionId());
    }
}
