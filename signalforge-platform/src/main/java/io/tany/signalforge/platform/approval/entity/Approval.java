package io.tany.signalforge.platform.approval.entity;

import io.tany.signalforge.contracts.enums.ApprovalStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID missionId;

    @Enumerated(EnumType.STRING)
    private ApprovalStatus status;

    private String comments;

    private Instant approvedAt;
}
