package com.ua.sportnutrition.repository;

import com.ua.sportnutrition.domain.Supplement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface SupplementRepository {
    List<Supplement> findAll();
    Page<Supplement> findAll(Pageable pageable);
    Optional<Supplement> findById(Long id);
    List<Supplement> findByCategory(String category);
    Page<Supplement> findByCategory(String category, Pageable pageable);
    Supplement save(Supplement supplement);
    boolean deleteById(Long id);
}