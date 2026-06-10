package io.tany.signalforge.platform.approval.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ApprovalRequest {

    private UUID missionId;

    private String comments;
}
