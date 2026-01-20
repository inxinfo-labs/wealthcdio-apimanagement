package com.wealthcdioapimanagement.dto.response;

import java.time.LocalDateTime;

public record StateHistoryResponseDTO(
        String snapshot,
        LocalDateTime changedAt
) {}