package io.tany.signalforge.common.exception;

public class WorkflowNotFoundException extends RuntimeException {

    public WorkflowNotFoundException() {
        super("Workflow not found");
    }

    public WorkflowNotFoundException(String message) {
        super(message);
    }

    public WorkflowNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public WorkflowNotFoundException(Throwable cause) {
        super("Workflow not found", cause);
    }
}
