package io.tany.signalforge.common.exception;


public class WorkflowAlreadyRunningException extends RuntimeException {

    public WorkflowAlreadyRunningException() {
        super("Workflow is already running");
    }

    public WorkflowAlreadyRunningException(String message) {
        super(message);
    }

    public WorkflowAlreadyRunningException(String message, Throwable cause) {
        super(message, cause);
    }

    public WorkflowAlreadyRunningException(Throwable cause) {
        super("Workflow is already running", cause);
    }
}
