package com.ua.sportnutrition.service.insights;

import com.ua.sportnutrition.repository.jpa.SupplementCategorySummaryProjection;
import com.ua.sportnutrition.repository.jpa.SupplementJpaRepository;
import com.ua.sportnutrition.web.insights.SupplementCategorySummaryDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!inmemory")
public class SupplementInsightsService {
    private final SupplementJpaRepository repository;

    public SupplementInsightsService(SupplementJpaRepository repository) {
        this.repository = repository;
    }

    public List<SupplementCategorySummaryDto> categorySummary() {
        return repository.findCategorySummary().stream().map(this::toDto).toList();
    }

    public long countByCategory(String category) {
        return repository.countByCategoryUsingFunction(category);
    }

    private SupplementCategorySummaryDto toDto(SupplementCategorySummaryProjection projection) {
        return new SupplementCategorySummaryDto(projection.getCategory(),
                projection.getSupplementCount(), projection.getAveragePrice());
    }
}