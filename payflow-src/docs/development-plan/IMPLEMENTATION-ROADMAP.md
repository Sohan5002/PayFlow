# IMPLEMENTATION-ROADMAP

Order is fixed by the blueprint. Each module follows IMPLEMENT → COMPILE → TEST → REVIEW → FIX → FREEZE and is not started until the previous module is frozen and the user approves. File IDs refer to `FILE-IMPLEMENTATION-MAP.md`.

## Module 0 — Project Foundation

**Expected functionality:** Maven aggregator, module POMs, bootstrap classes, configs, Docker Compose, Postgres/Redis/Kafka scripts, env handling, docs.

**Dependencies / open inputs:** None (starting point).

**Expected functionality checklist**
- [ ] Run Maven wrapper generation and `./mvnw -B verify` (blocked B-1/B-2)
- [ ] Start infra and verify DB roles on the Docker image (B-3)
- [ ] Apply pending LLD corrections CR-1..CR-17 before relying on LLD details

**Files to implement (in this sequence)**

- Foundation files already exist (see DEVELOPMENT-STATUS.md); no new Java files.

**Unit tests (planned, none written)**
- [ ] Gateway context-load test (exists, not yet run)

**Integration tests (planned, none written)**
- [ ] Infra smoke: postgres/redis/kafka healthy; 4 DBs; ledger_app SELECT/INSERT only; topics exist

**Completion criteria**
- [ ] `./mvnw -B verify` green on all six modules
- [ ] Compose infra healthy, role permissions confirmed on Docker image
- [ ] Validation report has no BLOCKED items
- [ ] Review, fix, then FREEZE


## Module 1 — Authentication

**Expected functionality:** Registration (fail-fast, wallet confirmation via Wallet client), login, RS256 access tokens, refresh-token rotation, logout/revocation, service tokens, password hashing; plus shared error/correlation/JWT helpers in payflow-common.

**Dependencies / open inputs:** Module 0 frozen. Needs Wallet internal create endpoint only as a stub in tests (real Wallet arrives in Module 2). Open: A1/A2/A5 values, N1, N6, P-2, P-3.

**Expected functionality checklist**
- [ ] Registration: new user ACTIVE; PENDING_WALLET path; 409 rules (§5.2)
- [ ] Login: constant-time-ish compare, ACCOUNT_NOT_ACTIVATED
- [ ] Refresh rotation and reuse rejection; logout revokes
- [ ] Service-token issuance incl. ops scope
- [ ] Common: ErrorResponse/handler, correlation filter, JWT helper

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M1-01 | payflow-common | ErrorCode.java | `error` |
| 02 | M1-02 | payflow-common | ErrorResponse.java | `error` |
| 03 | M1-03 | payflow-common | ApiException.java | `error` |
| 04 | M1-04 | payflow-common | GlobalExceptionHandler.java | `error` |
| 05 | M1-05 | auth-service | UserStatus.java | `entity` |
| 06 | M1-06 | auth-service | User.java | `entity` |
| 07 | M1-07 | auth-service | RefreshToken.java | `entity` |
| 08 | M1-08 | auth-service | UserRepository.java | `repository` |
| 09 | M1-09 | auth-service | RefreshTokenRepository.java | `repository` |
| 10 | M1-10 | auth-service | AuthProperties.java | `config` |
| 11 | M1-11 | auth-service | RestClientConfig.java | `config` |
| 12 | M1-12 | payflow-common | JwtResourceServerConfig.java | `security` |
| 13 | M1-13 | auth-service | JwtKeyProvider.java | `security` |
| 14 | M1-14 | auth-service | PasswordConfig.java | `security` |
| 15 | M1-15 | auth-service | SecurityConfig.java | `security` |
| 16 | M1-16 | auth-service | RegisterRequest.java | `dto` |
| 17 | M1-17 | auth-service | RegisterResponse.java | `dto` |
| 18 | M1-18 | auth-service | LoginRequest.java | `dto` |
| 19 | M1-19 | auth-service | RefreshRequest.java | `dto` |
| 20 | M1-20 | auth-service | LogoutRequest.java | `dto` |
| 21 | M1-21 | auth-service | TokenResponse.java | `dto` |
| 22 | M1-22 | auth-service | ServiceTokenRequest.java | `dto` |
| 23 | M1-23 | auth-service | ServiceTokenResponse.java | `dto` |
| 24 | M1-24 | payflow-common | CorrelationIdFilter.java | `correlation` |
| 25 | M1-25 | payflow-common | RemoteCallSupport.java | `client` |
| 26 | M1-26 | auth-service | WalletClient.java | `client` |
| 27 | M1-27 | auth-service | TokenService.java | `service` |
| 28 | M1-28 | auth-service | RefreshTokenService.java | `service` |
| 29 | M1-29 | auth-service | ServiceTokenService.java | `service` |
| 30 | M1-30 | auth-service | LoginService.java | `service` |
| 31 | M1-31 | auth-service | RegistrationService.java | `service` |
| 32 | M1-32 | auth-service | AuthController.java | `controller` |
| 33 | M1-33 | auth-service | ServiceTokenController.java | `controller` |

