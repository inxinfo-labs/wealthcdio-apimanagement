package com.wealthcdioapimanagement.entity;

import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;
import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@Entity
@Table(name = "traffic_light")
public class TrafficLight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "intersection_id", nullable = false)
    private Long intersectionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Direction direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LightColor color;

    public TrafficLight() {}

    public TrafficLight(Long intersectionId, Direction direction, LightColor color) {
        this.intersectionId = intersectionId;
        this.direction = direction;
        this.color = color;
    }

    // getters & setters

}
