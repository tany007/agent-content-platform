package io.tany.signalforge.common.exception;

import java.util.UUID;

public class ApprovalNotFoundException extends RuntimeException {

    public ApprovalNotFoundException() {
        super("Approval not found");
    }

    public ApprovalNotFoundException(UUID missionId) {
        super("Approval not found for missionId: " + missionId);
    }

    public ApprovalNotFoundException(String message) {
        super(message);
    }

    public ApprovalNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ApprovalNotFoundException(Throwable cause) {
        super("Approval not found", cause);
    }
}
