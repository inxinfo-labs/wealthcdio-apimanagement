package com.wealthcdioapimanagement.service;

import com.wealthcdioapimanagement.dto.response.StateHistoryResponseDTO;
import com.wealthcdioapimanagement.dto.response.TrafficLightStateResponseDTO;
import com.wealthcdioapimanagement.entity.Intersection;
import com.wealthcdioapimanagement.entity.StateHistory;
import com.wealthcdioapimanagement.entity.TrafficLight;
import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;
import com.wealthcdioapimanagement.exception.ConflictStateException;
import com.wealthcdioapimanagement.exception.ResourceNotFoundException;
import com.wealthcdioapimanagement.repository.IntersectionRepository;
import com.wealthcdioapimanagement.repository.StateHistoryRepository;
import com.wealthcdioapimanagement.repository.TrafficLightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
@Transactional
public class TrafficLightService {

    private final TrafficLightRepository trafficRepo;
    private final IntersectionRepository intersectionRepo;
    private final StateHistoryRepository historyRepo;

    // Thread-safety for state transitions
    private final ReentrantLock lock = new ReentrantLock();

    public TrafficLightService(TrafficLightRepository trafficRepo,
                               IntersectionRepository intersectionRepo,
                               StateHistoryRepository historyRepo) {
        this.trafficRepo = trafficRepo;
        this.intersectionRepo = intersectionRepo;
        this.historyRepo = historyRepo;
    }

    public void changeState(Long id, Map<Direction, LightColor> states) {
        lock.lock();
        try {
            Intersection i = intersectionRepo.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Intersection not found"));


            if (i.isPaused()) throw new IllegalStateException("Paused");

            boolean ns = states.get(Direction.NORTH) == LightColor.GREEN || states.get(Direction.SOUTH) == LightColor.GREEN;
            boolean ew = states.get(Direction.EAST) == LightColor.GREEN || states.get(Direction.WEST) == LightColor.GREEN;
            if (ns && ew) throw new ConflictStateException("Conflicting green signals");

            trafficRepo.findByIntersectionId(id)
                    .forEach(l -> {
                        if (states.containsKey(l.getDirection())) {
                            l.setColor(states.get(l.getDirection()));
                        }
                    });


            saveHistory(id, states);
        } finally {
            lock.unlock();
        }
    }

    public TrafficLightStateResponseDTO getCurrentState(Long id) {
        Intersection i = intersectionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intersection not found"));

        Map<Direction, LightColor> map = trafficRepo.findByIntersectionId(id)
                .stream().collect(Collectors.toMap(TrafficLight::getDirection, TrafficLight::getColor));

        return new TrafficLightStateResponseDTO(id, map, i.isPaused());
    }

    public List<StateHistoryResponseDTO> getHistory(Long id) {
        if (!intersectionRepo.existsById(id)) throw new ResourceNotFoundException("Intersection not found");
        return historyRepo.findByIntersectionId(id)
                .stream().map(h -> new StateHistoryResponseDTO(h.getStateSnapshot(), h.getChangedAt()))
                .toList();
    }

    public void pauseIntersection(Long id) {
        intersectionRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Intersection not found")).setPaused(true);
    }

    public void resumeIntersection(Long id) {
        intersectionRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Intersection not found")).setPaused(false);
    }

    private void saveHistory(Long id, Map<Direction, LightColor> states) {
        StateHistory h = new StateHistory();
        h.setIntersectionId(id);
        h.setStateSnapshot(states.toString());
        h.setChangedAt(LocalDateTime.now());
        historyRepo.save(h);
    }

    public Long createIntersection() {

        Intersection intersection = new Intersection();
        intersection.setPaused(false);
        intersectionRepo.saveAndFlush(intersection);

        List<TrafficLight> lights = List.of(
                new TrafficLight(intersection.getId(), Direction.NORTH, LightColor.RED),
                new TrafficLight(intersection.getId(), Direction.SOUTH, LightColor.RED),
                new TrafficLight(intersection.getId(), Direction.EAST,  LightColor.RED),
                new TrafficLight(intersection.getId(), Direction.WEST,  LightColor.RED)
        );

        trafficRepo.saveAll(lights);
        trafficRepo.flush();

        return intersection.getId();
    }


}

