package io.tany.signalforge.common.exception;

public class AgentExecutionException extends RuntimeException {

    public AgentExecutionException() {
        super("Agent execution failed");
    }

    public AgentExecutionException(String message) {
        super(message);
    }

    public AgentExecutionException(String message, Throwable cause) {
        super(message, cause);
    }

    public AgentExecutionException(Throwable cause) {
        super("Agent execution failed", cause);
    }
}