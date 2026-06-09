package io.tany.signalforge.platform.publishing.controller;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.dto.PublishResponse;
import io.tany.signalforge.platform.publishing.service.PublishingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/publishing")
@Validated
public class PublishingController {

    private final PublishingService publishingService;

    public PublishingController(PublishingService publishingService) {
        this.publishingService = publishingService;
    }

    @PostMapping
    public ResponseEntity<PublishResponse> publish(@Valid @RequestBody PublishRequest request) {
        PublishResponse response = publishingService.publish(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/publish/{publishId}")
    public ResponseEntity<PublishResponse> getPublishedContent(@PathVariable UUID publishId) {
        PublishResponse response = publishingService.getPublishedContent(publishId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mission/{missionId}")
    public ResponseEntity<List<PublishResponse>> getPublishedContentByMissionId(@PathVariable UUID missionId) {
        List<PublishResponse> responses = publishingService.getPublishedContentByMissionId(missionId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/mission/{missionId}/platform/{platform}")
    public ResponseEntity<PublishResponse> getPublishedContentByMissionIdAndPlatform(
            @PathVariable UUID missionId,
            @PathVariable PublishingPlatform platform) {
        return publishingService.findByMissionIdAndPlatform(missionId, platform)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        // Log exception for production use
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
