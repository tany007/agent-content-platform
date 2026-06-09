package io.tany.signalforge.platform.approval.dto;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import io.tany.signalforge.platform.approval.entity.Approval;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Builder
@Getter
@Setter
public class ApprovalResponse {

    private UUID approvalId;

    private UUID missionId;

    private ApprovalStatus status;

    private String comments;

    private Instant approvedAt;

    public static ApprovalResponse from(Approval approval) {

        return ApprovalResponse.builder()
                .approvalId(approval.getId())
                .missionId(approval.getMissionId())
                .status(approval.getStatus())
                .comments(approval.getComments())
                .approvedAt(approval.getApprovedAt())
                .build();
    }
}
