# DEVELOPMENT-STATUS

Single place to see progress. Update after every module step. A status is only advanced on **executed evidence**; nothing below has been compiled with Maven or tested.

Last updated: 2026-12-03. (The request that defined this tracker was cut off after "File"; columns below are my reading: module status, per-file status, tests, review, blockers. Tell me if you wanted something else.)

## Module status

| Module | Name | Status | Compiled | Unit tests | Integration tests | Reviewed | Frozen |
|---|---|---|---|---|---|---|---|
| 0 | Project Foundation | IMPLEMENTED 2026-12-09 (POMs, YAML, compose, health API, error/correlation/logging, tests written). Build/test/startup NOT yet executed | No (Maven unreachable) | written, not run | written, not run | Partly | No |
| 1 | Authentication | NOT STARTED (placeholders only) | No | none | none | No | No |
| 2 | Wallet | NOT STARTED (placeholders only) | No | none | none | No | No |
| 3 | Ledger | NOT STARTED (placeholders only) | No | none | none | No | No |
| 4 | Transaction | NOT STARTED (placeholders only) | No | none | none | No | No |
| 5 | Kafka and Notifications | NOT STARTED (placeholders only) | No | none | none | No | No |
| 6 | Gateway and Security | NOT STARTED (placeholders only) | No | none | none | No | No |
| 7 | Reconciliation | NOT STARTED (placeholders only) | No | none | none | No | No |
| 8 | Testing and Finalization | NOT STARTED (placeholders only) | No | none | none | No | No |

Legend for files: **PLACEHOLDER** = empty type exists; **IMPLEMENTED** / **COMPILED** / **TESTED** / **REVIEWED** / **FROZEN** advance in that order.

## File status

Placeholder compile check: all 159 non-Spring-dependent main sources (placeholders + package-info files) compiled with plain `javac` on 2026-12-03 (rc 0). The five `*Application` classes need Spring jars and were not compiled. No Maven build has run.

