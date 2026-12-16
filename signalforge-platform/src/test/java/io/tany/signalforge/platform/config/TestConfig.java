package io.tany.signalforge.platform.config;

import io.tany.signalforge.agent.runtime.client.HttpAgentRuntimeClient;
import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.common.exception.AgentExecutionException;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary // Ensures this RestTemplate is used for tests if others exist
    public RestTemplate testRestTemplate() {
        // You might need to configure this RestTemplate further if it has specific interceptors, etc.
        return new RestTemplate();
    }

    @Bean
    @Primary // Make sure this mock is picked up when AgentRuntimeClient is needed
    public HttpAgentRuntimeClient agentRuntimeClient(RestTemplate restTemplate) throws AgentExecutionException {
        HttpAgentRuntimeClient mockClient = mock(HttpAgentRuntimeClient.class);

        // Configure the mock behavior for executeAgent
        // This example assumes a successful completion.
        // You might need different mocks for different test scenarios (e.g., agent failure).
        when(mockClient.executeAgent(
                any(UUID.class), any(WorkflowStage.class), any(UUID.class), nullable(String.class), any(Map.class)))
                .thenReturn(AgentResponse.builder()
                        .missionId(UUID.randomUUID()) // Placeholder
                        .agentType(WorkflowStage.RESEARCH)
                        .executionId(UUID.randomUUID()) // Placeholder
                        .status("COMPLETED") // Simulate successful completion
                        .output("Agent executed successfully.")
                        .build());

        return mockClient;

    }
}
