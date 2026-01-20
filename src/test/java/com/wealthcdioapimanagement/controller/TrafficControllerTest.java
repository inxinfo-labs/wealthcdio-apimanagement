package com.wealthcdioapimanagement.controller;

import com.wealthcdioapimanagement.dto.response.StateHistoryResponseDTO;
import com.wealthcdioapimanagement.dto.response.TrafficLightStateResponseDTO;
import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;
import com.wealthcdioapimanagement.service.TrafficLightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrafficControllerTest {

    private TrafficLightService service;
    private TrafficController controller;

    @BeforeEach
    void setup() {
        service = mock(TrafficLightService.class);
        controller = new TrafficController(service);
    }

    @Test
    void testCreate() {
        when(service.createIntersection()).thenReturn(1L);

        ResponseEntity<?> response = controller.create();

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(Map.of("id", 1L), response.getBody());
        verify(service, times(1)).createIntersection();
    }

    @Test
    void testChange() {
        Map<Direction, LightColor> states = Map.of(Direction.NORTH, LightColor.GREEN);

        ResponseEntity<?> response = controller.change(1L, states);

        // Correct assertion
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("State updated", response.getBody());
        verify(service, times(1)).changeState(1L, states);
    }


    @Test
    void testState() {
        TrafficLightStateResponseDTO dto = new TrafficLightStateResponseDTO(
                1L, Map.of(Direction.NORTH, LightColor.RED), false
        );

        when(service.getCurrentState(1L)).thenReturn(dto);

        TrafficLightStateResponseDTO result = controller.state(1L);

        assertNotNull(result);
        assertEquals(1L, result.intersectionId());
        assertEquals(LightColor.RED, result.currentStates().get(Direction.NORTH));
        assertFalse(result.paused());
        verify(service, times(1)).getCurrentState(1L);
    }

    @Test
    void testHistory() {
        StateHistoryResponseDTO h1 = new StateHistoryResponseDTO("{NORTH=RED}", LocalDateTime.now());
        List<StateHistoryResponseDTO> history = List.of(h1);

        when(service.getHistory(1L)).thenReturn(history);

        List<StateHistoryResponseDTO> result = controller.history(1L);

        assertEquals(1, result.size());
        assertEquals("{NORTH=RED}", result.get(0).snapshot());
        verify(service, times(1)).getHistory(1L);
    }

    @Test
    void testPause() {
        controller.pause(1L);
        verify(service, times(1)).pauseIntersection(1L);
    }

    @Test
    void testResume() {
        controller.resume(1L);
        verify(service, times(1)).resumeIntersection(1L);
    }
}