| ID | Module | File | Planned module | Status | Tests |
|---|---|---|---|---|---|
| M1-01 | payflow-common | ErrorCode.java | 1 | IMPLEMENTED (pulled forward into Foundation) | payflow-common unit tests (not run) |
| M1-02 | payflow-common | ErrorResponse.java | 1 | IMPLEMENTED (pulled forward into Foundation) | payflow-common unit tests (not run) |
| M1-03 | payflow-common | ApiException.java | 1 | IMPLEMENTED (pulled forward into Foundation) | payflow-common unit tests (not run) |
| M1-04 | payflow-common | GlobalExceptionHandler.java | 1 | IMPLEMENTED (pulled forward into Foundation) | payflow-common unit tests (not run) |
| M1-05 | auth-service | UserStatus.java | 1 | PLACEHOLDER | none |
| M1-06 | auth-service | User.java | 1 | PLACEHOLDER | none |
| M1-07 | auth-service | RefreshToken.java | 1 | PLACEHOLDER | none |
| M1-08 | auth-service | UserRepository.java | 1 | PLACEHOLDER | none |
| M1-09 | auth-service | RefreshTokenRepository.java | 1 | PLACEHOLDER | none |
| M1-10 | auth-service | AuthProperties.java | 1 | PLACEHOLDER | none |
| M1-11 | auth-service | RestClientConfig.java | 1 | PLACEHOLDER | none |
| M1-12 | payflow-common | JwtResourceServerConfig.java | 1 | PLACEHOLDER | none |
| M1-13 | auth-service | JwtKeyProvider.java | 1 | PLACEHOLDER | none |
| M1-14 | auth-service | PasswordConfig.java | 1 | PLACEHOLDER | none |
| M1-15 | auth-service | SecurityConfig.java | 1 | PLACEHOLDER | none |
| M1-16 | auth-service | RegisterRequest.java | 1 | PLACEHOLDER | none |
| M1-17 | auth-service | RegisterResponse.java | 1 | PLACEHOLDER | none |
| M1-18 | auth-service | LoginRequest.java | 1 | PLACEHOLDER | none |
| M1-19 | auth-service | RefreshRequest.java | 1 | PLACEHOLDER | none |
| M1-20 | auth-service | LogoutRequest.java | 1 | PLACEHOLDER | none |
| M1-21 | auth-service | TokenResponse.java | 1 | PLACEHOLDER | none |
| M1-22 | auth-service | ServiceTokenRequest.java | 1 | PLACEHOLDER | none |
| M1-23 | auth-service | ServiceTokenResponse.java | 1 | PLACEHOLDER | none |
| M1-24 | payflow-common | CorrelationIdFilter.java | 1 | IMPLEMENTED (pulled forward into Foundation) | payflow-common unit tests (not run) |
| M1-25 | payflow-common | RemoteCallSupport.java | 1 | PLACEHOLDER | none |
| M1-26 | auth-service | WalletClient.java | 1 | PLACEHOLDER | none |
| M1-27 | auth-service | TokenService.java | 1 | PLACEHOLDER | none |
| M1-28 | auth-service | RefreshTokenService.java | 1 | PLACEHOLDER | none |
| M1-29 | auth-service | ServiceTokenService.java | 1 | PLACEHOLDER | none |
| M1-30 | auth-service | LoginService.java | 1 | PLACEHOLDER | none |
| M1-31 | auth-service | RegistrationService.java | 1 | PLACEHOLDER | none |
| M1-32 | auth-service | AuthController.java | 1 | PLACEHOLDER | none |
| M1-33 | auth-service | ServiceTokenController.java | 1 | PLACEHOLDER | none |
| M2-01 | wallet-service | HoldStatus.java | 2 | PLACEHOLDER | none |
| M2-02 | wallet-service | Wallet.java | 2 | PLACEHOLDER | none |
| M2-03 | wallet-service | WalletHold.java | 2 | PLACEHOLDER | none |
| M2-04 | wallet-service | WalletCredit.java | 2 | PLACEHOLDER | none |
| M2-05 | wallet-service | WalletRepository.java | 2 | PLACEHOLDER | none |
| M2-06 | wallet-service | WalletHoldRepository.java | 2 | PLACEHOLDER | none |
| M2-07 | wallet-service | WalletCreditRepository.java | 2 | PLACEHOLDER | none |
| M2-08 | wallet-service | SecurityConfig.java | 2 | PLACEHOLDER | none |
| M2-09 | wallet-service | CreateWalletRequest.java | 2 | PLACEHOLDER | none |
| M2-10 | wallet-service | CreateWalletResponse.java | 2 | PLACEHOLDER | none |
| M2-11 | wallet-service | WalletBalanceResponse.java | 2 | PLACEHOLDER | none |
| M2-12 | wallet-service | InternalWalletResponse.java | 2 | PLACEHOLDER | none |
| M2-13 | wallet-service | ReserveHoldRequest.java | 2 | PLACEHOLDER | none |
| M2-14 | wallet-service | HoldResponse.java | 2 | PLACEHOLDER | none |
| M2-15 | wallet-service | HoldStatusResponse.java | 2 | PLACEHOLDER | none |
| M2-16 | wallet-service | ReleaseHoldRequest.java | 2 | PLACEHOLDER | none |
| M2-17 | wallet-service | CreditRequest.java | 2 | PLACEHOLDER | none |
| M2-18 | wallet-service | UserIdPageResponse.java | 2 | PLACEHOLDER | none |
| M2-19 | wallet-service | WalletBalancePageResponse.java | 2 | PLACEHOLDER | none |
| M2-20 | wallet-service | WalletService.java | 2 | PLACEHOLDER | none |
| M2-21 | wallet-service | HoldService.java | 2 | PLACEHOLDER | none |
| M2-22 | wallet-service | CreditService.java | 2 | PLACEHOLDER | none |
| M2-23 | wallet-service | WalletController.java | 2 | PLACEHOLDER | none |
| M2-24 | wallet-service | InternalWalletController.java | 2 | PLACEHOLDER | none |
| M2-25 | wallet-service | InternalHoldController.java | 2 | PLACEHOLDER | none |
| M3-01 | ledger-service | JournalType.java | 3 | PLACEHOLDER | none |
| M3-02 | ledger-service | Direction.java | 3 | PLACEHOLDER | none |
| M3-03 | ledger-service | LedgerAccount.java | 3 | PLACEHOLDER | none |
| M3-04 | ledger-service | Journal.java | 3 | PLACEHOLDER | none |
| M3-05 | ledger-service | JournalEntry.java | 3 | PLACEHOLDER | none |
| M3-06 | ledger-service | JournalCancellation.java | 3 | PLACEHOLDER | none |
| M3-07 | ledger-service | LedgerAccountRepository.java | 3 | PLACEHOLDER | none |
| M3-08 | ledger-service | JournalRepository.java | 3 | PLACEHOLDER | none |
| M3-09 | ledger-service | JournalEntryRepository.java | 3 | PLACEHOLDER | none |
| M3-10 | ledger-service | JournalCancellationRepository.java | 3 | PLACEHOLDER | none |
| M3-11 | ledger-service | SecurityConfig.java | 3 | PLACEHOLDER | none |
| M3-12 | ledger-service | AccountRef.java | 3 | PLACEHOLDER | none |
| M3-13 | ledger-service | JournalEntryRequest.java | 3 | PLACEHOLDER | none |
| M3-14 | ledger-service | PostJournalRequest.java | 3 | PLACEHOLDER | none |
| M3-15 | ledger-service | JournalResponse.java | 3 | PLACEHOLDER | none |
| M3-16 | ledger-service | CancelResponse.java | 3 | PLACEHOLDER | none |
| M3-17 | ledger-service | NetBalancePageResponse.java | 3 | PLACEHOLDER | none |
| M3-18 | ledger-service | TrialBalanceResponse.java | 3 | PLACEHOLDER | none |
| M3-19 | ledger-service | JournalService.java | 3 | PLACEHOLDER | none |
| M3-20 | ledger-service | LedgerReadService.java | 3 | PLACEHOLDER | none |
| M3-21 | ledger-service | InternalJournalController.java | 3 | PLACEHOLDER | none |
| M3-22 | ledger-service | InternalLedgerReadController.java | 3 | PLACEHOLDER | none |
| M4-01 | transaction-service | TransferState.java | 4 | PLACEHOLDER | none |
| M4-02 | transaction-service | TransferType.java | 4 | PLACEHOLDER | none |
| M4-03 | transaction-service | Transfer.java | 4 | PLACEHOLDER | none |
| M4-04 | transaction-service | TransferStateHistory.java | 4 | PLACEHOLDER | none |
| M4-05 | transaction-service | OutboxEvent.java | 4 | PLACEHOLDER | none |
| M4-06 | transaction-service | TransferRepository.java | 4 | PLACEHOLDER | none |
| M4-07 | transaction-service | TransferStateHistoryRepository.java | 4 | PLACEHOLDER | none |
| M4-08 | transaction-service | OutboxEventRepository.java | 4 | PLACEHOLDER | none |
| M4-09 | transaction-service | TransactionProperties.java | 4 | PLACEHOLDER | none |
| M4-10 | payflow-common | ServiceTokenProvider.java | 4 | PLACEHOLDER | none |
| M4-11 | transaction-service | SecurityConfig.java | 4 | PLACEHOLDER | none |
| M4-12 | transaction-service | CreateTransferRequest.java | 4 | PLACEHOLDER | none |
| M4-13 | transaction-service | CreateTopUpRequest.java | 4 | PLACEHOLDER | none |
| M4-14 | transaction-service | TransferResponse.java | 4 | PLACEHOLDER | none |
| M4-15 | transaction-service | TransferPageResponse.java | 4 | PLACEHOLDER | none |
| M4-16 | transaction-service | ClientCallResult.java | 4 | PLACEHOLDER | none |
| M4-17 | transaction-service | WalletClient.java | 4 | PLACEHOLDER | none |
| M4-18 | transaction-service | LedgerClient.java | 4 | PLACEHOLDER | none |
| M4-19 | transaction-service | TransferStateService.java | 4 | PLACEHOLDER | none |
| M4-20 | transaction-service | TransferOrchestrator.java | 4 | PLACEHOLDER | none |
| M4-21 | transaction-service | TransferService.java | 4 | PLACEHOLDER | none |
| M4-22 | transaction-service | TransferController.java | 4 | PLACEHOLDER | none |
| M4-23 | transaction-service | TopUpController.java | 4 | PLACEHOLDER | none |
| M5-01 | transaction-service | ProcessedEvent.java | 5 | PLACEHOLDER | none |
| M5-02 | transaction-service | NotificationLog.java | 5 | PLACEHOLDER | none |
| M5-03 | transaction-service | ProcessedEventRepository.java | 5 | PLACEHOLDER | none |
| M5-04 | transaction-service | NotificationLogRepository.java | 5 | PLACEHOLDER | none |
| M5-05 | transaction-service | KafkaConfig.java | 5 | PLACEHOLDER | none |
| M5-06 | transaction-service | NotificationService.java | 5 | PLACEHOLDER | none |
| M5-07 | transaction-service | NotificationConsumer.java | 5 | PLACEHOLDER | none |
| M5-08 | transaction-service | OutboxRelayJob.java | 5 | PLACEHOLDER | none |
| M5-09 | transaction-service | OutboxCleanupJob.java | 5 | PLACEHOLDER | none |
| M6-01 | gateway | RateLimitConfig.java | 6 | PLACEHOLDER | none |
| M6-02 | gateway | CorrelationIdGatewayFilter.java | 6 | PLACEHOLDER | none |
| M6-03 | gateway | JwtAuthenticationFilter.java | 6 | PLACEHOLDER | none |
| M7-01 | transaction-service | ReconciliationRun.java | 7 | PLACEHOLDER | none |
| M7-02 | transaction-service | ReconciliationFinding.java | 7 | PLACEHOLDER | none |
| M7-03 | transaction-service | ReconciliationRunRepository.java | 7 | PLACEHOLDER | none |
| M7-04 | transaction-service | ReconciliationFindingRepository.java | 7 | PLACEHOLDER | none |
| M7-05 | transaction-service | RedriveRequest.java | 7 | PLACEHOLDER | none |
| M7-06 | transaction-service | RedriveResponse.java | 7 | PLACEHOLDER | none |
| M7-07 | transaction-service | ReconciliationFindingResponse.java | 7 | PLACEHOLDER | none |
| M7-08 | transaction-service | RedriveService.java | 7 | PLACEHOLDER | none |
| M7-09 | transaction-service | ReconciliationService.java | 7 | PLACEHOLDER | none |
| M7-10 | transaction-service | InternalRedriveController.java | 7 | PLACEHOLDER | none |
| M7-11 | transaction-service | InternalReconciliationController.java | 7 | PLACEHOLDER | none |
| M7-12 | auth-service | RegistrationReconciliationJob.java | 7 | PLACEHOLDER | none |
| M7-13 | transaction-service | RecoveryJob.java | 7 | PLACEHOLDER | none |
| M7-14 | transaction-service | ReconciliationJob.java | 7 | PLACEHOLDER | none |

