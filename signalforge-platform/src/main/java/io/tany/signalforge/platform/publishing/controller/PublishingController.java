package io.tany.signalforge.platform.publishing.controller;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.platform.publishing.Service.PublishingService;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.dto.PublishResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PublishingController {

    private final PublishingService publishingService;

    public PublishingController(PublishingService publishingService) {
        this.publishingService = publishingService;
    }

    @PostMapping("/publishing")
    public PublishResponse publish(@RequestBody PublishRequest request) {
        return publishingService.publish(request);
    }

    @GetMapping("/publish/{publishId}")
    public PublishResponse getPublishedContent(@PathVariable UUID publishId) {
        return publishingService.getPublishedContent(publishId);
    }

    @GetMapping("/publishing/mission/{missionId}")
    public List<PublishResponse> getPublishedContentByMissionId(@PathVariable UUID missionId) {
        return publishingService.getPublishedContentByMissionId(missionId);
    }

    @GetMapping("/publishing/mission/{missionId}/platform/{platform}")
    public Optional<PublishResponse> getPublishedContentByMissionIdAndPlatform(@PathVariable UUID missionId, @PathVariable PublishingPlatform platform) {
        return publishingService.findByMissionIdAndPlatform(missionId, platform);
    }

}
