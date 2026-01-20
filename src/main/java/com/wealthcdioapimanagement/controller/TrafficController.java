package com.wealthcdioapimanagement.controller;

import com.wealthcdioapimanagement.dto.response.StateHistoryResponseDTO;
import com.wealthcdioapimanagement.dto.response.TrafficLightStateResponseDTO;
import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;
import com.wealthcdioapimanagement.service.TrafficLightService;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/instersections")
public class TrafficController {


    private final TrafficLightService service;

    public TrafficController(TrafficLightService service) {
        this.service = service;
    }


    @PostMapping
    public ResponseEntity<?> create() {
        return ResponseEntity.status(201).body(Map.of("id", service.createIntersection()));
    }


    @PostMapping("/{id}/change")
    public ResponseEntity<?> change(@PathVariable Long id, @RequestBody Map<Direction, LightColor> states) {
        service.changeState(id, states);
        return ResponseEntity.ok("State updated");
    }


    @GetMapping("/{id}/state")
    public TrafficLightStateResponseDTO state(@PathVariable Long id) {
        return service.getCurrentState(id);
    }


    @GetMapping("/{id}/hisoty")
    public List<StateHistoryResponseDTO> history(@PathVariable Long id) {
        return service.getHistory(id);
    }


    @PostMapping("/{id}/pause")
    public void pause(@PathVariable Long id) {
        service.pauseIntersection(id);
    }


    @PostMapping("/{id}/resume")
    public void resume(@PathVariable Long id) {
        service.resumeIntersection(id);
    }
}
