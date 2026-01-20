package com.wealthcdioapimanagement.exception;

import java.time.LocalDateTime;

public class ErrorResponseDTO {
    private String message;
    private int status;
    private LocalDateTime timestamp;

    public ErrorResponseDTO(String message, int status) {
        this.message = message;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }
}