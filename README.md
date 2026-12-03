# SportNutrition API — Практичне заняття 1.5

Spring Boot REST API для магазину спортивного харчування (сутність **`Supplement`**) без бази даних із повним CRUD, валідацією вхідних даних, глобальною обробкою помилок та модульними й інтеграційними тестами.

## Стек

- Java 21
- Spring Boot 3.4.1 (`spring-boot-starter-web`, `spring-boot-starter-validation`, `spring-boot-starter-test`)
- JUnit 5, Mockito, AssertJ, MockMvc

## Що реалізовано в занятті 1.5

1. **Валідація вхідного DTO** (`SupplementRequest`):
   - `@NotBlank` для `name`, `brand`, `category`;
   - `@NotNull` та `@Positive` для `price`, `weightGrams`;
   - `@Valid` на параметрах `@RequestBody` у `POST /api/supplements` та `PUT /api/supplements/{id}` у `SupplementController`.
2. **Глобальна обробка помилок**:
   - `ErrorResponse` (`record`: `status`, `error`, `message`, `details`);
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) для формування єдиного формату відповіді:
     - `SupplementNotFoundException` → `404 Not Found` (`@ResponseStatus` із винятку прибрано);
     - `MethodArgumentNotValidException` → `400 Bad Request` із масивом `details` (`поле: повідомлення`);
     - `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` → `400 Bad Request`.
3. **Тести**:
   - `SupplementServiceImplTest` — ізольовані модульні тести сервісу з `mock(SupplementRepository)` та `mock(SupplementMapper)`;
   - `SupplementControllerTest` — інтеграційні тести web-шару (`@WebMvcTest` + `MockMvc` + `@MockBean` + `jsonPath`).

## Запуск тестів

> **Примітка:** Тести Mockito потребують JDK 21 (на новіших версіях JDK, як-от 25, self-attach агент Mockito може працювати нестабільно).

macOS / Linux:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Windows (PowerShell):

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-21"
.\mvnw.cmd test
```

## Звіт про тестове покриття

Останній прогін `./mvnw test` під Java 21: **24 тести — 0 помилок, 0 падінь, 0 пропущено** (`SupplementServiceImplTest`: 10, `SupplementControllerTest`: 13, `SportnutritionApplicationTests`: 1).

### Покриті сценарії

| Шар / Клас | Сценарій | Очікуваний результат |
|---|---|---|
| `SupplementServiceImplTest` | `findAll(null)` та `findAll("   ")` | Повертає всі картки без виклику `findByCategory` |
| `SupplementServiceImplTest` | `findAll("Креатин")` | Фільтрує через `findByCategory` без виклику `findAll` |
| `SupplementServiceImplTest` | `findById` (існуючий id) | Повертає `SupplementDetailDto` |
| `SupplementServiceImplTest` | `findById` (неіснуючий id) | Кидає `SupplementNotFoundException` |
| `SupplementServiceImplTest` | `create` | Скидає `id` у `null`, зберігає й повертає DTO з новим `id` |
| `SupplementServiceImplTest` | `update` (існуючий id) | Перевіряє існування, встановлює `id`, зберігає та повертає DTO |
| `SupplementServiceImplTest` | `update` (неіснуючий id) | Кидає `SupplementNotFoundException`, `save()` не викликається |
| `SupplementServiceImplTest` | `delete` (існуючий id) | Викликає `deleteById` без винятків |
| `SupplementServiceImplTest` | `delete` (неіснуючий id) | Кидає `SupplementNotFoundException` |
| `SupplementControllerTest` | `GET /api/supplements` | `200 OK`, перевірка списку й полів через `jsonPath` |
| `SupplementControllerTest` | `GET /api/supplements?category=Креатин` | `200 OK`, фільтрований список |
| `SupplementControllerTest` | `GET /api/supplements/{id}` (існуючий) | `200 OK`, повні деталі сутності |
| `SupplementControllerTest` | `GET /api/supplements/{id}` (неіснуючий) | `404 Not Found`, тіло `ErrorResponse` (`status`, `error`, `message`, `details`) |
| `SupplementControllerTest` | `GET /api/supplements/abc` (нечисловий id) | `400 Bad Request`, тіло `ErrorResponse`, сервіс не викликається |
| `SupplementControllerTest` | `POST /api/supplements` (валідний) | `201 Created`, створений `SupplementDetailDto` |
| `SupplementControllerTest` | `POST /api/supplements` (невалідний DTO) | `400 Bad Request`, `$.details` — масив помилок валідації, сервіс не викликається |
| `SupplementControllerTest` | `POST /api/supplements` (битий JSON) | `400 Bad Request`, тіло `ErrorResponse`, сервіс не викликається |
| `SupplementControllerTest` | `PUT /api/supplements/{id}` (валідний) | `200 OK`, оновлені деталі |
| `SupplementControllerTest` | `PUT /api/supplements/{id}` (неіснуючий) | `404 Not Found`, тіло `ErrorResponse` |
| `SupplementControllerTest` | `PUT /api/supplements/{id}` (невалідний DTO) | `400 Bad Request`, `$.details` із переліком проблем, сервіс не викликається |
| `SupplementControllerTest` | `DELETE /api/supplements/{id}` (існуючий) | `204 No Content` |
| `SupplementControllerTest` | `DELETE /api/supplements/{id}` (неіснуючий) | `404 Not Found`, тіло `ErrorResponse` |
| `SportnutritionApplicationTests` | `contextLoads` | Контекст Spring Boot успішно піднімається |

### Непокриті сценарії та причини

1. **Окремі модульні тести для `SupplementMapper` і `InMemorySupplementRepository`**: у практичному занятті 1.5 акцент зроблено на ізольованому тестуванні сервісу та `@WebMvcTest` для контролера. Маппер виконує просте копіювання полів, а репозиторій є тимчасовою in-memory реалізацією на базі `ConcurrentHashMap` (у наступних модулях замінюється на БД).
2. **Повні end-to-end тести контролер → сервіс → репозиторій без моків (`@SpringBootTest` + `MockMvc`/`TestRestTemplate`)**: у `@WebMvcTest` сервіс підмінено через `@MockBean`, тому наскрізні CRUD-сценарії з реальними даними `SupplementSeeder` не перевірялися автоматичними тестами (перевіряються вручну запитами з [requests.md](requests.md)).
3. **Необов'язкові поля DTO (`imageUrl`, `description`, `flavor`) та довжина рядків (`@Size`)**: для цих полів не додавалися жорсткі обмеження, щоб не блокувати створення записів без опису чи смаку; відповідно, граничні перевірки довжини тексту в тестах відсутні.
4. **Інші HTTP-помилки (`405 Method Not Allowed`, `415 Unsupported Media Type`, `500 Internal Server Error`)**: завдання вимагає обробку та тестування `404` і `400`; обробник загального `Exception` навмисно не додавався, щоб не перехоплювати стандартні системні винятки Spring MVC.
