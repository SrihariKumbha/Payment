# Payment Processing - Entire User Flow (Visual)

> Open this file in a Markdown viewer with Mermaid support.

## 1) End-to-End User Flow

```mermaid
flowchart TD
    A[User/App] --> B[PaymentController]
    B --> C[PaymentService.initiatePayment]
    C --> D{Request Valid?}
    D -- No --> E[ValidationException]
    D -- Yes --> F{Idempotency Key Exists?}
    F -- Yes --> G[Return Existing Transaction]
    F -- No --> H{User Active?}
    H -- No --> I[Reject Request]
    H -- Yes --> J[Atomic Create PENDING Transaction]
    J --> K[(transactions)]
    J --> L[(payment_status_history)]
    J --> M[Submit to Processing Queue]
    M --> N{Queue Full?}
    N -- Yes --> O[Mark FAILED + Throw ProcessingException]
    N -- No --> P[Return PENDING Response]

    P --> Q[Payment Worker Pool]
    Q --> R[Transition: PENDING -> PROCESSING]
    R --> S[Gateway Processing]
    S --> T{Gateway Result}
    T -- Success --> U[Transition: PROCESSING -> SUCCESS]
    T -- Failure --> V[Transition: PROCESSING -> FAILED]

    U --> W[Queue Notification]
    V --> W
    W --> X[Notification Worker]
    X --> Y[Send/Log Notification]

    Z[Scheduled Report Worker] --> AA[Read Day Transactions]
    AA --> AB[Aggregate Metrics]
    AB --> AC[Daily Report Output]
```

## 2) Request/Response Sequence

```mermaid
sequenceDiagram
    actor User
    participant API as PaymentController
    participant Service as PaymentService
    participant Repo as TransactionRepository
    participant State as PaymentStateStore
    participant Queue as PaymentProcessorEngine

    User->>API: POST /payments
    API->>Service: initiatePayment(request)
    Service->>Service: validatePayment(request)
    Service->>Repo: findByIdempotencyKey(key)

    alt Duplicate key
        Repo-->>Service: existing transaction
        Service-->>API: PaymentResponse(existing)
        API-->>User: 200 existing transaction
    else New key
        Service->>State: createPendingTransaction()
        State->>State: INSERT transactions + status_history (single tx)
        State-->>Service: created
        Service->>Queue: submitTransaction(transaction)
        Queue-->>Service: queued=true
        Service-->>API: PaymentResponse(PENDING)
        API-->>User: 202 accepted
    end
```

## 3) Async Processing (Worker + Notification)

```mermaid
flowchart LR
    subgraph P1[Payment Processor Engine]
        Q1[(BlockingQueue<UUID>)] --> W1[payment-worker-1]
        Q1 --> W2[payment-worker-2]
        Q1 --> W3[payment-worker-3]
        M1[(ConcurrentHashMap<br/>idempotencyKey->txnId)]
        W1 --> G1[GatewayFactory]
        W2 --> G1
        W3 --> G1
        G1 --> CARD[CardGateway]
        G1 --> UPI[UpiGateway]
        G1 --> BANK[BankTransferGateway]
    end

    subgraph N1[Notification Service]
        NQ[(BlockingQueue<NotificationMessage>)] --> NW[notification-worker]
        NW --> SEND[send/log notification]
    end

    W1 --> NQ
    W2 --> NQ
    W3 --> NQ
```

## 4) Status Lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> PROCESSING: worker picks txn
    PROCESSING --> SUCCESS: gateway approved
    PROCESSING --> FAILED: gateway rejected/error
    PENDING --> FAILED: queue full/system busy
    SUCCESS --> [*]
    FAILED --> [*]
```

## 5) DB Transaction Boundary (Atomic Writes)

```mermaid
flowchart TD
    A1[Begin DB Transaction] --> B1[Insert into transactions status=PENDING]
    B1 --> C1[Insert into payment_status_history note='Payment accepted']
    C1 --> D1{Both successful?}
    D1 -- Yes --> E1[COMMIT]
    D1 -- No --> F1[ROLLBACK]
```

## 6) Deadlock/Serialization Retry Flow

```mermaid
flowchart TD
    A2[Execute SQL state transition] --> B2{SQL Exception?}
    B2 -- No --> C2[Success]
    B2 -- Yes --> D2{Retryable SQLState?<br/>40001 / 40P01 / 55P03}
    D2 -- No --> E2[Throw DatabaseException]
    D2 -- Yes --> F2{attempt < maxAttempts?}
    F2 -- No --> G2[Fail Operation]
    F2 -- Yes --> H2[Sleep backoff delay]
    H2 --> A2
```

## 7) Reporting Flow

```mermaid
flowchart TD
    R1[report-worker scheduleAtFixedRate] --> R2[findByDate(today)]
    R2 --> R3[ArrayList aggregation]
    R3 --> R4[total/success/failed/amount]
    R4 --> R5[Daily Report Log/Output]
```

## 8) Data Model View

```mermaid
erDiagram
    USERS ||--o{ TRANSACTIONS : "initiates"
    TRANSACTIONS ||--o{ PAYMENT_STATUS_HISTORY : "has"

    USERS {
        UUID user_id PK
        STRING name
        STRING email
        BOOLEAN is_active
        TIMESTAMP created_at
    }

    TRANSACTIONS {
        UUID transaction_id PK
        UUID user_id FK
        DECIMAL amount
        STRING currency
        STRING payment_method
        STRING idempotency_key UK
        STRING status
        STRING failure_reason
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    PAYMENT_STATUS_HISTORY {
        UUID history_id PK
        UUID transaction_id FK
        STRING status
        STRING note
        TIMESTAMP changed_at
    }
```

