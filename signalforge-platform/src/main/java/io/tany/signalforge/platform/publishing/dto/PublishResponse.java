package io.tany.signalforge.platform.publishing.dto;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.PublishingStatus;
import io.tany.signalforge.platform.publishing.entity.PublishedContent;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Getter
@Setter
public class PublishResponse {

    private UUID publishId;

    private UUID missionId;

    private PublishingPlatform platform;

    private PublishingStatus status;

    private Instant publishedAt;

    public static PublishResponse from(PublishedContent publishedContent) {

        return PublishResponse.builder()
                .publishId(publishedContent.getId())
                .missionId(publishedContent.getMissionId())
                .platform(publishedContent.getPlatform())
                .status(publishedContent.getStatus())
                .publishedAt(publishedContent.getPublishedAt())
                .build();
    }
}
