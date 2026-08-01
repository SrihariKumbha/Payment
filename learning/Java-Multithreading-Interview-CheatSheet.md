# Java Multithreading Interview Cheat Sheet
> Last-minute revision. Enterprise Java / Spring Boot focus.

---

# Thread Lifecycle

```mermaid
stateDiagram-v2
    [*] --> NEW: new Thread()
    NEW --> RUNNABLE: start()
    RUNNABLE --> RUNNING: scheduler picks
    RUNNING --> RUNNABLE: yield() / quantum end
    RUNNING --> BLOCKED: wait for monitor lock
    RUNNING --> WAITING: wait() / join() / park()
    RUNNING --> TIMED_WAITING: sleep(t) / wait(t)
    BLOCKED --> RUNNABLE: lock acquired
    WAITING --> RUNNABLE: notify() / notifyAll()
    TIMED_WAITING --> RUNNABLE: timeout / notify
    RUNNING --> TERMINATED: run() ends
    TERMINATED --> [*]
```

- `NEW → RUNNABLE` only via `start()`; calling `run()` runs on the current thread.
- `BLOCKED` = waiting for monitor lock; `WAITING`/`TIMED_WAITING` = waiting for a condition/signal.

---

# Synchronization

| Aspect | synchronized method | synchronized block | intrinsic lock |
|--------|--------------------|--------------------|----------------|
| Lock object | `this` (instance) / `Class` (static) | any chosen object | monitor inside every Object |
| Granularity | whole method | critical section only | JVM-managed |
| Performance | coarse, more contention | finer, less contention | no explicit API |
| Best for | simple guards | narrow hot paths | backs `synchronized` |

```mermaid
flowchart LR
    T1[Thread 1] -->|acquire| M{{Intrinsic Lock / Monitor}}
    T2[Thread 2] -.->|blocked| M
    M -->|release| T2
```

- Every object has one intrinsic lock (monitor); `synchronized` acquires/releases it automatically.
- Prefer a **synchronized block on a private final lock object** over `synchronized(this)` to avoid external interference.

---

# Race Condition

```mermaid
flowchart TB
    subgraph BEFORE[Before - Race Condition]
        A1[read count=5] --> A2[read count=5]
        A2 --> A3[write 6] --> A4[write 6]
        A4 --> A5[Lost Update]
    end
    subgraph AFTER[After - Synchronized]
        B1[T1 lock -> read 5 -> write 6 -> unlock] --> B2[T2 lock -> read 6 -> write 7 -> unlock]
        B2 --> B3[Correct: 7]
    end
```

- Race = result depends on thread interleaving on shared mutable state (`count++` is read-modify-write, not atomic).
- Fix: `synchronized`, `Atomic*`, locks, or immutability.

---

# volatile

```mermaid
flowchart LR
    subgraph WITHOUT[Without volatile]
        C1[Thread A CPU Cache: flag=false] 
        C2[Thread B writes flag=true to Main Memory]
        C1 -.stale read.-> C3[A never sees true - infinite loop]
    end
    subgraph WITH[With volatile]
        V1[Thread B writes flag=true] --> MM[(Main Memory)]
        MM --> V2[Thread A reads fresh flag=true]
    end
```

- `volatile` guarantees **visibility** + prevents reordering (happens-before); does NOT guarantee **atomicity**.
- Use for flags/state signals (`volatile boolean running`), NOT for `count++`.

---

# Atomic Classes

| Feature | AtomicInteger | synchronized |
|---------|---------------|--------------|
| Mechanism | CAS (lock-free) | monitor lock |
| Blocking | non-blocking | blocking |
| Throughput (high contention) | higher | lower |
| Scope | single variable | any critical section |
| Deadlock risk | none | possible |

```mermaid
flowchart LR
    R[read current value] --> CAS{CAS: expected == memory?}
    CAS -->|yes| W[write new value] --> D[Done]
    CAS -->|no| R
```

- `AtomicInteger.incrementAndGet()` = lock-free CAS retry loop; ideal for single counters.
- For multiple invariants across fields, use a lock; atomics only cover one variable.

---

# Executor Framework

```mermaid
flowchart TB
    Client[Submit Task] --> ES[ExecutorService]
    ES --> Q[(Task Queue / BlockingQueue)]
    Q --> P1[Worker Thread 1]
    Q --> P2[Worker Thread 2]
    Q --> P3[Worker Thread N]
    P1 --> F[Future / CompletableFuture]
    P2 --> F
    P3 --> F
    ES -.factory.-> EX[Executors / ThreadPoolExecutor]
```

