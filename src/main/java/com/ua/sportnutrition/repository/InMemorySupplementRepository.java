package com.ua.sportnutrition.repository;

import com.ua.sportnutrition.domain.Supplement;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemorySupplementRepository implements SupplementRepository {
    private final Map<Long, Supplement> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override public List<Supplement> findAll() { return new ArrayList<>(storage.values()); }
    @Override public Page<Supplement> findAll(Pageable pageable) { return toPage(findAll(), pageable); }
    @Override public Optional<Supplement> findById(Long id) { return Optional.ofNullable(storage.get(id)); }
    @Override public List<Supplement> findByCategory(String category) {
        return storage.values().stream().filter(s -> category.equalsIgnoreCase(s.getCategory())).toList();
    }
    @Override public Page<Supplement> findByCategory(String category, Pageable pageable) {
        return toPage(findByCategory(category), pageable);
    }
    @Override public Supplement save(Supplement supplement) {
        if (supplement.getId() == null) supplement.setId(sequence.incrementAndGet());
        storage.put(supplement.getId(), supplement);
        return supplement;
    }
    @Override public boolean deleteById(Long id) { return storage.remove(id) != null; }

    private Page<Supplement> toPage(List<Supplement> values, Pageable pageable) {
        List<Supplement> sorted = new ArrayList<>(values);
        if (pageable.getSort().isSorted()) sorted.sort(comparatorFor(pageable.getSort()));
        if (pageable.isUnpaged()) return new PageImpl<>(sorted);
        int start = (int) Math.min(pageable.getOffset(), sorted.size());
        int end = (int) Math.min((long) start + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(start, end), pageable, sorted.size());
    }
    private Comparator<Supplement> comparatorFor(Sort sort) {
        Comparator<Supplement> comparator = (left, right) -> 0;
        for (Sort.Order order : sort) {
            comparator = comparator.thenComparing((left, right) -> compare(left, right, order));
        }
        return comparator;
    }
    @SuppressWarnings("unchecked")
    private int compare(Supplement left, Supplement right, Sort.Order order) {
        Object a = propertyValue(left, order.getProperty());
        Object b = propertyValue(right, order.getProperty());
        int result;
        if (a == b) result = 0;
        else if (a == null) result = 1;
        else if (b == null) result = -1;
        else if (a instanceof String x && b instanceof String y)
            result = order.isIgnoreCase() ? x.compareToIgnoreCase(y) : x.compareTo(y);
        else if (a instanceof Comparable<?> && a.getClass().isInstance(b))
            result = ((Comparable<Object>) a).compareTo(b);
        else throw new IllegalArgumentException("Unsupported sort property: " + order.getProperty());
        return order.isDescending() ? -result : result;
    }
    private Object propertyValue(Supplement s, String property) {
        return switch (property) {
            case "id" -> s.getId();
            case "name" -> s.getName();
            case "brand" -> s.getBrand();
            case "price" -> s.getPrice();
            case "weightGrams" -> s.getWeightGrams();
            case "imageUrl" -> s.getImageUrl();
            case "description" -> s.getDescription();
            case "category" -> s.getCategory();
            case "flavor" -> s.getFlavor();
            default -> throw new IllegalArgumentException("Unsupported sort property: " + property);
        };
    }
}