package com.ua.sportnutrition;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.sportnutrition.domain.Supplement;
import com.ua.sportnutrition.repository.jpa.SupplementJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class SportnutritionApplicationTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("sportnutrition")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired MockMvc mockMvc;
    @Autowired SupplementJpaRepository supplementRepository;
    @Autowired ObjectMapper objectMapper;

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeEach
    void cleanDatabase() {
        supplementRepository.deleteAllInBatch();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void returnsSortedPagesWithMetadata() throws Exception {
        seedProducts();

        mockMvc.perform(get("/api/supplements/page")
                        .param("page", "0").param("size", "10").param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(10)))
                .andExpect(jsonPath("$.totalElements", is(25)))
                .andExpect(jsonPath("$.totalPages", is(3)))
                .andExpect(jsonPath("$.content.length()", is(10)))
                .andExpect(jsonPath("$.content[0].price", closeTo(101.0, 0.01)));

        mockMvc.perform(get("/api/supplements/page")
                        .param("page", "1").param("size", "10").param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.content.length()", is(10)))
                .andExpect(jsonPath("$.content[0].price", closeTo(111.0, 0.01)));
    }

    @Test
    void filtersAndPaginatesByCategoryCaseInsensitively() throws Exception {
        seedProducts();

        mockMvc.perform(get("/api/supplements/page")
                        .param("category", "протеїн")
                        .param("page", "0").param("size", "10").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(20)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.content.length()", is(10)))
                .andExpect(jsonPath("$.content[0].price", closeTo(120.0, 0.01)));
    }

    @Test
    void crudUsesPostgresRepository() throws Exception {
        String createJson = """
                {"name":"Integration Whey","brand":"Test Brand","price":799.00,
                 "weightGrams":900,"imageUrl":"/test.png","description":"Created in integration test",
                 "category":"Протеїн","flavor":"Ваніль"}
                """;
        String updateJson = """
                {"name":"Updated Whey","brand":"Test Brand","price":899.00,
                 "weightGrams":900,"imageUrl":"/test.png","description":"Updated in integration test",
                 "category":"Протеїн","flavor":"Шоколад"}
                """;

        String created = mockMvc.perform(post("/api/supplements")
                        .contentType(MediaType.APPLICATION_JSON).content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Integration Whey")))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/supplements/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("Протеїн")));

        mockMvc.perform(put("/api/supplements/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON).content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Whey")));

        mockMvc.perform(delete("/api/supplements/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/supplements/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void viewAndStoredFunctionAreExposedThroughApi() throws Exception {
        supplementRepository.saveAll(List.of(
                supplement("Protein A", "Протеїн", "100.00"),
                supplement("Protein B", "Протеїн", "300.00"),
                supplement("Creatine A", "Креатин", "200.00")));

        String response = mockMvc.perform(get("/api/supplements/insights/categories"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode rows = objectMapper.readTree(response);
        JsonNode protein = StreamSupport.stream(rows.spliterator(), false)
                .filter(row -> row.get("category").asText().equals("Протеїн"))
                .findFirst().orElseThrow();
        assertThat(protein.get("supplementCount").asLong()).isEqualTo(2L);
        assertThat(protein.get("averagePrice").decimalValue()).isEqualByComparingTo("200.00");

        mockMvc.perform(get("/api/supplements/insights/count").param("category", "протеїн"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
    }

    private void seedProducts() {
        List<Supplement> products = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            String category = i <= 20 ? "Протеїн" : "Креатин";
            products.add(supplement("Integration Supplement " + i, category,
                    BigDecimal.valueOf(100 + i).toPlainString()));
        }
        supplementRepository.saveAll(products);
    }

    private Supplement supplement(String name, String category, String price) {
        return new Supplement(null, name, "Integration Brand", new BigDecimal(price), 500,
                null, "Integration test item", category, null);
    }
}