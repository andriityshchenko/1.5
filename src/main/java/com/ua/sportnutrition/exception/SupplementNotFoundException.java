package com.ua.sportnutrition.exception;

public class SupplementNotFoundException extends RuntimeException {

    public SupplementNotFoundException(Long id) {
        super("Добавку з id=" + id + " не знайдено");
    }
}
