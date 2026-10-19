# Automate Kicktipp

## Commands

- Use Java 21. Prefer the checked-in Maven wrapper:
  - `./mvnw test` runs the test suite.
  - `./mvnw test -Dtest=ClassName` runs one test class.
  - `./mvnw test -Dtest=ClassName#methodName` runs one test method.
  - `./mvnw package` builds the executable JAR at `target/automate-kicktipp.jar`.
- No separate lint command is configured.
- Run locally with the `local` profile after creating `application-local.yaml` from the `application.yaml` template:
  ```bash
  ./mvnw package -DskipTests
  SPRING_PROFILES_ACTIVE=local java -jar target/automate-kicktipp.jar
  ```

## Architecture

- This is a Java 21 Spring Boot application. `AutomateKicktippApplication` enables scheduling; the prediction job triggers `PredictMatchdaysForPredictionPlatformUserUseCase` from a cron expression.
- Use cases orchestrate domain flow through gateway interfaces. Keep business logic in use cases and implement external systems behind gateway adapters.
- Current adapters include:
  - Kicktipp prediction-platform integration using HTTP/Jsoup.
  - Football-data prediction generation using Spring `RestClient`.
  - Email notifications.
  - Configuration-backed prediction-platform user repository.
- The local-only controller exposes the prediction use case for manual triggering. Do not expose that controller outside the `local` profile.
- Production configuration is supplied as environment variables. Local configuration belongs in untracked `application-local.yaml`.

## Repository conventions

- Use English vocabulary throughout code. Domain terms: `predict`, `prediction league`, and `prediction platform`; do not introduce German alternatives.
- Constructor injection uses Lombok's `@RequiredArgsConstructor`.
- MapStruct mappers are Spring components. The compiler enforces `unmappedTargetPolicy=ERROR`; map every target field deliberately.
- Keep integrations platform-neutral at the gateway boundary so other prediction platforms can be added without changing use-case orchestration.
- CI runs `mvn test`; Docker builds `automate-kicktipp.jar` with Maven and runs it on Amazon Corretto 21.
