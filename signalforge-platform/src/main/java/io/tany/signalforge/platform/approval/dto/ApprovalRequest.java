package io.tany.signalforge.platform.approval.dto;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ApprovalRequest {

    private UUID missionId;

    private String comments;
}
