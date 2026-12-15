package io.tany.signalforge.platform.mission.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMissionRequest {

    private String title;

    private String objective;

    private String documentText;
}