- Decouples task **submission** from **execution**; returns `Future` for result/exception.
- Always `shutdown()` (graceful) then `awaitTermination()`; `shutdownNow()` interrupts running tasks.

---

# Thread Pools Cheat Sheet

| Pool Type | Use | Avoid |
|-----------|-----|-------|
| `FixedThreadPool(n)` | steady, bounded load; CPU-bound work | unbounded queue → OOM under burst |
| `CachedThreadPool` | many short-lived async tasks | long/blocking tasks → thread explosion |
| `SingleThreadExecutor` | sequential ordered tasks | throughput/parallelism needs |
| `ScheduledThreadPool` | delayed/periodic jobs, cron-like | high-volume immediate tasks |
| `WorkStealingPool` / ForkJoin | parallel divide-and-conquer | ordered or blocking IO tasks |
| Custom `ThreadPoolExecutor` | production tuning (bounded queue + reject policy) | — (recommended default) |

- In enterprise apps prefer **custom `ThreadPoolExecutor`** with bounded queue + `CallerRunsPolicy` over `Executors.*` factories (which use unbounded queues).

---

# CompletableFuture

```mermaid
flowchart LR
    S[supplyAsync] --> A[thenApply - transform]
    A --> C[thenCompose - chain async]
    C --> B[thenCombine - join two]
    B --> AC[thenAccept - consume]
    AC --> EX[exceptionally / handle]
    EX --> R[Result]
```

- Non-blocking async composition: `thenApply` (sync transform), `thenCompose` (flatten future), `thenCombine` (merge two), `allOf`/`anyOf` (fan-out).
- Use `*Async` + custom executor for IO; handle errors with `exceptionally`/`handle`, avoid `.get()` on request threads.

---

# Concurrent Collections

| Collection | Mechanism | Best For | Avoid When |
|-----------|-----------|----------|-----------|
| `ConcurrentHashMap` | lock striping / CAS bins | high concurrent read+write map | need full-map atomic snapshot |
| `CopyOnWriteArrayList` | copy array on each write | read-heavy, rare writes (listeners) | frequent writes (costly copies) |
| `BlockingQueue` | lock + conditions | producer-consumer handoff | non-blocking access needed |

```mermaid
flowchart LR
    subgraph R[Read-Heavy]
        COW[CopyOnWriteArrayList]
    end
    subgraph RW[Read+Write Map]
        CHM[ConcurrentHashMap]
    end
    subgraph PC[Handoff]
        BQ[BlockingQueue - Linked/Array]
    end
```

- `ConcurrentHashMap`: no locking on reads, atomic `compute`/`merge`/`putIfAbsent`; null keys/values not allowed.
- `BlockingQueue` (`LinkedBlockingQueue`, `ArrayBlockingQueue`) backs thread pools and producer-consumer.

---

# Locks

| Feature | ReentrantLock | ReadWriteLock |
|---------|---------------|---------------|
| Reentrancy | yes | yes |
| Fairness option | yes (`new ReentrantLock(true)`) | yes |
| tryLock / timeout / interruptible | yes | yes |
| Concurrency model | one thread at a time | many readers OR one writer |
| Best for | general explicit locking | read-heavy shared state |

```mermaid
flowchart TB
    subgraph RL[ReentrantLock]
        X[Only 1 thread holds lock]
    end
    subgraph RWL[ReadWriteLock]
        Rd[Multiple Readers concurrently]
        Wr[Single Writer - blocks readers]
    end
```

- `ReentrantLock` = flexible `synchronized` (tryLock, timeout, fairness, `Condition`); **always unlock in `finally`**.
- `ReadWriteLock` boosts read-heavy workloads; consider `StampedLock` for optimistic reads.

---

# Producer-Consumer

```mermaid
flowchart LR
    P1[Producer 1] --> Q[(BlockingQueue<br/>bounded)]
    P2[Producer 2] --> Q
    Q --> C1[Consumer 1]
    Q --> C2[Consumer 2]
    Q -.full.-> P1
    Q -.empty.-> C1
```

- `BlockingQueue.put()` blocks when full, `take()` blocks when empty — no manual `wait/notify`.
- Bounded queue provides back-pressure; decouples producer/consumer rates.

---

# Enterprise Use Cases

```mermaid
flowchart LR
    subgraph Concurrency Tools
        CF[CompletableFuture]
        EX[ExecutorService]
        BQ[BlockingQueue]
        CHM[ConcurrentHashMap]
    end
    CF --> AA[Async REST APIs / @Async]
    EX --> BJ[Spring Batch Jobs]
    BQ --> KC[Kafka Consumer buffering]
    EX --> NP[Notification Processing]
    CF --> PA[Parallel Downstream API Calls]
```

