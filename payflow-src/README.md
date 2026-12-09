# PayFlow - Distributed Wallet & Ledger System

Six Maven modules, one database per service (see `docs/development-plan/`):

| Module | Type | Default port | Database |
|---|---|---|---|
| `gateway` | reactive (WebFlux), no database | 8080 | - |
| `services/auth-service` | servlet + JPA | 8081 | `auth_db` |
| `services/wallet-service` | servlet + JPA | 8082 | `wallet_db` |
| `services/ledger-service` | servlet + JPA | 8083 | `ledger_db` |
| `services/transaction-service` | servlet + JPA | 8084 | `transaction_db` |
| `payflow-common` | shared library (servlet services only) | - | - |

Current scope is the **project foundation only**: build, configuration, PostgreSQL connectivity, shared error
handling / correlation id / request logging, and a health API. No business features exist yet.

## Prerequisites
JDK 21, Maven 3.9+, Docker (Compose v2), `openssl`, bash (Git Bash on Windows).

## Run locally
```bash
# 1. Create local settings with random passwords (infrastructure/docker/.env, git-ignored)
./scripts/init-local-env.sh

# 2. Start PostgreSQL (creates the 4 databases and their roles on first start)
docker compose -f infrastructure/docker/docker-compose.yml up -d
docker compose -f infrastructure/docker/docker-compose.yml ps        # wait for "healthy"

# 3. Build
mvn -B clean install -DskipTests

# 4. Load the settings into your shell, then start a service (one terminal each)
set -a; source infrastructure/docker/.env; set +a
mvn -pl services/auth-service spring-boot:run
mvn -pl gateway spring-boot:run          # needs no database
```
Use `SPRING_PROFILES_ACTIVE=json` for JSON logs. Change a port with `SERVER_PORT`.

## Health API
```bash
curl -i http://localhost:8081/api/v1/health
```
```json
{"status":"UP","service":"auth-service","timestamp":"2026-12-09T04:00:00.123456Z","checks":{"database":"UP"}}
```
HTTP 200 when healthy; HTTP 503 with `"status":"DOWN"` when PostgreSQL is unreachable. The gateway returns the
same shape with `"checks":{}`. Every response carries an `X-Correlation-Id` header.

Errors from all servlet services use one body:
`{"timestamp","status","code","message","correlationId","path","retryable","details":[]}`.

## Tests
```bash
mvn -B test      # unit tests, no Docker needed (payflow-common + gateway)
mvn -B verify    # also runs the per-service integration tests; they start PostgreSQL via Testcontainers (Docker required)
```

## Reset the database
Provisioning runs only when the data volume is empty:
`docker compose -f infrastructure/docker/docker-compose.yml down -v` then `up -d` again.

## Status
See `docs/development-plan/DEVELOPMENT-STATUS.md` for what has and has not been verified.
