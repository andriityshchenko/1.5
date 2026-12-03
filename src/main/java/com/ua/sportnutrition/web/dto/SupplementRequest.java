package com.ua.sportnutrition.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SupplementRequest(
        @NotBlank(message = "Назва добавки не може бути порожньою")
        String name,
        @NotBlank(message = "Бренд не може бути порожнім")
        String brand,
        @NotNull(message = "Ціна є обов'язковою")
        @Positive(message = "Ціна має бути додатною")
        BigDecimal price,
        @NotNull(message = "Вага (у грамах) є обов'язковою")
        @Positive(message = "Вага має бути додатною")
        Integer weightGrams,
        String imageUrl,
        String description,
        @NotBlank(message = "Категорія не може бути порожньою")
        String category,
        String flavor) {
}
