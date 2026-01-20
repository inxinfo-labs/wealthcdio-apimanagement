package com.wealthcdioapimanagement.dto.response;

import com.wealthcdioapimanagement.enums.Direction;
import com.wealthcdioapimanagement.enums.LightColor;

import java.util.Map;

public record TrafficLightStateResponseDTO(
        Long intersectionId,
        Map<Direction, LightColor> currentStates,
        boolean paused
) {}