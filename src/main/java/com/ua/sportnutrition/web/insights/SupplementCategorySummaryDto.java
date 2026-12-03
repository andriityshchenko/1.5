package com.ua.sportnutrition.web.insights;

import java.math.BigDecimal;

public record SupplementCategorySummaryDto(String category, Long supplementCount,
                                           BigDecimal averagePrice) {
}