## Blockers

| # | Blocker | Since | Needed from |
|---|---|---|---|
| B-1 | Maven wrapper not generated | Module 0 | Machine with network |
| B-2 | `mvn verify` never run (Maven Central unreachable here) | Module 0 | Machine with network |
| B-3 | Docker stack never started; Kafka unverified | Module 0 | Machine with Docker |
| B-4 | Boot parent set to 3.5.7 (a version known to exist); springdoc not added yet. Bump to latest 3.5.x on first real build | Module 0 | First real build |
| B-5 | Provisioning script verified on a local PostgreSQL 16 server, not on the Docker image | Module 0 | Machine with Docker |

## Open decisions (not resolved)

Milestone 1 values (A1/A2/A3/A5), Q2, Q4, N1, N6, N7, LLD corrections CR-1..CR-17 and F-14 not yet applied to the LLD file, and placement items P-1..P-7 in FILE-IMPLEMENTATION-MAP.md.

## Change log

| Date | Change |
|---|---|
| 2026-12-03 | 129 Java placeholders created in six modules; removed unused `exception` packages (four services), wallet/ledger `config` and `transaction.event` package; added integration-test, test-resource and tests/{e2e,api,testdata} directories; added map, roadmap and this tracker. |
| 2026-12-09 | Foundation implemented: root/services/module POMs, application.yml per module, shared payflow-common.yml, health API, ErrorCode/ErrorResponse/ApiException/GlobalExceptionHandler, CorrelationIdFilter, RequestLoggingFilter, compose (PostgreSQL only), DB provisioning script, env template/generator, unit and integration tests. Maven could not run (Central unreachable). |
