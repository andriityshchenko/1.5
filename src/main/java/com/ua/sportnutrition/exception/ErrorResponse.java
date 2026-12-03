package com.ua.sportnutrition.exception;

import java.util.List;

/**
 * Єдиний структурований формат відповіді API для помилок.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details) {

    public ErrorResponse {
        details = details == null ? List.of() : List.copyOf(details);
    }
}
