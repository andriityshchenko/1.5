package com.ua.sportnutrition.repository.jpa;

import com.ua.sportnutrition.domain.Supplement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SupplementJpaRepository extends JpaRepository<Supplement, Long> {
    List<Supplement> findByCategoryIgnoreCase(String category);
    Page<Supplement> findByCategoryIgnoreCase(String category, Pageable pageable);

    @Query(value = """
            SELECT category, supplement_count AS "supplementCount",
                   average_price AS "averagePrice"
            FROM supplement_category_summary
            ORDER BY category
            """, nativeQuery = true)
    List<SupplementCategorySummaryProjection> findCategorySummary();

    @Query(value = "SELECT count_supplements_by_category(:category)", nativeQuery = true)
    long countByCategoryUsingFunction(@Param("category") String category);
}