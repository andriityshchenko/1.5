# SportNutrition API — Практичне заняття 2.3

Spring Boot REST API магазину спортивного харчування. Сутність Supplement зберігається в PostgreSQL; схема й 20 стартових записів створюються Liquibase-міграціями.

## Стек

- Java 21, Spring Boot 3.4.1
- Spring Web, Spring Data JPA, PostgreSQL
- Liquibase, Testcontainers, JUnit 5, MockMvc

## Запуск

Потрібні Docker і JDK 21.

~~~powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
~~~

Застосунок доступний на http://localhost:8080. PostgreSQL запускається на порту 5432. Для тестів із чистою тимчасовою базою PostgreSQL у Docker:

~~~powershell
.\mvnw.cmd test
~~~

spring.jpa.hibernate.ddl-auto=validate: Hibernate перевіряє схему, а не створює її. Таблицю, seed-дані, VIEW і функцію додають окремі файли в src/main/resources/db/changelog/.

## Шари та пагінація

Сервіс і контролер працюють з інтерфейсом SupplementRepository. JpaSupplementRepositoryAdapter делегує операції Spring Data JpaRepository, тож спосіб зберігання не просочується у CRUD-сервіс. InMemorySupplementRepository доступний у профілі inmemory.

GET /api/supplements/page приймає стандартні параметри Spring Data:

- page — номер сторінки, починаючи з 0;
- size — кількість карток;
- sort=property,asc|desc — поле і напрям сортування; параметр можна повторити;
- category — необов'язковий фільтр, який використовує derived query findByCategoryIgnoreCase.

Відповідь — PageDto з картками та метаданими page, size, totalElements, totalPages. Page рахує загальну кількість записів; Slice повертає лише інформацію про наступний зріз і не потребує count-запиту.

## SQL VIEW і функція

GET /api/supplements/insights/categories читає агрегати з supplement_category_summary. GET /api/supplements/insights/count?category=Протеїн викликає count_supplements_by_category через нативний JPA-запит.

Приклади CRUD, сторінок, фільтра, VIEW і функції наведені у requests.md.