package com.wealthcdioapimanagement.service;

import com.wealthcdioapimanagement.dto.response.StateHistoryResponseDTO;
import com.wealthcdioapimanagement.dto.response.TrafficLightStateResponseDTO;
import com.wealthcdioapimanagement.entity.Intersection;
import com.wealthcdioapimanagement.entity.TrafficLight;
import com.wealthcdioapimanagement.entity.StateHistory;
import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;
import com.wealthcdioapimanagement.exception.ConflictStateException;
import com.wealthcdioapimanagement.exception.ResourceNotFoundException;
import com.wealthcdioapimanagement.repository.IntersectionRepository;
import com.wealthcdioapimanagement.repository.TrafficLightRepository;
import com.wealthcdioapimanagement.repository.StateHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrafficLightServiceTest {

    private TrafficLightRepository trafficRepo;
    private IntersectionRepository intersectionRepo;
    private StateHistoryRepository historyRepo;
    private TrafficLightService service;

    @BeforeEach
    void setup() {
        trafficRepo = mock(TrafficLightRepository.class);
        intersectionRepo = mock(IntersectionRepository.class);
        historyRepo = mock(StateHistoryRepository.class);

        service = new TrafficLightService(trafficRepo, intersectionRepo, historyRepo);
    }


    @Test
    void testChangeState_success() {
        Intersection intersection = new Intersection();
        intersection.setId(1L);
        intersection.setPaused(false);

        List<TrafficLight> lights = List.of(
                new TrafficLight(1L, Direction.NORTH, LightColor.RED),
                new TrafficLight(1L, Direction.SOUTH, LightColor.RED),
                new TrafficLight(1L, Direction.EAST, LightColor.RED),
                new TrafficLight(1L, Direction.WEST, LightColor.RED)
        );

        when(intersectionRepo.findById(1L)).thenReturn(Optional.of(intersection));
        when(trafficRepo.findByIntersectionId(1L)).thenReturn(lights);

        Map<Direction, LightColor> newStates = Map.of(
                Direction.NORTH, LightColor.GREEN,
                Direction.SOUTH, LightColor.GREEN,
                Direction.EAST, LightColor.RED,
                Direction.WEST, LightColor.RED
        );

        service.changeState(1L, newStates);

        // Verify traffic light colors updated
        assertEquals(LightColor.GREEN, lights.get(0).getColor());
        assertEquals(LightColor.GREEN, lights.get(1).getColor());
        assertEquals(LightColor.RED, lights.get(2).getColor());

        // Verify history saved
        verify(historyRepo, times(1)).save(any(StateHistory.class));
    }

    @Test
    void testChangeState_conflict() {
        Intersection intersection = new Intersection();
        intersection.setId(1L);
        intersection.setPaused(false);

        when(intersectionRepo.findById(1L)).thenReturn(Optional.of(intersection));

        Map<Direction, LightColor> invalidStates = Map.of(
                Direction.NORTH, LightColor.GREEN,
                Direction.EAST, LightColor.GREEN
        );

        assertThrows(ConflictStateException.class,
                () -> service.changeState(1L, invalidStates));
    }

    @Test
    void testChangeState_paused() {
        Intersection intersection = new Intersection();
        intersection.setId(1L);
        intersection.setPaused(true);

        when(intersectionRepo.findById(1L)).thenReturn(Optional.of(intersection));

        Map<Direction, LightColor> states = Map.of(Direction.NORTH, LightColor.GREEN);

        assertThrows(IllegalStateException.class,
                () -> service.changeState(1L, states));
    }

    @Test
    void testGetCurrentState_success() {
        Intersection intersection = new Intersection();
        intersection.setId(1L);
        intersection.setPaused(false);

        List<TrafficLight> lights = List.of(
                new TrafficLight(1L, Direction.NORTH, LightColor.RED),
                new TrafficLight(1L, Direction.SOUTH, LightColor.GREEN)
        );

        when(intersectionRepo.findById(1L)).thenReturn(Optional.of(intersection));
        when(trafficRepo.findByIntersectionId(1L)).thenReturn(lights);

        TrafficLightStateResponseDTO state = service.getCurrentState(1L);
        assertEquals(1L, state.intersectionId());
        assertFalse(state.paused());
        assertEquals(LightColor.RED, state.currentStates().get(Direction.NORTH));
        assertEquals(LightColor.GREEN, state.currentStates().get(Direction.SOUTH));
    }

    @Test
    void testGetCurrentState_notFound() {
        when(intersectionRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.getCurrentState(1L));
    }

    @Test
    void testGetHistory_success() {
        when(intersectionRepo.existsById(1L)).thenReturn(true);

        StateHistory h1 = new StateHistory();
        h1.setStateSnapshot("{NORTH=RED}");
        h1.setChangedAt(LocalDateTime.now());

        when(historyRepo.findByIntersectionId(1L)).thenReturn(List.of(h1));

        List<StateHistoryResponseDTO> history = service.getHistory(1L);
        assertEquals(1, history.size());
        assertEquals("{NORTH=RED}", history.get(0).snapshot());
    }

    @Test
    void testGetHistory_notFound() {
        when(intersectionRepo.existsById(1L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> service.getHistory(1L));
    }

    @Test
    void testPauseAndResumeIntersection() {
        Intersection intersection = new Intersection();
        intersection.setId(1L);
        intersection.setPaused(false);

        when(intersectionRepo.findById(1L)).thenReturn(Optional.of(intersection));

        service.pauseIntersection(1L);
        assertTrue(intersection.isPaused());

        service.resumeIntersection(1L);
        assertFalse(intersection.isPaused());
    }

    @Test
    void testPauseIntersection_notFound() {
        when(intersectionRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.pauseIntersection(1L));
    }

    @Test
    void testResumeIntersection_notFound() {
        when(intersectionRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.resumeIntersection(1L));
    }
}
