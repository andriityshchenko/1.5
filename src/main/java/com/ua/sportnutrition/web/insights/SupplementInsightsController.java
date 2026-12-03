package com.ua.sportnutrition.web.insights;

import com.ua.sportnutrition.service.insights.SupplementInsightsService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Profile("!inmemory")
@RequestMapping("/api/supplements/insights")
public class SupplementInsightsController {
    private final SupplementInsightsService insightsService;

    public SupplementInsightsController(SupplementInsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @GetMapping("/categories")
    public List<SupplementCategorySummaryDto> categorySummary() {
        return insightsService.categorySummary();
    }

    @GetMapping("/count")
    public long countByCategory(@RequestParam String category) {
        return insightsService.countByCategory(category);
    }
}