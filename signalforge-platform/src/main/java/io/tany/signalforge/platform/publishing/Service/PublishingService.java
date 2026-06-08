package io.tany.signalforge.platform.publishing.Service;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.PublishingStatus;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.dto.PublishResponse;
import io.tany.signalforge.platform.publishing.entity.PublishedContent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublishingService {

    PublishResponse publish(PublishRequest request);

    PublishResponse getPublishedContent(UUID publishId);

    List<PublishResponse> getPublishedContentByMissionId(UUID missionId);

    Optional<PublishResponse> findByMissionIdAndPlatform(UUID missionId, PublishingPlatform platform);

    void markPublishing(UUID publishId);

    void markPublished(UUID publishId);

    void markFailed(UUID publishId);
}