- **Async APIs**: `@Async` / `CompletableFuture` + dedicated executor for non-blocking endpoints.
- **Batch Jobs**: partitioned/chunked steps on a thread pool. **Kafka**: concurrency = partitions; offset commit after processing.
- **Notifications**: queue + worker pool. **Parallel calls**: `allOf` fan-out then join.

---

# Top 30 Interview Questions

**Q1: Difference between `start()` and `run()`?**
Expected Answer: `start()` creates a new thread and calls `run()` on it; calling `run()` directly executes on the current thread.
Interviewer Looking For: Understanding that threading requires `start()`.

**Q2: What is a race condition?**
Expected Answer: Incorrect result caused by unsynchronized concurrent access to shared mutable state.
Interviewer Looking For: Recognizes non-atomic read-modify-write.

**Q3: `volatile` vs `synchronized`?**
Expected Answer: `volatile` gives visibility only; `synchronized` gives visibility + atomicity + mutual exclusion.
Interviewer Looking For: Knows volatile isn't atomic for `count++`.

**Q4: When is `volatile` sufficient?**
Expected Answer: For simple state flags where only visibility is needed, not compound actions.
Interviewer Looking For: Correct use of a `volatile boolean` flag.

**Q5: What does `synchronized` lock on?**
Expected Answer: The intrinsic monitor of the instance (non-static) or the Class object (static).
Interviewer Looking For: Static vs instance lock distinction.

**Q6: `AtomicInteger` vs `synchronized` counter?**
Expected Answer: Atomic uses lock-free CAS, non-blocking, higher throughput; synchronized blocks threads.
Interviewer Looking For: Knows CAS mechanism.

**Q7: What is CAS?**
Expected Answer: Compare-And-Swap — atomically update only if current value matches expected, else retry.
Interviewer Looking For: Lock-free concurrency understanding.

**Q8: What is a deadlock and how to prevent it?**
Expected Answer: Two threads waiting on each other's locks; prevent via lock ordering, `tryLock` with timeout, fewer locks.
Interviewer Looking For: Prevention strategies, not just definition.

**Q9: `ReentrantLock` vs `synchronized`?**
Expected Answer: ReentrantLock adds tryLock, timeout, interruptibility, fairness, and multiple `Condition`s.
Interviewer Looking For: Knows to unlock in `finally`.

**Q10: What is `ReadWriteLock` for?**
Expected Answer: Allows concurrent readers but exclusive writer — boosts read-heavy workloads.
Interviewer Looking For: Read/write separation benefit.

**Q11: How does `ConcurrentHashMap` achieve thread safety?**
Expected Answer: Lock striping / CAS on bins; lock-free reads, fine-grained locking on writes.
Interviewer Looking For: Not one global lock like `Hashtable`.

**Q12: `ConcurrentHashMap` vs `synchronizedMap`?**
Expected Answer: CHM uses fine-grained locking/CAS; synchronizedMap locks the whole map per operation.
Interviewer Looking For: Scalability difference.

**Q13: When use `CopyOnWriteArrayList`?**
Expected Answer: Read-heavy, write-rare scenarios like listener lists; each write copies the array.
Interviewer Looking For: Cost of writes.

**Q14: Why use the Executor framework over raw threads?**
Expected Answer: Reuses threads, manages lifecycle/queueing, returns `Future`, avoids thread-per-task overhead.
Interviewer Looking For: Resource management awareness.

**Q15: Difference between `submit()` and `execute()`?**
Expected Answer: `execute()` takes `Runnable`, no result; `submit()` returns a `Future` and captures exceptions.
Interviewer Looking For: Exception handling difference.

**Q16: Why avoid `Executors.newFixedThreadPool` in production?**
Expected Answer: Uses an unbounded queue → memory growth/OOM under load; prefer custom bounded `ThreadPoolExecutor`.
Interviewer Looking For: Knows about bounded queues + reject policy.

**Q17: Explain `ThreadPoolExecutor` core parameters.**
Expected Answer: corePoolSize, maxPoolSize, keepAlive, workQueue, threadFactory, rejectedExecutionHandler.
Interviewer Looking For: How pool grows and rejects.

**Q18: What are rejection policies?**
Expected Answer: AbortPolicy (default, throws), CallerRunsPolicy, DiscardPolicy, DiscardOldestPolicy.
Interviewer Looking For: Back-pressure via CallerRunsPolicy.

**Q19: `Callable` vs `Runnable`?**
Expected Answer: `Callable` returns a value and can throw checked exceptions; `Runnable` returns nothing.
Interviewer Looking For: Result/exception handling.

