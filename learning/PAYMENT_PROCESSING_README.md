# Payment Processing System (Hands-On Enterprise Simulation)

This module adds a production-style payment workflow under the `payment` package.

## Features

- User initiates payment (`PaymentService`)
- Request validation (`PaymentValidationService`)
- Asynchronous payment processing (`PaymentProcessorEngine` worker pool)
- Transaction and status persistence (PostgreSQL repositories)
- Notification consumer thread (`NotificationService`)
- Scheduled report generation thread (`ReportService`)
- Atomic transaction + status-history writes via `PaymentStateStore`
- Deadlock/serialization retry policy for PostgreSQL state transitions

## Collections and Concurrency Used

- `HashMap` in `PaymentValidationService` for currency limits
- `ConcurrentHashMap` in processor/repositories for idempotency and state storage
- `Queue` / `BlockingQueue` for payment and notification pipelines
- `ArrayList` for report data aggregation

## Design Patterns Used

- Strategy pattern: `PaymentGateway` + method-specific gateway implementations
- Factory pattern: `PaymentGatewayFactory`

## Logger Services

- `payment.logging.AppLogger` (service interface)
- `payment.logging.AppLoggerFactory` (logger creation)
- `payment.logging.JulAppLogger` (JUL-backed implementation)
- `payment.logging.LogMessageFormatter` (structured `key=value` context)

Core modules now use logger services for consistent logs with component source names and context fields.

## Package Layout

- `payment.model`
- `payment.dto`
- `payment.service`
- `payment.repository` (`postgres`, `memory`)
- `payment.processor`
- `payment.notification`
- `payment.reporting`
- `payment.exception`
- `payment.config`

## Run Modes

`PaymentApplication` supports two modes:

1. `memory` (default): no database required
2. `postgres`: persists to PostgreSQL tables (`users`, `transactions`, `payment_status_history`)

## PostgreSQL Setup

```sql
CREATE DATABASE payment_db;
```

Environment variables for PostgreSQL mode:

- `PAYMENT_DB_URL` (default: `jdbc:postgresql://localhost:5432/payment_db`)
- `PAYMENT_DB_USER` (default: `postgres`)
- `PAYMENT_DB_PASSWORD` (default: `postgres`)
- `PAYMENT_DB_SQL_RETRY_MAX_ATTEMPTS` (default: `4`)
- `PAYMENT_DB_SQL_RETRY_BASE_DELAY_MS` (default: `75`)

`SchemaInitializer` creates tables and indexes on startup.

## Transaction Boundaries and Safety

- `createPendingTransaction` writes `transactions` + `payment_status_history` in one DB transaction
- `transitionStatus` updates status with guard `WHERE transaction_id = ? AND status = ?`
- History insert and status update are committed atomically
- PostgreSQL retries automatically for SQL states `40001`, `40P01`, `55P03`

## Entry Point

- Main class: `payment.PaymentApplication`
- Start with `--mode=memory` or `--mode=postgres`

## Quick Try (Memory Mode, JDK Only)

```powershell
Set-Location "C:\Users\CPZ4KXL\Documents\Learning\learning"
New-Item -ItemType Directory -Force -Path ".tmp\classes" | Out-Null
$files = Get-ChildItem -Path "src\main\java\payment" -Recurse -Filter "*.java" | Where-Object { $_.FullName -notmatch "\\controller\\" } | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d ".tmp\classes" $files
java -cp ".tmp\classes" payment.PaymentApplication --mode=memory
```

## Optional Maven Run (if Maven is available)

```powershell
Set-Location "C:\Users\CPZ4KXL\Documents\Learning\learning"
mvn -DskipTests compile
mvn -DskipTests exec:java -Dexec.mainClass=payment.PaymentApplication -Dexec.args="--mode=postgres"
```

## Test Harness

- `src/test/java/payment/PaymentWorkflowTest.java`
- Validates async payment moves from `PENDING` to terminal state (`SUCCESS` or `FAILED`)

## Deadlock Retry Harness

- `src/main/java/payment/testing/DeadlockRetryHarness.java`
- Spins two competing workers that lock rows in opposite order to force lock contention.
- Demonstrates retry handling for SQL states `40001`, `40P01`, `55P03`.

Run (requires PostgreSQL and `PAYMENT_DB_*` variables):

```powershell
Set-Location "C:\Users\CPZ4KXL\Documents\Learning\learning"
New-Item -ItemType Directory -Force -Path ".tmp\classes" | Out-Null
$files = Get-ChildItem -Path "src\main\java\payment" -Recurse -Filter "*.java" | Where-Object { $_.FullName -notmatch "\\controller\\" } | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d ".tmp\classes" $files
java -cp ".tmp\classes" payment.testing.DeadlockRetryHarness --attempts=5 --base-delay-ms=100 --lock-hold-ms=300
```

