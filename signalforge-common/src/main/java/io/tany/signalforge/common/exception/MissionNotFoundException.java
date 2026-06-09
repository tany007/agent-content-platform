package io.tany.signalforge.common.exception;

public class MissionNotFoundException extends RuntimeException {

    public MissionNotFoundException() {
        super("Mission not found");
    }

    public MissionNotFoundException(String message) {
        super(message);
    }

    public MissionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public MissionNotFoundException(Throwable cause) {
        super("Mission not found", cause);
    }
}