**Unit tests (planned, none written)**
- [ ] RegistrationService (Mockito: WalletClient confirmed/unknown)
- [ ] TokenService claims (sub, jti, iss, aud, exp)
- [ ] RefreshTokenService hash/rotate/revoke
- [ ] LoginService unknown email vs wrong password
- [ ] GlobalExceptionHandler mapping, CorrelationIdFilter

**Integration tests (planned, none written)**
- [ ] LLD §10 #1 successful registration + login (Testcontainers PostgreSQL, stubbed Wallet)
- [ ] #2 duplicate and concurrent registration
- [ ] #3 Wallet down: 503, user stays PENDING_WALLET, retry succeeds
- [ ] #15 (Auth part) security checks
- [ ] Flyway V1 applies on empty DB; ddl-auto=validate passes

**Completion criteria**
- [ ] All Module 1 files implemented, no placeholders left in Module 1
- [ ] Unit + integration tests executed and passing (evidence recorded)
- [ ] Password stored only as BCrypt hash; no secrets in repo
- [ ] REVIEW → FIX → FREEZE


## Module 2 — Wallet

**Expected functionality:** Wallet creation, balance, reserve/settle/release holds, idempotent credit, row locking, internal paging endpoints.

**Dependencies / open inputs:** Module 1 (common error/security helpers). Open: A3 limits, shapes marked TBD in map.

**Expected functionality checklist**
- [ ] Create-if-absent wallet by userId
- [ ] Reserve with lock; settle with ascending-ID locking; release with tombstone; credit idempotent
- [ ] GET /api/v1/wallets/me; internal read/paging endpoints

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M2-01 | wallet-service | HoldStatus.java | `entity` |
| 02 | M2-02 | wallet-service | Wallet.java | `entity` |
| 03 | M2-03 | wallet-service | WalletHold.java | `entity` |
| 04 | M2-04 | wallet-service | WalletCredit.java | `entity` |
| 05 | M2-05 | wallet-service | WalletRepository.java | `repository` |
| 06 | M2-06 | wallet-service | WalletHoldRepository.java | `repository` |
| 07 | M2-07 | wallet-service | WalletCreditRepository.java | `repository` |
| 08 | M2-08 | wallet-service | SecurityConfig.java | `security` |
| 09 | M2-09 | wallet-service | CreateWalletRequest.java | `dto` |
| 10 | M2-10 | wallet-service | CreateWalletResponse.java | `dto` |
| 11 | M2-11 | wallet-service | WalletBalanceResponse.java | `dto` |
| 12 | M2-12 | wallet-service | InternalWalletResponse.java | `dto` |
| 13 | M2-13 | wallet-service | ReserveHoldRequest.java | `dto` |
| 14 | M2-14 | wallet-service | HoldResponse.java | `dto` |
| 15 | M2-15 | wallet-service | HoldStatusResponse.java | `dto` |
| 16 | M2-16 | wallet-service | ReleaseHoldRequest.java | `dto` |
| 17 | M2-17 | wallet-service | CreditRequest.java | `dto` |
| 18 | M2-18 | wallet-service | UserIdPageResponse.java | `dto` |
| 19 | M2-19 | wallet-service | WalletBalancePageResponse.java | `dto` |
| 20 | M2-20 | wallet-service | WalletService.java | `service` |
| 21 | M2-21 | wallet-service | HoldService.java | `service` |
| 22 | M2-22 | wallet-service | CreditService.java | `service` |
| 23 | M2-23 | wallet-service | WalletController.java | `controller` |
| 24 | M2-24 | wallet-service | InternalWalletController.java | `controller` |
| 25 | M2-25 | wallet-service | InternalHoldController.java | `controller` |

