# DSA + Scenario Playbook for Enterprise Java Payment Systems

This guide focuses on the most useful Data Structures and Algorithms (DSA) for a real payment processing backend.
It is intentionally scenario-driven (what you will build and defend in interviews), not theory-heavy.

## How to use this

- Pick one scenario and implement it in your project.
- Measure behavior under load (multiple threads, duplicate requests, DB contention).
- Explain trade-offs during code review/interview using the sections below.

---

## 1) HashMap for Validation Rules (Currency Limits, Method Limits)

**Why this data type is used in this scenario**
- Validation rules are key-based lookups (`currency -> maxAmount`, `method -> feePercent`).
- `HashMap` gives average `O(1)` read, ideal for per-request validation.

**Issues if we do not use this data type**
- Using `ArrayList` would require linear scan (`O(n)`) for each rule lookup.
- Using repeated `if-else` blocks becomes hard to maintain and error-prone.

**How it works in real time**
- Service startup loads rules into `HashMap`.
- Every payment request reads limits directly by key.
- Rule changes are applied by config refresh (or restart for basic systems).

---

## 2) ConcurrentHashMap for In-Flight Idempotency Cache

**Why this data type is used in this scenario**
- Multiple threads process payment requests concurrently.
- `ConcurrentHashMap` provides thread-safe updates without locking the whole map.

**Issues if we do not use this data type**
- `HashMap` with concurrent writes can cause race conditions and data corruption.
- A global synchronized block becomes a throughput bottleneck.

**How it works in real time**
- API receives `idempotencyKey`.
- `putIfAbsent(key, transactionId)` ensures duplicate request maps to existing transaction.
- Workers can safely read/update shared state under high concurrency.

---

## 3) Queue / BlockingQueue for Async Payment Jobs

**Why this data type is used in this scenario**
- Payment initiation should be fast; heavy processing should be async.
- `BlockingQueue` decouples producer (API thread) and consumer (processor thread).

**Issues if we do not use this data type**
- Doing processing inline increases API latency and timeout risk.
- Without queue/back-pressure, request bursts can overload CPU/DB.

**How it works in real time**
- Controller validates and enqueues job.
- Worker threads pull jobs and execute gateway + DB update.
- Queue size is monitored; if full, system can reject gracefully.

---

## 4) ArrayList for Report Aggregation

**Why this data type is used in this scenario**
- Reports usually append rows in sequence and iterate for output.
- `ArrayList` is memory-efficient for ordered, read-heavy result sets.

**Issues if we do not use this data type**
- `LinkedList` increases memory overhead and cache misses for iteration.
- Using maps for row storage can complicate ordered export.

**How it works in real time**
- Reporting query results are read and appended into `ArrayList<ReportRow>`.
- Finance export (CSV/API payload) iterates the list in insertion order.

---

## 5) HashSet for Duplicate Event Detection

**Why this data type is used in this scenario**
- Event deduplication needs fast existence checks.
- `HashSet` gives average `O(1)` contains/add.

**Issues if we do not use this data type**
- `List.contains()` is `O(n)` and slows dramatically with scale.
- Missed dedup can cause repeated notifications or status corruption.

**How it works in real time**
- Consumer receives event ID.
- If already in set (or persisted dedup table), event is ignored.
- Otherwise event is processed and marked seen.

---

## 6) PriorityQueue for Retry Scheduling

**Why this data type is used in this scenario**
- Retry jobs should run by next due time, not arrival time.
- `PriorityQueue` sorts by priority/deadline (`nextRetryAt`).

**Issues if we do not use this data type**
- FIFO queue retries can run too early/late and break backoff policy.
- Random retry order can starve urgent items.

**How it works in real time**
- Failed job gets `nextRetryAt = now + backoff`.
- Scheduler polls earliest due item from heap and re-submits.
- Supports exponential backoff and jitter.

---

## 7) Deque for Sliding Window Rate Limiting

**Why this data type is used in this scenario**
- Need to keep recent timestamps per user for N requests / window.
- `Deque` supports efficient add/remove from both ends.

**Issues if we do not use this data type**
- `ArrayList.remove(0)` is costly (`O(n)`) in high-traffic windows.
- Poor rate limiting allows abuse/fraud spikes.

**How it works in real time**
- For each request: remove old timestamps from front.
- If size >= limit, reject with rate-limit error.
- Else append current timestamp and continue.

---

## 8) TreeMap for Time-Ordered Operational Metrics

**Why this data type is used in this scenario**
- Need sorted keys for minute/hour buckets and range scans.
- `TreeMap` maintains natural key order (`O(log n)` updates/lookups).

**Issues if we do not use this data type**
- `HashMap` requires extra sort step for ordered dashboard output.
- Ordered time-range reporting becomes slower/messier.

**How it works in real time**
- Key: bucket timestamp, Value: counters.
- Dashboard query reads subMap(start, end) for quick interval stats.

---

## 9) B-Tree Index (PostgreSQL) for Transaction Search

**Why this data type is used in this scenario**
- DB indexes are DS too; B-Tree is default for equality/range queries.
- Queries like `WHERE user_id = ? AND created_at >= ?` need index support.

**Issues if we do not use this data type**
- Full table scans increase latency and IO costs.
- Report jobs can slow live payment writes.

