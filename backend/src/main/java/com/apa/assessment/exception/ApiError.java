package com.apa.assessment.exception;

import java.time.Instant;
import java.util.Map;

// Consistent error body for every failure; the frontend reads `message` and `fieldErrors`
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
