package com.ua.sportnutrition.repository.jpa;

import com.ua.sportnutrition.domain.Supplement;
import com.ua.sportnutrition.repository.SupplementRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
@Profile("!inmemory")
public class JpaSupplementRepositoryAdapter implements SupplementRepository {
    private final SupplementJpaRepository jpaRepository;

    public JpaSupplementRepositoryAdapter(SupplementJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    @Override public List<Supplement> findAll() { return jpaRepository.findAll(); }
    @Override public Page<Supplement> findAll(Pageable pageable) { return jpaRepository.findAll(pageable); }
    @Override public Optional<Supplement> findById(Long id) { return jpaRepository.findById(id); }
    @Override public List<Supplement> findByCategory(String category) {
        return jpaRepository.findByCategoryIgnoreCase(category);
    }
    @Override public Page<Supplement> findByCategory(String category, Pageable pageable) {
        return jpaRepository.findByCategoryIgnoreCase(category, pageable);
    }
    @Override public Supplement save(Supplement supplement) { return jpaRepository.save(supplement); }
    @Override public boolean deleteById(Long id) {
        if (!jpaRepository.existsById(id)) return false;
        jpaRepository.deleteById(id);
        return true;
    }
}