**How it works in real time**
- PostgreSQL navigates B-Tree to locate relevant rows quickly.
- Composite indexes support common query patterns.

---

## 10) SQL Compare-And-Set Update (Algorithm Pattern)

**Why this algorithm is used in this scenario**
- Prevent invalid status transitions under concurrent workers.
- Use guarded update: update only if current status matches expected.

**Issues if we do not use this pattern**
- Lost updates and impossible transitions (e.g., `SUCCESS -> FAILED`).
- Two workers may both think they "won".

**How it works in real time**
- SQL: `UPDATE transactions SET status=? WHERE id=? AND status=?`.
- If affected rows = 1, transition succeeded.
- If 0, another thread changed state first; handle gracefully.

---

## 11) Retry with Exponential Backoff + Jitter

**Why this algorithm is used in this scenario**
- Deadlocks, lock timeouts, and temporary network issues are transient.
- Backoff avoids immediate retry storms.

**Issues if we do not use this pattern**
- Tight retry loops overload DB and worsen incidents.
- No retry causes unnecessary user-facing failures.

**How it works in real time**
- Retry on SQL states like `40001`, `40P01`, `55P03`.
- Delay grows each attempt: base * 2^n + jitter.
- Stop after max attempts and mark failed.

---

## 12) Producer-Consumer with ExecutorService

**Why this pattern is used in this scenario**
- Thread pools provide controlled parallelism.
- Better resource management than creating raw thread per request.

**Issues if we do not use this pattern**
- Unbounded threads lead to context switching and memory pressure.
- One slow subsystem can degrade full application.

**How it works in real time**
- Producer enqueues tasks.
- Fixed/bounded pool consumes tasks.
- Rejection policy handles overload explicitly.

---

## 13) Outbox-Style Notification Dispatch (Reliability Pattern)

**Why this pattern is used in this scenario**
- Payment commit and notification sending must not be in same remote transaction.
- Persist event first, send later asynchronously.

**Issues if we do not use this pattern**
- Notification failure can roll back payment incorrectly.
- Or payment succeeds but notification is silently lost.

**How it works in real time**
- Transaction commits payment + outbox row.
- Notification worker polls outbox and sends message.
- Success marks outbox row processed; retry on failure.

---

## Quick Scenario-Based Questions and Answers

### Q1: Why prefer `ConcurrentHashMap` over synchronized `HashMap` for idempotency cache?
**Answer:** `ConcurrentHashMap` allows finer-grained concurrency and higher throughput. A synchronized map serializes all operations and becomes a bottleneck under high request volume.

### Q2: What is the risk of using only in-memory dedup (`HashSet`) in a multi-instance deployment?
**Answer:** Each instance has its own memory, so duplicates can still pass across nodes. You need DB unique constraints or distributed cache/lock.

### Q3: Why use `BlockingQueue` for payment jobs?
**Answer:** It provides natural back-pressure and decouples request handling from processing workload, keeping API latency stable.

### Q4: How do you prevent `SUCCESS -> FAILED` due to racing workers?
**Answer:** Use guarded DB updates (`WHERE status = expectedStatus`) and check affected row count.

### Q5: Which PostgreSQL SQL states are typical retry candidates?
**Answer:** Serialization failure (`40001`), deadlock detected (`40P01`), lock not available (`55P03`).

### Q6: Why add jitter in retry delay?
**Answer:** Without jitter, many threads retry at same time (thundering herd). Jitter spreads retries and reduces contention.

### Q7: Why `ArrayList` for report rows instead of `LinkedList`?
**Answer:** Report workflows are append + iterate; `ArrayList` is cache-friendly and generally faster for sequential traversal.

### Q8: How do you choose thread pool size for payment processing?
**Answer:** Start with CPU cores and workload type (CPU vs IO bound), then tune using queue depth, latency, and DB saturation metrics.

### Q9: What is one DB schema guard for idempotency?
**Answer:** Unique constraint on `idempotency_key` (scoped by merchant/user as needed).

### Q10: If queue is always full, what does it indicate?
**Answer:** Consumer throughput is lower than producer rate; scale consumers, optimize processing, or apply rate limiting/rejection strategy.

### Q11: Why keep status history table instead of only current status column?
**Answer:** Auditability and debugging: you can trace the full lifecycle and timings of state transitions.

### Q12: How can report queries hurt payment throughput?
**Answer:** Heavy scans/locks can compete with OLTP writes. Mitigate with indexes, read replicas, and off-peak batching.

---

## Interview-Ready Checklist (Self-Assessment)

- I can justify each collection choice by complexity and concurrency behavior.
- I can explain idempotency across single-node and multi-node deployments.
- I can describe deadlock-safe DB updates and retry policies.
- I can discuss trade-offs between consistency, latency, and throughput.
- I can map business requirements to DSA and system design decisions.

---

## Suggested practice exercises

1. Replace `HashMap` rule store with dynamic DB-backed cache and benchmark.
2. Simulate 1000 duplicate requests and prove idempotency correctness.
3. Add retry metrics (`attempt_count`, `retry_delay_ms`) and analyze logs.
4. Force deadlock in local PostgreSQL and validate retry + eventual success.
5. Add an outbox table and at-least-once notification consumer.

