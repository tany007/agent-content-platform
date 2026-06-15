package io.tany.signalforge.common.exception;

public class IllegalMissionStateException extends RuntimeException {

    public IllegalMissionStateException() {
        super("Illegal mission state");
    }

    public IllegalMissionStateException(String message) {
        super(message);
    }

    public IllegalMissionStateException(String message, Throwable cause) {
        super(message, cause);
    }

    public IllegalMissionStateException(Throwable cause) {
        super("Illegal mission state", cause);
    }
}