package io.tany.signalforge.platform.mission.controller;

import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.dto.UpdateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Validated
public class MissionController {

    private final MissionService missionService;

    @Autowired
    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping("/mission/{id}")
    public ResponseEntity<MissionResponse> getMission(@PathVariable @Valid UUID id) {
        MissionResponse mission = missionService.getMission(id);
        return ResponseEntity.ok(mission);

    }

    @GetMapping("/missions")
    public ResponseEntity<List<MissionResponse>> getAllMissions() {
        List<MissionResponse> missions = missionService.getAllMissions();
        return ResponseEntity.ok(missions);

    }

    @PostMapping("/missions")
    @ResponseStatus(HttpStatus.CREATED) // Return 201 Created
    public ResponseEntity<MissionResponse> createMission(@Valid @RequestBody CreateMissionRequest request) {
        try {
            MissionResponse response = missionService.createMission(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to create mission", e);
        }
    }

    @PutMapping("/missions/{id}")
    public ResponseEntity<MissionResponse> updateMission(@PathVariable UUID id, @Valid @RequestBody UpdateMissionRequest request) {

        return ResponseEntity.ok(
                missionService.updateMission(id, request));
    }

    @DeleteMapping("/missions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteMission(@PathVariable UUID id) {
        missionService.deleteMission(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        // Log exception for production
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }


}
