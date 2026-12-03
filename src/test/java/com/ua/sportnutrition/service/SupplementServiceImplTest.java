package com.ua.sportnutrition.service;

import com.ua.sportnutrition.domain.Supplement;
import com.ua.sportnutrition.exception.SupplementNotFoundException;
import com.ua.sportnutrition.repository.SupplementRepository;
import com.ua.sportnutrition.service.mapper.SupplementMapper;
import com.ua.sportnutrition.web.dto.SupplementCardDto;
import com.ua.sportnutrition.web.dto.SupplementDetailDto;
import com.ua.sportnutrition.web.dto.SupplementRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SupplementServiceImplTest {

    private SupplementRepository repository;
    private SupplementMapper mapper;
    private SupplementServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(SupplementRepository.class);
        mapper = mock(SupplementMapper.class);
        service = new SupplementServiceImpl(repository, mapper);
    }

    @Test
    void findAll_whenCategoryIsNull_returnsAllMappedCards() {
        Supplement whey = sampleSupplement(1L);
        SupplementCardDto wheyCard = sampleCard(1L);

        when(repository.findAll()).thenReturn(List.of(whey));
        when(mapper.toCard(whey)).thenReturn(wheyCard);

        List<SupplementCardDto> result = service.findAll(null);

        assertThat(result).containsExactly(wheyCard);
        verify(repository).findAll();
        verify(repository, never()).findByCategory(org.mockito.ArgumentMatchers.anyString());
        verify(mapper).toCard(whey);
    }

    @Test
    void findAll_whenCategoryIsBlank_returnsAllMappedCards() {
        Supplement whey = sampleSupplement(1L);
        SupplementCardDto wheyCard = sampleCard(1L);

        when(repository.findAll()).thenReturn(List.of(whey));
        when(mapper.toCard(whey)).thenReturn(wheyCard);

        List<SupplementCardDto> result = service.findAll("   ");

        assertThat(result).containsExactly(wheyCard);
        verify(repository).findAll();
        verify(repository, never()).findByCategory(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void findAll_whenCategoryProvided_returnsFilteredMappedCards() {
        Supplement creatine = new Supplement(
                2L,
                "Creatine Monohydrate",
                "Universal Nutrition",
                new BigDecimal("620.00"),
                500,
                "/images/creatine.jpg",
                "Мікронізований креатин",
                "Креатин",
                "Без смаку");
        SupplementCardDto creatineCard = new SupplementCardDto(
                2L, "Creatine Monohydrate", "Universal Nutrition", new BigDecimal("620.00"), "/images/creatine.jpg");

        when(repository.findByCategory("Креатин")).thenReturn(List.of(creatine));
        when(mapper.toCard(creatine)).thenReturn(creatineCard);

        List<SupplementCardDto> result = service.findAll("Креатин");

        assertThat(result).containsExactly(creatineCard);
        verify(repository).findByCategory("Креатин");
        verify(repository, never()).findAll();
        verify(mapper).toCard(creatine);
    }

    @Test
    void findById_whenSupplementExists_returnsDetailDto() {
        Supplement supplement = sampleSupplement(1L);
        SupplementDetailDto expected = sampleDetail(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(supplement));
        when(mapper.toDetail(supplement)).thenReturn(expected);

        SupplementDetailDto result = service.findById(1L);

        assertThat(result).isEqualTo(expected);
        verify(repository).findById(1L);
        verify(mapper).toDetail(supplement);
    }

    @Test
    void findById_whenSupplementDoesNotExist_throwsSupplementNotFoundException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(SupplementNotFoundException.class)
                .hasMessageContaining("999");

        verify(repository).findById(999L);
        verifyNoInteractions(mapper);
    }

    @Test
    void create_savesWithNullIdAndReturnsDetailWithAssignedId() {
        SupplementRequest request = sampleRequest();
        Supplement mappedDomain = sampleSupplement(99L);
        Supplement savedEntity = sampleSupplement(10L);
        SupplementDetailDto expected = sampleDetail(10L);

        when(mapper.toDomain(request)).thenReturn(mappedDomain);
        when(repository.save(mappedDomain)).thenReturn(savedEntity);
        when(mapper.toDetail(savedEntity)).thenReturn(expected);

        SupplementDetailDto result = service.create(request);

        ArgumentCaptor<Supplement> captor = ArgumentCaptor.forClass(Supplement.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(result).isEqualTo(expected);
        assertThat(result.id()).isEqualTo(10L);
        verify(mapper).toDomain(request);
        verify(mapper).toDetail(savedEntity);
    }

    @Test
    void update_whenSupplementExists_updatesAndReturnsDetailDto() {
        Supplement existing = sampleSupplement(5L);
        SupplementRequest request = sampleRequest();
        Supplement mappedForUpdate = new Supplement();
        Supplement saved = sampleSupplement(5L);
        SupplementDetailDto expected = sampleDetail(5L);

        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(mapper.toDomain(request)).thenReturn(mappedForUpdate);
        when(repository.save(mappedForUpdate)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(expected);

        SupplementDetailDto result = service.update(5L, request);

        ArgumentCaptor<Supplement> captor = ArgumentCaptor.forClass(Supplement.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(5L);
        assertThat(result).isEqualTo(expected);
        verify(repository).findById(5L);
        verify(mapper).toDomain(request);
        verify(mapper).toDetail(saved);
    }

    @Test
    void update_whenSupplementDoesNotExist_throwsSupplementNotFoundException() {
        SupplementRequest request = sampleRequest();
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, request))
                .isInstanceOf(SupplementNotFoundException.class)
                .hasMessageContaining("999");

        verify(repository).findById(999L);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(mapper);
    }

    @Test
    void delete_whenSupplementExists_deletesSuccessfully() {
        when(repository.deleteById(3L)).thenReturn(true);

        service.delete(3L);

        verify(repository).deleteById(3L);
        verifyNoInteractions(mapper);
    }

    @Test
    void delete_whenSupplementDoesNotExist_throwsSupplementNotFoundException() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(SupplementNotFoundException.class)
                .hasMessageContaining("999");

        verify(repository).deleteById(999L);
        verifyNoInteractions(mapper);
    }

    private static Supplement sampleSupplement(Long id) {
        return new Supplement(
                id,
                "100% Whey Gold Standard",
                "Optimum Nutrition",
                new BigDecimal("1850.00"),
                2270,
                "/images/whey-gold.jpg",
                "Преміальний сироватковий протеїн",
                "Протеїн",
                "Подвійний шоколад");
    }

    private static SupplementCardDto sampleCard(Long id) {
        return new SupplementCardDto(
                id,
                "100% Whey Gold Standard",
                "Optimum Nutrition",
                new BigDecimal("1850.00"),
                "/images/whey-gold.jpg");
    }

    private static SupplementDetailDto sampleDetail(Long id) {
        return new SupplementDetailDto(
                id,
                "100% Whey Gold Standard",
                "Optimum Nutrition",
                new BigDecimal("1850.00"),
                2270,
                "/images/whey-gold.jpg",
                "Преміальний сироватковий протеїн",
                "Протеїн",
                "Подвійний шоколад");
    }

    private static SupplementRequest sampleRequest() {
        return new SupplementRequest(
                "100% Whey Gold Standard",
                "Optimum Nutrition",
                new BigDecimal("1850.00"),
                2270,
                "/images/whey-gold.jpg",
                "Преміальний сироватковий протеїн",
                "Протеїн",
                "Подвійний шоколад");
    }
}
