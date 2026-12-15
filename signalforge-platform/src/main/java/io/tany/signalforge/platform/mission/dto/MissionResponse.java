package io.tany.signalforge.platform.mission.dto;

import io.tany.signalforge.contracts.enums.MissionStatus;
import io.tany.signalforge.platform.mission.entity.Mission;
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
public class MissionResponse {

    private UUID id;

    private String title;

    private String objective;

    private String documentText;

    private MissionStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    public static MissionResponse from(Mission mission) {

        return MissionResponse.builder()
                .id(mission.getId())
                .title(mission.getTitle())
                .objective(mission.getObjective())
                .documentText(mission.getDocumentText())
                .status(mission.getStatus())
                .createdAt(mission.getCreatedAt())
                .updatedAt(mission.getUpdatedAt())
                .build();
    }
}
