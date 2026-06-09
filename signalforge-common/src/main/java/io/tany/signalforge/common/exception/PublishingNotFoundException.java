package io.tany.signalforge.common.exception;

public class PublishingNotFoundException extends RuntimeException {

    public PublishingNotFoundException() {
        super("Publishing record not found");
    }

    public PublishingNotFoundException(String message) {
        super(message);
    }

    public PublishingNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public PublishingNotFoundException(Throwable cause) {
        super("Publishing record not found", cause);
    }
}
