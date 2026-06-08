package io.tany.signalforge.platform.publishing.dto;

import io.tany.signalforge.contracts.enums.PublishingPlatform;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PublishRequest {

    private UUID missionId;
    private PublishingPlatform platform;
}
