## Migration Report: spring-petclinic

### Summary
- Strategy: Full Native Quarkus (JAX-RS / CDI / Qute)
- Phases completed: 7/7
- Checks passed: 6/6

### Changes by Phase

| Phase | Files changed | Key changes |
|-------|--------------|-------------|
| 1. Build system | 1 | Replaced Spring Boot parent with Quarkus 3.34.3 BOM; swapped plugins |
| 2. Dependencies | 1 | Replaced Spring starters with Quarkus extensions (rest, rest-jackson, rest-qute, hibernate-orm-panache, hibernate-validator, cache, smallrye-health, webjars-locator, jdbc-h2/mysql/postgres) |
| 3. Data layer | 6 | Converted Spring Data JPA repositories to Panache repositories; updated entities (removed Spring-specific annotations); rewrote PetValidator and PetTypeFormatter |
| 4. Controllers | 5 | Converted @Controller/@RequestMapping to JAX-RS @Path/@GET/@POST; replaced Model+Thymeleaf with Qute TemplateInstance; replaced redirect: with Response.seeOther(); manual @FormParam binding |
| 5. Configuration | 2 | Rewrote application.properties for Quarkus; created import.sql for H2 seed data; removed profile-specific properties files |
| 6. Templates & assets | 12 | Converted all Thymeleaf templates to Qute syntax; moved static resources to META-INF/resources/; created Qute user tags (inputField, selectField); created layout template |
| 7. Tests & cleanup | 13 | Migrated all tests to @QuarkusTest + RestAssured + @InjectMock; deleted Spring-only test classes; removed Spring Boot main class and configuration classes |

### What migrated cleanly
- JPA entities needed minimal changes (just removing Spring-specific annotations like @XmlElement, @DateTimeFormat)
- Cache: @Cacheable → @CacheResult mapped 1:1
- Health: Spring Actuator health → quarkus-smallrye-health, automatic
- Webjars: worked with quarkus-webjars-locator (relocated to quarkus-web-dependency-locator)
- Unit tests (VetTests, CrashControllerTests, PetValidatorTests) needed minimal changes
- Database integration tests (ClinicServiceTests) mapped well to @QuarkusTest + @TestTransaction

### What required manual judgment
- **Controller layer**: No direct equivalent for Spring MVC's @ModelAttribute/@InitBinder pattern. Rebuilt entirely with @FormParam manual binding, which is more verbose but explicit.
- **View layer**: Thymeleaf → Qute is a complete syntax rewrite. Created Qute user tags (inputField, selectField) to replicate Spring MVC form tag library functionality.
- **Validation**: Spring's Validator interface (PetValidator) had no Quarkus equivalent. Rewrote to return Map<String, String> instead of populating Spring Errors object.
- **PetTypeFormatter**: Spring's Formatter<PetType> pattern (with Locale) doesn't exist in Quarkus. Converted to a plain CDI bean.
- **Template paths**: Changed /vets.html to /vets/list because RESTEasy Reactive doesn't handle dots in paths well.
- **Flash messages**: Spring MVC's RedirectAttributes/flash not available in JAX-RS. Used query parameters for redirect messages instead.
- **Test migration**: @WebMvcTest/MockMvc → @QuarkusTest/RestAssured changes test assertions from model/view inspection to HTTP response inspection. Lost ability to check specific model attributes and view names.
- **@InjectMock package**: Moved from io.quarkus.test.junit.mockito.InjectMock to io.quarkus.test.InjectMock in Quarkus 3.34.

### What was left as TODO
- No TODO comments were needed. All code was fully migrated.

### Code removed
- `PetClinicApplication.java` — Spring Boot main class (Quarkus auto-generates one)
- `PetClinicRuntimeHints.java` — GraalVM runtime hints (Quarkus handles natively)
- `CacheConfiguration.java` — Caffeine cache config (replaced by quarkus-cache extension)
- `WebConfiguration.java` — Spring MVC message converters config (not needed in Quarkus)
- `application-mysql.properties` / `application-postgres.properties` — replaced by Quarkus profile-prefixed properties in main application.properties
- `templates/fragments/` directory — Thymeleaf fragments replaced by Qute layout/tags
- `static/` directory — moved to `META-INF/resources/`
- `MySqlIntegrationTests.java` / `PostgresIntegrationTests.java` / `MysqlTestApplication.java` — Spring-specific integration tests with Testcontainers/Docker Compose
- `I18nPropertiesSyncTest.java` — Spring i18n property file sync test
- Spring-specific imports removed from entities: `@XmlElement`, `@XmlRootElement`, `@DateTimeFormat`, `ToStringCreator`, Spring's `Assert`

### Checks that failed initially
1. **Test compilation**: `@InjectMock` import was `io.quarkus.test.junit.mockito.InjectMock` (old package). Fixed to `io.quarkus.test.InjectMock`.
2. **VisitControllerTests**: Pet ID was set before `addPet()` — the `addPet()` method rejects pets with existing IDs. Fixed by setting ID after adding.
3. **ValidatorTests**: Validation messages returned in Spanish (system locale). Fixed by setting `Locale.setDefault(Locale.ENGLISH)`.

### Missing from skill references
- `@InjectMock` package change in Quarkus 3.31+ (moved to `io.quarkus.test.InjectMock`)
- `quarkus-junit5` → `quarkus-junit` artifact rename in Quarkus 3.31+
- `quarkus-webjars-locator` → `quarkus-web-dependency-locator` rename in Quarkus 3.11+
- `quarkus.hibernate-orm.database.generation` deprecated in favor of `quarkus.hibernate-orm.schema-management.strategy`
- `Owner.addPet()` only accepts new pets (isNew() == true) — relevant for test setup ordering
- No guidance on migrating Spring MVC flash attributes to JAX-RS (used query params as workaround)
