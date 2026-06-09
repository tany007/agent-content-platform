package io.tany.signalforge.platform.approval.service;

import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.dto.ApprovalResponse;

import java.util.List;
import java.util.UUID;

public interface ApprovalService {

    ApprovalResponse createApproval(ApprovalRequest request);

    ApprovalResponse getApproval(UUID missionId);

    List<ApprovalResponse> getApprovalHistory(UUID missionId);

    void approve(UUID approvalId);

    void reject(UUID approvalId, String comments);
}