**Q20: What does `Future.get()` do?**
Expected Answer: Blocks until the task completes and returns the result or throws `ExecutionException`.
Interviewer Looking For: Awareness that `.get()` blocks.

**Q21: `CompletableFuture` `thenApply` vs `thenCompose`?**
Expected Answer: `thenApply` maps a value; `thenCompose` chains another future (flatMap) to avoid nesting.
Interviewer Looking For: Flattening nested futures.

**Q22: How to run parallel API calls and combine?**
Expected Answer: Start multiple `supplyAsync`, join with `allOf` / `thenCombine`, use a custom executor.
Interviewer Looking For: Non-blocking fan-out pattern.

**Q23: How to handle exceptions in `CompletableFuture`?**
Expected Answer: `exceptionally`, `handle`, or `whenComplete` to recover or log.
Interviewer Looking For: Doesn't swallow errors.

**Q24: What is thread starvation?**
Expected Answer: A thread can't get CPU/lock access because others monopolize resources; fairness helps.
Interviewer Looking For: Cause + fairness fix.

**Q25: `wait()`/`notify()` rules?**
Expected Answer: Must be called inside `synchronized` on the same monitor; use `while` loop to recheck condition.
Interviewer Looking For: Guards against spurious wakeups.

**Q26: What is the happens-before relationship?**
Expected Answer: JMM guarantee that one action's effects are visible to another (via volatile, locks, thread start/join).
Interviewer Looking For: Memory visibility model.

**Q27: How does `@Async` work in Spring Boot?**
Expected Answer: Proxies the method to run on a `TaskExecutor` thread pool; returns void/`Future`/`CompletableFuture`.
Interviewer Looking For: Needs `@EnableAsync` + proxy limitations (self-invocation fails).

**Q28: Kafka consumer concurrency model?**
Expected Answer: Parallelism bounded by partition count; one thread per partition; commit offsets after processing.
Interviewer Looking For: Partition-based scaling + at-least-once.

**Q29: What is `ThreadLocal` and a pitfall?**
Expected Answer: Per-thread variable copy; pitfall is memory leaks in thread pools — must `remove()`.
Interviewer Looking For: Cleanup in pooled threads.

**Q30: Implement producer-consumer — approach?**
Expected Answer: Use a bounded `BlockingQueue` with `put()`/`take()`; avoids manual `wait/notify`.
Interviewer Looking For: Back-pressure and simplicity.

---

# One-Page Final Revision

### Keywords
`synchronized` · `volatile` · `intrinsic lock/monitor` · `happens-before` · `CAS` · `reentrancy` · `fairness` · `back-pressure` · `deadlock/livelock/starvation`

### APIs
- `ExecutorService`, `ThreadPoolExecutor`, `ScheduledExecutorService`
- `Future`, `Callable`, `CompletableFuture` (`supplyAsync`/`thenCompose`/`allOf`/`exceptionally`)
- `AtomicInteger/AtomicLong/AtomicReference`
- `ReentrantLock`, `ReadWriteLock`, `StampedLock`, `Condition`, `CountDownLatch`, `Semaphore`
- `ConcurrentHashMap`, `CopyOnWriteArrayList`, `BlockingQueue`

### Common Pitfalls
- `count++` under `volatile` (not atomic) · unbounded `Executors.*` queues → OOM
- Forgetting `lock.unlock()` in `finally` · `ThreadLocal` leaks in pools (no `remove()`)
- `@Async`/`@Transactional` self-invocation (proxy bypass) · blocking `.get()` on request threads
- `synchronized(this)` exposed to callers · `if` instead of `while` around `wait()`

### Must-Remember Points
- `start()` ≠ `run()` · `volatile` = visibility only · `synchronized` = visibility + atomicity
- Prefer bounded custom `ThreadPoolExecutor` + `CallerRunsPolicy` in production
- Always `shutdown()` + `awaitTermination()` · atomics for single vars, locks for invariants
- Kafka parallelism = partitions · Spring `@Async` needs `@EnableAsync` + dedicated executor

### Frequently Confused Concepts
| A | B | Key Difference |
|---|---|----------------|
| `volatile` | `synchronized` | visibility vs visibility+atomicity+mutex |
| `AtomicInteger` | `synchronized` | lock-free CAS vs blocking lock |
| `submit()` | `execute()` | returns Future vs fire-and-forget |
| `thenApply` | `thenCompose` | map vs flatMap (nested future) |
| `ConcurrentHashMap` | `Hashtable` | striped/CAS vs single global lock |
| `BLOCKED` | `WAITING` | waiting for lock vs waiting for signal |
| `ReentrantLock` | `synchronized` | explicit + tryLock/timeout vs implicit |
```
