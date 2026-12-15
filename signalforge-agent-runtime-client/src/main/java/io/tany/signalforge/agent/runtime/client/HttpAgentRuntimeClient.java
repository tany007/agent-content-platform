package io.tany.signalforge.agent.runtime.client;

import io.tany.signalforge.agent.runtime.client.dto.AgentRequest;
import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.common.exception.AgentExecutionException;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;
import java.util.Map;

@Component
public class HttpAgentRuntimeClient implements AgentRuntimeClient {

    private final RestTemplate restTemplate;
    private final String agentRuntimeBaseUrl;

    public HttpAgentRuntimeClient(RestTemplate restTemplate,
                                  @Value("${agent.runtime.base.url}") String agentRuntimeBaseUrl) {
        this.restTemplate = restTemplate;
        this.agentRuntimeBaseUrl = agentRuntimeBaseUrl;
    }

    /**
     * Executes an agent by sending a request to the Python Agent Runtime.
     *
     * @param missionId   The ID of the mission.
     * @param agentType   The type of agent to execute (e.g., "RESEARCH").
     * @param executionId A unique ID for this execution.
     * @return The response from the agent runtime.
     * @throws AgentExecutionException if the agent execution fails.
     */
    public AgentResponse executeAgent(
            UUID missionId,
            WorkflowStage agentType,
            UUID executionId,
            String input,
            Map<String, Object> variables) {
        AgentRequest request = AgentRequest.builder()
                .missionId(missionId)
                .agentType(agentType)
                .executionId(executionId)
                .input(input)
                .variables(variables)
                .build();

        URI url = UriComponentsBuilder.fromUriString(agentRuntimeBaseUrl)
                .path("/agents/execute")
                .build()
                .toUri();

        try {
            ResponseEntity<AgentResponse> responseEntity = restTemplate.postForEntity(url, request, AgentResponse.class);

            if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
                return responseEntity.getBody();
            }
            // Handle non-OK status codes from the agent runtime
            throw new AgentExecutionException("Agent runtime returned non-OK status: " + responseEntity.getStatusCode());

        } catch (HttpClientErrorException e) {
            // Handle HTTP client errors (e.g., 4xx, 5xx)
            throw new AgentExecutionException("Failed to execute agent: " + e.getMessage(), e);
        } catch (Exception e) {
            // Handle other potential exceptions (network issues, etc.)
            throw new AgentExecutionException("An error occurred while communicating with the agent runtime: " + e.getMessage(), e);
        }
    }
}