**Unit tests (planned, none written)**
- [ ] Wallet arithmetic (Math.*Exact, overflow, negative/zero)
- [ ] HoldService state transitions and replay rules (Mockito)

**Integration tests (planned, none written)**
- [ ] #5 insufficient balance (wallet part)
- [ ] #6 concurrent reserves: 20 x 10 on 100 -> exactly 10 succeed; opposite transfers no deadlock
- [ ] #16 money arithmetic
- [ ] Flyway V1 + CHECK constraints exercised

**Completion criteria**
- [ ] All Module 2 files implemented
- [ ] Concurrency test executed and passing
- [ ] Release-after-settle returns 409 CONFLICT (blueprint compensation rule)
- [ ] REVIEW → FIX → FREEZE


## Module 3 — Ledger

**Expected functionality:** Accounts, double-entry journals, immutable entries, post/reverse/cancel with per-transfer mutual exclusion, read endpoints.

**Dependencies / open inputs:** Module 1. Open: Q8/C15-style credential-split details for the ledger runtime role (Compose already splits users), P-6.

**Expected functionality checklist**
- [ ] Balanced-journal validation + deferred DB trigger
- [ ] Insert-only entities; runtime role SELECT/INSERT only
- [ ] Cancel tombstone; reversal; transaction-level lock per transferId

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M3-01 | ledger-service | JournalType.java | `entity` |
| 02 | M3-02 | ledger-service | Direction.java | `entity` |
| 03 | M3-03 | ledger-service | LedgerAccount.java | `entity` |
| 04 | M3-04 | ledger-service | Journal.java | `entity` |
| 05 | M3-05 | ledger-service | JournalEntry.java | `entity` |
| 06 | M3-06 | ledger-service | JournalCancellation.java | `entity` |
| 07 | M3-07 | ledger-service | LedgerAccountRepository.java | `repository` |
| 08 | M3-08 | ledger-service | JournalRepository.java | `repository` |
| 09 | M3-09 | ledger-service | JournalEntryRepository.java | `repository` |
| 10 | M3-10 | ledger-service | JournalCancellationRepository.java | `repository` |
| 11 | M3-11 | ledger-service | SecurityConfig.java | `security` |
| 12 | M3-12 | ledger-service | AccountRef.java | `dto` |
| 13 | M3-13 | ledger-service | JournalEntryRequest.java | `dto` |
| 14 | M3-14 | ledger-service | PostJournalRequest.java | `dto` |
| 15 | M3-15 | ledger-service | JournalResponse.java | `dto` |
| 16 | M3-16 | ledger-service | CancelResponse.java | `dto` |
| 17 | M3-17 | ledger-service | NetBalancePageResponse.java | `dto` |
| 18 | M3-18 | ledger-service | TrialBalanceResponse.java | `dto` |
| 19 | M3-19 | ledger-service | JournalService.java | `service` |
| 20 | M3-20 | ledger-service | LedgerReadService.java | `service` |
| 21 | M3-21 | ledger-service | InternalJournalController.java | `controller` |
| 22 | M3-22 | ledger-service | InternalLedgerReadController.java | `controller` |

**Unit tests (planned, none written)**
- [ ] JournalService balance validation
- [ ] Money arithmetic helpers

**Integration tests (planned, none written)**
- [ ] #7 debit=credit; unbalanced direct insert rejected by trigger; UPDATE/DELETE fail
- [ ] Post/cancel/reversal concurrency for same transferId
- [ ] Test with separate migration and runtime DB users

**Completion criteria**
- [ ] All Module 3 files implemented
- [ ] Immutability proven by tests (trigger + grants)
- [ ] REVIEW → FIX → FREEZE


## Module 4 — Transaction

**Expected functionality:** Transfer and top-up APIs, idempotency, explicit state machine, saga Reserve → Post → Settle, compensation order, unknown-outcome retry, outbox row written with final state, status/history APIs.

**Dependencies / open inputs:** Modules 1-3. Open: A1/A3 limits, N1, U1 values confirmation.

