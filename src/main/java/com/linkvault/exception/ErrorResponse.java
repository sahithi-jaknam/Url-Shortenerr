package com.linkvault.exception;

import java.time.LocalDateTime;

/** The JSON body returned when something goes wrong. */
public record ErrorResponse(int status, String error, String message, LocalDateTime timestamp) {
}
