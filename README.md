# Spring Academy restful lab with Java 21 and spring-boot-starter-data-jpa

## What?

This project contains a simplified version of the [Spring Academy RESTful Application with Spring Boot Lab](https://spring.academy/courses/spring-boot/lessons/spring-boot-rest-app-lab).

It is a rewards-program backend for a restaurant network. Members hold accounts with credit cards and beneficiaries. When a dining charged to a registered card occurs at a participating restaurant, the account earns a reward that is split among its beneficiaries according to their allocation percentages.

## Why?

I implemented here my own solutions and there is some code that I want to keep :) Also this project uses latest spring boot stable version (3.3.4) to date, makes use of the starter data jpa and Java 21. The original one is from 2021 and uses vanilla spring data jpa and an older version of hibernate.

This repository is a lab. It is also used as a test bed for SonarQube tooling (see [Quality and CI](#quality-and-ci)).

## How?

```
$ java --version
java 21.0.2 2024-01-16 LTS

$ ./gradlew --version

------------------------------------------------------------
Gradle 8.10.2
------------------------------------------------------------

$ ./gradlew test

$ ./gradlew bootRun
```

The API is secured with JWT bearer tokens, so requests need a token. The project includes a token generator that signs one with the local key pair:

```
$ curl -H "Authorization: Bearer $(./gradlew -q generateJwtToken)" http://localhost:8080/accounts
```

**Note:** [hsqldb is running in server mode](https://github.com/lurodrig/hsqldb-in-server-mode)

## Project layout

Main sources are under `src/main/java/spring/academy/restful`:

| Package | Purpose                                                                                                                        |
| --- |--------------------------------------------------------------------------------------------------------------------------------|
| `accounts/` | `AccountManager` API and its JPA implementation (`internal/`).                                                                 |
| `rewards/` | Public reward types: `Dining`, `AccountContribution`, `RewardConfirmation`.                                                    |
| `rewards/internal/account/` | `Account`, `Beneficiary` and their JPA repositories.                                                                           |
| `rewards/internal/restaurant/` | `Restaurant`, the benefit percentage and the availability policies (`AlwaysAvailable`, `NeverAvailable`).                      |
| `rewards/internal/reward/` | `RewardRepository` and its JDBC implementation, which records reward confirmations.                                            |
| `web/` | REST controller (`AccountController`) and request objects.                                                                     |
| `config/` | Spring wiring: security, repositories, services and the dev database.                                                          |
| `config/authz/` | `AccountAuthorization`, the owner check used by `@PreAuthorize`.                                                               |
| `hsqldb/` | Starts the embedded HSQLDB serq:q!ver in the `dev` profile.                                                                    |
| `common/` | Value types for money (`MonetaryAmount`, `Percentage`) and dates (`SimpleDate`, `DateInterval`), with Spring property editors. |

Test sources live under `src/test/java` and include a token generator (`jwt/`) that is used by the `generateJwtToken` Gradle task.

## Domain model

- **Account**: a member account with a number, a name and a set of beneficiaries. The credit card numbers linked to an account are stored in `T_ACCOUNT_CREDIT_CARD`.
- **Beneficiary**: a person who receives part of an account's rewards. Each beneficiary has an allocation percentage and the savings accumulated so far.
- **Restaurant**: a participating establishment with a merchant number, a name, a benefit percentage and a benefit-availability policy. The policy decides whether a given account is eligible for a given dining.
- **Dining**: a charge of an amount to a credit card at a merchant on a date. A dining is eligible for a reward only when its card maps to an account and its merchant maps to a restaurant in the network.
- **Reward**: the result of confirming an eligible dining. It is stored in `T_REWARD` with a generated confirmation number, and returned as a `RewardConfirmation`.

## REST API

| Method | Path | Required scope |
| --- | --- | --- |
| `GET` | `/accounts` | `rewards:CUSTOMER` or `rewards:BANKER` |
| `GET` | `/accounts/{id}` | `rewards:CUSTOMER` or `rewards:BANKER`, and the returned account's name must equal the token subject (`@PostAuthorize`) |
| `POST` | `/accounts` | `rewards:BANKER` |
| `DELETE` | `/accounts/{accountId}` | `rewards:BANKER` |
| `GET` | `/accounts/{accountId}/beneficiaries/{beneficiaryName}` | `rewards:CUSTOMER` or `rewards:BANKER` |
| `POST` | `/accounts/{accountId}/beneficiaries` | `rewards:CUSTOMER` or `rewards:BANKER` |
| `DELETE` | `/accounts/{accountId}/beneficiaries/{beneficiaryName}` | `rewards:CUSTOMER` or `rewards:BANKER` |
| `PUT` | `/accounts/{accountId}` | `rewards:CUSTOMER` or `rewards:BANKER`, and the caller must own the account (`@authz.isOwnerOfTheAccount`) |
| `GET` | `/actuator/**` | `rewards:PROMETHEUS` |

Every other request requires an authenticated caller.

The `PUT` endpoint updates the beneficiary allocation percentages of an account. The owner check compares the token's subject with the account name.

## Security

- The application is an OAuth2 resource server that validates JWTs.
- In the `dev` profile, tokens are validated with the public key in `src/main/resources/keys/authz.pub`. The private key `keys/authz.pem` is in the same folder and is used only to sign tokens for local testing.
- Scopes are read from the token and mapped to Spring authorities as `SCOPE_<scope>`. The scopes used here are `rewards:CUSTOMER`, `rewards:BANKER` and `rewards:PROMETHEUS`.
- The `test` profile validates tokens against an external issuer (Auth0) instead of the local key pair.

### Generating a token

`./gradlew -q generateJwtToken` prints a signed token to standard output. The default claims are defined in `TokenGenerator` and `Constants`:

| Claim | Default |
| --- | --- |
| Subject | `johndoe` |
| Issuer | `http://localhost:9000` |
| Audience | `rewards-api` |
| Scopes | `rewards:BANKER`, `rewards:CUSTOMER` |
| Lifetime | 100000 seconds |

The subject matters for the `PUT /accounts/{accountId}` ownership check. The token is for `johndoe`, so it can only update an account whose name is `johndoe`.

## Data

- **Dev profile (default)**: an HSQLDB database named `rewards` is started in server mode on port `9002` (`hsqldb/HsqldbServer`, settings in `devdb/hsqldb.properties`). The application connects to `jdbc:hsqldb:hsql://localhost:9002/rewards` as user `sa`. Schema and seed data are loaded from `devdb/schema.sql` and `devdb/data.sql` on every start (`spring.sql.init.mode: always`). The database is in memory, so data is lost when the application stops.
- **Test profile**: a MySQL database at `localhost:3306/rewards`, with schema and data from `testdb/mysql_schema.sql` and `testdb/mysql_data.sql`. Credentials come from the `REWARDS_TEST_DB_USERNAME` and `REWARDS_TEST_DB_PASSWORD` environment variables.
- **Tables**: `T_ACCOUNT`, `T_ACCOUNT_CREDIT_CARD`, `T_ACCOUNT_BENEFICIARY`, `T_RESTAURANT`, `T_REWARD`.
- Accounts and restaurants are mapped with JPA. Reward confirmations are written with `JdbcTemplate`, using the sequence `S_REWARD_CONFIRMATION_NUMBER` for confirmation numbers.
- SQL is logged and pretty-printed in the `dev` profile (`spring.jpa.show-sql`).

## Monitoring

- Spring Boot Actuator exposes all endpoints (`management.endpoints.web.exposure.include: "*"`). Health details are always shown.
- Metrics are exported for Prometheus through `micrometer-registry-prometheus` at `/actuator/prometheus`. Access requires the `rewards:PROMETHEUS` scope.
- `src/main/resources/monitoring/prometheus.yml` is an example scrape configuration. It fetches a token from Auth0 with a client-credentials flow. The client ID and secret are placeholders.

## Testing

```
$ ./gradlew test
```

- Tests run on JUnit Platform (`useJUnitPlatform()`). Each test result is logged as passed, skipped or failed.
- JaCoCo writes the coverage report to `build/reports/jacoco/test/jacocoTestReport.xml` (used by SonarQube and GitLab) and an HTML report under `build/reports/jacoco/test/html`.
- Unit tests cover the value types (`MonetaryAmount`, `Percentage`, `SimpleDate`, `SimpleDateEditor`), the `Restaurant` aggregate, the request objects (`CreateAccountRequestTests`) and the account controller (`AccountControllerUnitTests`, a `@WebMvcTest` that loads the security configuration).
- `AccountIntegrationTests` is a `@SpringBootTest` that starts the application on a random port, signs a token with `TokenGenerator` and calls the account endpoints.
- No test in this repository activates the `test` profile, so the MySQL and Auth0 settings are not used by the default test run.

## Quality and CI

- **SonarQube**: the Gradle plugin is configured for the `sonar-support` organization and the `Sonar-Support_spring-academy-restful-lab` project on SonarQube Cloud.
- **GitHub Actions** (`.github/workflows/gradle.yml`): runs on pushes to `main` and `release-abc`, and on pull requests. It uses JDK 21 (Temurin), then runs `./gradlew build sonar`. The `SONAR_TOKEN` secret is required. Its history is fetched in full so the analysis can use it.
- **GitLab CI** (`.gitlab-ci.yml`): three stages, `build`, `test` and `analyze`, using the `gradle:alpine` image. The `test` stage publishes JUnit and JaCoCo reports, and `analyze` runs `gradle sonar`.

## Thanks

Model, JPA repositories, REST Controllers and SQL scripts taken from [spring academy labs](https://spring.academy/courses/spring-boot)