**Expected functionality checklist**
- [ ] Idempotent create (same key/body replay, different body 409)
- [ ] Orchestrator advance(): one step per call, lease
- [ ] Compensation: Wallet release BEFORE Ledger cancel/reversal; 409 SETTLED → complete forward
- [ ] Top-up after LEDGER_POSTED uses RETRY_FORWARD only
- [ ] MANUAL_REVIEW shown publicly as PROCESSING

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M4-01 | transaction-service | TransferState.java | `entity` |
| 02 | M4-02 | transaction-service | TransferType.java | `entity` |
| 03 | M4-03 | transaction-service | Transfer.java | `entity` |
| 04 | M4-04 | transaction-service | TransferStateHistory.java | `entity` |
| 05 | M4-05 | transaction-service | OutboxEvent.java | `entity` |
| 06 | M4-06 | transaction-service | TransferRepository.java | `repository` |
| 07 | M4-07 | transaction-service | TransferStateHistoryRepository.java | `repository` |
| 08 | M4-08 | transaction-service | OutboxEventRepository.java | `repository` |
| 09 | M4-09 | transaction-service | TransactionProperties.java | `config` |
| 10 | M4-10 | payflow-common | ServiceTokenProvider.java | `security` |
| 11 | M4-11 | transaction-service | SecurityConfig.java | `security` |
| 12 | M4-12 | transaction-service | CreateTransferRequest.java | `dto` |
| 13 | M4-13 | transaction-service | CreateTopUpRequest.java | `dto` |
| 14 | M4-14 | transaction-service | TransferResponse.java | `dto` |
| 15 | M4-15 | transaction-service | TransferPageResponse.java | `dto` |
| 16 | M4-16 | transaction-service | ClientCallResult.java | `client` |
| 17 | M4-17 | transaction-service | WalletClient.java | `client` |
| 18 | M4-18 | transaction-service | LedgerClient.java | `client` |
| 19 | M4-19 | transaction-service | TransferStateService.java | `service` |
| 20 | M4-20 | transaction-service | TransferOrchestrator.java | `service` |
| 21 | M4-21 | transaction-service | TransferService.java | `service` |
| 22 | M4-22 | transaction-service | TransferController.java | `controller` |
| 23 | M4-23 | transaction-service | TopUpController.java | `controller` |

**Unit tests (planned, none written)**
- [ ] TransferStateService transition table
- [ ] TransferOrchestrator decisions: SUCCESS / DEFINITE_REJECTION / UNKNOWN_OUTCOME (Mockito)
- [ ] Fingerprint and validation

**Integration tests (planned, none written)**
- [ ] #4 duplicate idempotency key
- [ ] #5 insufficient funds end-to-end
- [ ] #8 reservation failure, unknown outcome not compensated
- [ ] #9 timeout: 202 then recovery completes
- [ ] State change + outbox row atomic

**Completion criteria**
- [ ] All Module 4 files implemented
- [ ] Saga tests executed and passing
- [ ] No DB transaction held across a remote call (reviewed)
- [ ] REVIEW → FIX → FREEZE


## Module 5 — Kafka and Notifications

**Expected functionality:** Outbox relay and cleanup, Kafka config, idempotent notification consumer, DLT, simulated notifications via logs + DB records.

**Dependencies / open inputs:** Module 4 (outbox rows). Open: P-4 event payload type.

**Expected functionality checklist**
- [ ] Publish outside DB transaction, mark published after
- [ ] Consumer dedup via processed_events; ack after commit
- [ ] Retries then dead-letter

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M5-01 | transaction-service | ProcessedEvent.java | `notification` |
| 02 | M5-02 | transaction-service | NotificationLog.java | `notification` |
| 03 | M5-03 | transaction-service | ProcessedEventRepository.java | `notification` |
| 04 | M5-04 | transaction-service | NotificationLogRepository.java | `notification` |
| 05 | M5-05 | transaction-service | KafkaConfig.java | `config` |
| 06 | M5-06 | transaction-service | NotificationService.java | `notification` |
| 07 | M5-07 | transaction-service | NotificationConsumer.java | `notification` |
| 08 | M5-08 | transaction-service | OutboxRelayJob.java | `job` |
| 09 | M5-09 | transaction-service | OutboxCleanupJob.java | `job` |

**Unit tests (planned, none written)**
- [ ] NotificationService duplicate handling
- [ ] Relay job claim/mark logic

**Integration tests (planned, none written)**
- [ ] #10 Kafka duplicate delivery (Testcontainers Kafka + PostgreSQL)
- [ ] #11 outbox retry with broker down/up; crash between publish and mark

**Completion criteria**
- [ ] All Module 5 files implemented
- [ ] Duplicate-delivery and outbox-retry tests executed and passing
- [ ] REVIEW → FIX → FREEZE


## Module 6 — Gateway and Security

