# SentinelPay — Transaction Monitoring & Fraud-Scoring API

A Spring Boot microservice that scores payment transactions for fraud in real
time. Each transaction is run through a configurable **rule engine** that
produces a risk score (0–100) and a decision — **APPROVE**, **REVIEW** or
**DECLINE** — and anything suspicious raises a **fraud alert** for an analyst to
action.

Built to practise production-style backend engineering: layered architecture,
stateless JWT security with role-based access, Flyway-managed schema, RFC 7807
error responses, OpenAPI docs, a test suite, Docker, and CI.

> Demo/portfolio project. The fraud rules are illustrative heuristics, not a
> real scoring model.

---

## Why this design

Fraud scoring is a good fit for an **open/closed rule engine**: new heuristics
arrive constantly, and you want to add one without touching the others or the
orchestration. Here every rule is a `FraudRule` Spring bean; the engine receives
`List<FraudRule>` by injection and runs them all, so **adding a rule is just
adding a class** — no registration, no `if/else` ladder.

```
POST /api/transactions
        │
        ▼
TransactionService ──► assembles RuleContext (account, amount, velocity count, …)
        │
        ▼
   FraudEngine ──► runs every FraudRule, sums weights → score (0–100) → decision
        │                     ├── AmountThresholdRule
        │                     ├── VelocityRule
        │                     ├── CountryMismatchRule
        │                     ├── NightTimeRule
        │                     ├── BlacklistedMerchantRule
        │                     └── DormantAccountRule
        ▼
  APPROVE → post balance        REVIEW / DECLINE → persist + raise FraudAlert
```

### Fraud rules

| Rule | Fires when | Weight |
|---|---|---|
| `AMOUNT_THRESHOLD` | amount exceeds the high-value cap | +20 … +40 (scales) |
| `VELOCITY` | too many transactions in the time window | +15 … +45 |
| `COUNTRY_MISMATCH` | origin country ≠ account home country | +25 |
| `NIGHT_TIME` | transaction between 00:00–05:00 UTC | +10 |
| `BLACKLISTED_MERCHANT` | merchant is on the blocklist | +60 |
| `DORMANT_ACCOUNT` | sudden activity on a long-idle account | +20 … +30 |

Score ≥ 50 → **REVIEW**, ≥ 80 → **DECLINE** (thresholds are configurable).

---

## Tech stack

Java 21 · Spring Boot 3.3 (Web, Data JPA, Security, Validation, Actuator) ·
Spring Security + **JWT** (jjwt) · **Flyway** migrations · H2 (dev) / PostgreSQL
(prod) · **springdoc OpenAPI** · JUnit 5 + Mockito + Spring Security Test ·
**Docker** / docker-compose · GitHub Actions CI.

---

## Running it

### Locally (H2, no setup)

Uses the bundled Maven wrapper, so you only need a JDK 17+ installed — no local Maven:

```bash
./mvnw spring-boot:run        # Windows: .\mvnw spring-boot:run
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

### With Docker + PostgreSQL

```bash
docker compose up --build
```

### Seeded demo credentials

| Role | Email | Password |
|---|---|---|
| ADMIN | `admin@sentinelpay.dev` | `admin12345` |
| ANALYST | `analyst@sentinelpay.dev` | `analyst12345` |
| USER | `user@sentinelpay.dev` | `user12345` |

Three demo accounts (`ACCT1000000001`–`3`) are seeded too. See
[`requests.http`](requests.http) for a ready-to-run request flow.

---

## API overview

| Method & path | Auth | Purpose |
|---|---|---|
| `POST /api/auth/register` | public | Register, returns a JWT |
| `POST /api/auth/login` | public | Authenticate, returns a JWT |
| `POST /api/accounts` | ADMIN | Open an account |
| `GET /api/accounts` · `/{number}` | any user | List / fetch accounts |
| `POST /api/transactions` | any user | Submit a transaction for scoring |
| `GET /api/transactions?accountNumber=` | any user | Transaction history |
| `GET /api/fraud-alerts` | ANALYST/ADMIN | List open alerts (highest risk first) |
| `PATCH /api/fraud-alerts/{id}/review` | ANALYST/ADMIN | Resolve an alert |

### Example

```bash
# log in
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"user@sentinelpay.dev","password":"user12345"}' | jq -r .token)

# a blacklisted merchant, abroad, high value -> DECLINE
curl -s localhost:8080/api/transactions -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"accountNumber":"ACCT1000000002","amount":250000.00,
       "originCountry":"RU","merchantId":"MERCH-DARKBAZAAR","merchantCategory":"gambling"}'
```

```json
{
  "reference": "TXN-…",
  "status": "DECLINED",
  "riskScore": 85,
  "decision": "DECLINE",
  "triggeredRules": ["AMOUNT_THRESHOLD", "COUNTRY_MISMATCH", "BLACKLISTED_MERCHANT"],
  "riskReason": "AMOUNT_THRESHOLD (+20): …; COUNTRY_MISMATCH (+25): …; BLACKLISTED_MERCHANT (+60): …"
}
```

---

## Project layout

```
src/main/java/com/sentinelpay/
├── config/        # properties binding, OpenAPI, data seeding
├── security/      # JWT filter, security config, user-details service
├── user/          # registration/login, User entity
├── account/       # accounts
├── transaction/   # transaction flow (orchestrates scoring)
├── fraud/         # rule engine, rules, fraud alerts
├── common/        # auditing base entity
└── exception/     # RFC 7807 global error handling
src/main/resources/db/migration/   # Flyway V1 schema, V2 seed data
src/test/java/...                   # unit + integration tests
```

## Testing

```bash
./mvnw test                   # Windows: .\mvnw test
```

- **Unit tests** for the rule engine and individual rules (pure, no Spring).
- **Integration tests** (`@SpringBootTest` + MockMvc) covering auth, role-based
  access, the full scoring flow, and validation error responses.

## Security notes

- Passwords are **BCrypt**-hashed; the API is **stateless** (JWT bearer tokens).
- Role-based access via method-level `@PreAuthorize`.
- The demo JWT secret and seeded users are for local use only — override
  `SENTINELPAY_SECURITY_JWT_SECRET` and remove the seeder before any real deploy.

## License

MIT
