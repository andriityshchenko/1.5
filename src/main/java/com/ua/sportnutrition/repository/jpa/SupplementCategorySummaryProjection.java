package com.ua.sportnutrition.repository.jpa;

import java.math.BigDecimal;

public interface SupplementCategorySummaryProjection {
    String getCategory();
    Long getSupplementCount();
    BigDecimal getAveragePrice();
}