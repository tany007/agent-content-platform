package io.tany.signalforge.platform.mission.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMissionRequest {

    private String title;

    private String objective;
}