**Expected functionality:** Routes from LLD §5.1, JWT validation, revoked-jti check, public/internal separation, per-caller service permissions, rate limiting, correlation IDs, timeouts. Reactive; no dependency on payflow-common.

**Dependencies / open inputs:** Modules 1-4. Open: A5 rate-limit values, N6 key distribution, N7.

**Expected functionality checklist**
- [ ] /internal/** → 404 at the gateway
- [ ] Skip auth for register/login/refresh
- [ ] Fail open when Redis is down (D8), with warning log

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M6-01 | gateway | RateLimitConfig.java | `config` |
| 02 | M6-02 | gateway | CorrelationIdGatewayFilter.java | `filter` |
| 03 | M6-03 | gateway | JwtAuthenticationFilter.java | `filter` |

**Unit tests (planned, none written)**
- [ ] Filter unit tests (WebTestClient / mock exchange)

**Integration tests (planned, none written)**
- [ ] Testcontainers Redis: rate limit and revocation
- [ ] #15 security checks through the gateway

**Completion criteria**
- [ ] All Module 6 files implemented
- [ ] Routing and security tests executed and passing
- [ ] REVIEW → FIX → FREEZE


## Module 7 — Reconciliation

**Expected functionality:** Recovery job, stuck-transaction detection, MANUAL_REVIEW re-drive (U2), wallet↔ledger reconciliation with expected differences, registration reconciliation report, audit.

**Dependencies / open inputs:** Modules 2-5. Open: finding/redrive response shapes (TBD), N7.

**Expected functionality checklist**
- [ ] Recovery claims with SKIP LOCKED + lease
- [ ] Re-drive only from MANUAL_REVIEW with ops scope
- [ ] Reconciliation never changes balances; advisory lock

**Files to implement (in this sequence)**

| Seq | ID | Module | File | Package |
|---|---|---|---|---|
| 01 | M7-01 | transaction-service | ReconciliationRun.java | `reconciliation` |
| 02 | M7-02 | transaction-service | ReconciliationFinding.java | `reconciliation` |
| 03 | M7-03 | transaction-service | ReconciliationRunRepository.java | `reconciliation` |
| 04 | M7-04 | transaction-service | ReconciliationFindingRepository.java | `reconciliation` |
| 05 | M7-05 | transaction-service | RedriveRequest.java | `dto` |
| 06 | M7-06 | transaction-service | RedriveResponse.java | `dto` |
| 07 | M7-07 | transaction-service | ReconciliationFindingResponse.java | `dto` |
| 08 | M7-08 | transaction-service | RedriveService.java | `service` |
| 09 | M7-09 | transaction-service | ReconciliationService.java | `reconciliation` |
| 10 | M7-10 | transaction-service | InternalRedriveController.java | `controller` |
| 11 | M7-11 | transaction-service | InternalReconciliationController.java | `controller` |
| 12 | M7-12 | auth-service | RegistrationReconciliationJob.java | `job` |
| 13 | M7-13 | transaction-service | RecoveryJob.java | `job` |
| 14 | M7-14 | transaction-service | ReconciliationJob.java | `job` |

**Unit tests (planned, none written)**
- [ ] RedriveService rules (Mockito)
- [ ] ReconciliationService expected-difference logic

**Integration tests (planned, none written)**
- [ ] #12 reconciliation mismatch
- [ ] #13 manual review recovery
- [ ] #14 lease and recovery safety

**Completion criteria**
- [ ] All Module 7 files implemented
- [ ] Tests executed and passing
- [ ] REVIEW → FIX → FREEZE


## Module 8 — Testing and Finalization

**Expected functionality:** Gap-filling unit/integration/API/failure/concurrency tests, Docker Compose end-to-end, Swagger, README and architecture docs, interview notes.

**Dependencies / open inputs:** Modules 0-7 frozen.

**Expected functionality checklist**
- [ ] E2E through the gateway on the Compose stack
- [ ] Swagger docs per service
- [ ] Interview preparation notes

**Files to implement (in this sequence)**

- No new production Java files; test and documentation work only.

**Unit tests (planned, none written)**
- [ ] Fill coverage gaps found in earlier reviews

**Integration tests (planned, none written)**
- [ ] Compose-based end-to-end (tests/e2e)
- [ ] API tests (tests/api)
- [ ] All LLD §10 scenarios traced to an executed test

**Completion criteria**
- [ ] Every LLD §10 scenario mapped to executed evidence
- [ ] README + architecture docs updated
- [ ] Final FREEZE

