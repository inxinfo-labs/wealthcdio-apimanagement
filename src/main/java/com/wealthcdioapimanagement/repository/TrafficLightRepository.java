package com.wealthcdioapimanagement.repository;

import com.wealthcdioapimanagement.entity.TrafficLight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrafficLightRepository extends JpaRepository<TrafficLight, Long> {
    List<TrafficLight> findByIntersectionId(Long intersectionId);
}