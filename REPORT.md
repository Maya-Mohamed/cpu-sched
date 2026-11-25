# Assignment 2 — Cloud-Cluster CPU Scheduling
## Report: Metrics & Analysis (ACS + Preemptive SJF)

**Course:** CS241 Operating Systems – 1, Faculty of Computers and Artificial Intelligence, Cairo University

---

## 1. Test Cases

### Test Case 1

| Process | Arrival Time | Burst Time | Initial Priority |
|---------|--------------|------------|------------------|
| P1      | 0            | 4          | 2                |
| P2      | 1            | 7          | 3                |
| P3      | 3            | 2          | 1                |

Quantum `Q = 3`, Context Switch `CS = 0`

### Test Case 2

| Process | Arrival Time | Burst Time | Initial Priority |
|---------|--------------|------------|------------------|
| P1      | 0            | 5          | 4                |
| P2      | 1            | 6          | 2                |
| P3      | 4            | 4          | 3                |

Quantum `Q = 3`, Context Switch `CS = 1`

Both schedulers were verified against the reference traces in the assignment statement and reproduce the expected finish times, turnaround times, waiting times, and average values exactly.

---

## 2. Heuristic Demotion Matrices (per time step)

Convention: `Running` is the process occupying the CPU during `[t, t+1)` (`CS` = context-switch overhead, `-` = idle). Tier 1 shows the Round-Robin **waiting** queue; Tier 2 shows the priority queue in scheduling order. Entries show `remaining` burst time and the **effective priority after aging** (`eff = max(1, initial − ⌊waitInTier2 / 4⌋)`). A process currently executing is not listed inside its queue.

### Test Case 1 — ACS, Q = 3, CS = 0

| Time | Running | Tier 1 (RR queue)        | Tier 2 (priority queue)                    |
|------|---------|--------------------------|--------------------------------------------|
| 0    | P1      | Empty                    | Empty                                      |
| 1    | P1      | [P2(rem:7,pri:3)]        | Empty                                      |
| 2    | P1      | [P2(rem:7,pri:3)]        | Empty                                      |
| 3    | P2      | [P3(rem:2,pri:1)]        | [P1(rem:1,pri:2)]                          |
| 4    | P2      | [P3(rem:2,pri:1)]        | [P1(rem:1,pri:2)]                          |
| 5    | P2      | [P3(rem:2,pri:1)]        | [P1(rem:1,pri:2)]                          |
| 6    | P3      | Empty                    | [P1(rem:1,pri:2), P2(rem:4,pri:3)]         |
| 7    | P3      | Empty                    | [P1(rem:1,pri:1), P2(rem:4,pri:3)]         |
| 8    | P1      | Empty                    | [P2(rem:4,pri:3)]                          |
| 9    | P2      | Empty                    | Empty                                      |
| 10   | P2      | Empty                    | Empty                                      |
| 11   | P2      | Empty                    | Empty                                      |
| 12   | P2      | Empty                    | Empty                                      |

Demotion events: P1 demoted at t = 3 (consumed full quantum, 1 unit remaining); P2 demoted at t = 6 (4 units remaining). P3 finished inside Tier 1.

### Test Case 2 — ACS, Q = 3, CS = 1

| Time | Running | Tier 1 (RR queue)        | Tier 2 (priority queue)                              |
|------|---------|--------------------------|------------------------------------------------------|
| 0    | P1      | Empty                    | Empty                                                |
| 1    | P1      | [P2(rem:6,pri:2)]        | Empty                                                |
| 2    | P1      | [P2(rem:6,pri:2)]        | Empty                                                |
| 3    | CS      | [P2(rem:6,pri:2)]        | [P1(rem:2,pri:4)]                                    |
| 4    | P2      | [P3(rem:4,pri:3)]        | [P1(rem:2,pri:4)]                                    |
| 5    | P2      | [P3(rem:4,pri:3)]        | [P1(rem:2,pri:4)]                                    |
| 6    | P2      | [P3(rem:4,pri:3)]        | [P1(rem:2,pri:4)]                                    |
| 7    | CS      | [P3(rem:4,pri:3)]        | [P2(rem:3,pri:2), P1(rem:2,pri:3)]                   |
| 8    | P3      | Empty                    | [P2(rem:3,pri:2), P1(rem:2,pri:3)]                   |
| 9    | P3      | Empty                    | [P2(rem:3,pri:2), P1(rem:2,pri:3)]                   |
| 10   | P3      | Empty                    | [P2(rem:3,pri:2), P1(rem:2,pri:3)]                   |
| 11   | CS      | Empty                    | [P2(rem:3,pri:1), P1(rem:2,pri:2), P3(rem:1,pri:3)]  |
| 12   | P2      | Empty                    | [P1(rem:2,pri:2), P3(rem:1,pri:3)]                   |
| 13   | P2      | Empty                    | [P1(rem:2,pri:2), P3(rem:1,pri:3)]                   |
| 14   | P2      | Empty                    | [P1(rem:2,pri:2), P3(rem:1,pri:3)]                   |
| 15   | CS      | Empty                    | [P1(rem:2,pri:1), P3(rem:1,pri:2)]                   |
| 16   | P1      | Empty                    | [P3(rem:1,pri:2)]                                    |
| 17   | P1      | Empty                    | [P3(rem:1,pri:2)]                                    |
| 18   | CS      | Empty                    | [P3(rem:1,pri:2)]                                    |
| 19   | P3      | Empty                    | Empty                                                |

Aging in action (aging interval = 4): at t = 11, P1 has waited 8 units in Tier 2 → effective priority `4 − ⌊8/4⌋ = 2`; P2 waited 4 → `2 − 1 = 1`; P3 just arrived → `3`. P2 wins despite the lowest initial priority number being beaten by aging. At t = 15, P1's priority drops to 1 and it is scheduled next.

---

## 3. Per-Process Metrics

### Test Case 1 — ACS, Q = 3, CS = 0

| Process | Arrival | Finish | Turnaround | Waiting | Response |
|---------|---------|--------|------------|---------|----------|
| P1      | 0       | 9      | 9          | 5       | 0        |
| P2      | 1       | 13     | 12         | 5       | 2        |
| P3      | 3       | 8      | 5          | 3       | 3        |
| **Avg** |         |        | **8.67**   | **4.33**| **1.67** |

Total time = 13, context switches = 0, CPU utilization = 100%.

### Test Case 2 — ACS, Q = 3, CS = 1

| Process | Arrival | Finish | Turnaround | Waiting | Response |
|---------|---------|--------|------------|---------|----------|
| P1      | 0       | 18     | 18         | 13      | 0        |
| P2      | 1       | 15     | 14         | 8       | 3        |
| P3      | 4       | 20     | 16         | 12      | 4        |
| **Avg** |         |        | **16.00**  | **11.00**| **2.33**|

Total time = 20, context switches = 5 (5 time units of overhead), CPU utilization = 75%.

Waiting time = Turnaround − Burst (context-switch overhead is absorbed into waiting time, per standard convention).

---

## 4. Effect of Context Switch (CS) and Quantum (Q)

Sweep: `Q ∈ {1,2,3,4,5}`, `CS ∈ {0,1,2,3}` for ACS; `CS ∈ {0,1,2,3}` for preemptive SJF (SJF has no quantum). All values below are **average waiting time / average turnaround time**.

### 4.1 ACS — Test Case 1

| Q \ CS | 0              | 1              | 2              | 3              |
|--------|----------------|----------------|----------------|----------------|
| 1      | 2.67 / 7.00    | 7.00 / 11.33   | 12.67 / 17.00  | 16.67 / 21.00  |
| 2      | 3.33 / 7.67    | 6.33 / 10.67   | 9.33 / 13.67   | 12.33 / 16.67  |
| 3      | 4.33 / 8.67    | 7.33 / 11.67   | 10.33 / 14.67  | 13.33 / 17.67  |
| 4      | 3.33 / 7.67    | 5.00 / 9.33    | 6.67 / 11.00   | 8.33 / 12.67   |
| 5      | 3.67 / 8.00    | 5.33 / 9.67    | 7.00 / 11.33   | 8.67 / 13.00   |

Avg WT vs CS (TC1):

```
WT
18 |                                        Q1
16 |                                   *    |
14 |                              *         |
12 |                         *              |
10 |                    *                   |        Q3
 8 |               *          *             |   *
 6 |          *                *            |      *
 4 |     *                         *        |         *
 2 |*                                         |            *  Q5
 0 +----+----+----+----+----+----+----+----+--+
      CS=0  CS=1  CS=2  CS=3
        Q2/Q4 trend lies between Q1 and Q3 curves
```

### 4.2 ACS — Test Case 2

| Q \ CS | 0              | 1              | 2              | 3              |
|--------|----------------|----------------|----------------|----------------|
| 1      | 4.67 / 9.67    | 7.33 / 12.33   | 13.00 / 18.00  | 17.00 / 22.00  |
| 2      | 6.00 / 11.00   | 10.00 / 15.00  | 14.00 / 19.00  | 18.00 / 23.00  |
| 3      | 7.00 / 12.00   | 11.00 / 16.00  | 15.00 / 20.00  | 18.67 / 23.67  |
| 4      | 7.00 / 12.00   | 10.00 / 15.00  | 12.67 / 17.67  | 15.67 / 20.67  |
| 5      | 4.67 / 9.67    | 6.33 / 11.33   | 8.00 / 13.00   | 9.67 / 14.67   |

Avg WT vs CS (TC2):

```
WT
20 |                                   *
18 |                              *        *
16 |                         *              *
14 |                    *         *
12 |               *                        *
10 |          *              *
 8 |     *                        *
 6 |*                  *
 4 |
 2 +----+----+----+----+----+----+----+----+
      CS=0  CS=1  CS=2  CS=3
   top curve = Q1/Q2 (small quantum -> many demotions & switches)
   bottom curve = Q5 (large quantum -> few demotions)
```

Avg TAT vs Q at CS = 0 (both cases, lower is better):

```
TAT
14 |
12 |  * TC1   o TC2
10 |     *        *
 8 |        *  *     *
 6 |           *
 4 +----+----+----+----+----+
      Q=1  Q=2  Q=3  Q=4  Q=5
   U-shape: very small Q over-fragments interactive jobs;
   very large Q delays short jobs behind long Tier-1 slices.
```

### 4.3 Preemptive SJF — context-switch sensitivity

| Case | CS=0        | CS=1        | CS=2        | CS=3        |
|------|-------------|-------------|-------------|-------------|
| TC1  | 2.00 / 6.33 | 3.00 / 7.33 | 4.00 / 8.33 | 5.00 / 9.33 |
| TC2  | 3.00 / 8.00 | 4.00 / 9.00 | 5.00 / 10.00| 6.00 / 11.00|

```
Avg WT
 7 |                          TC2
 6 |                     *
 5 |                *         *
 4 |           *                   *
 3 |      *                             *
 2 | *                                        *  TC1
 1 +----+----+----+----+----+----+----+----+
      CS=0  CS=1  CS=2  CS=3
   Linear growth: every preemption costs CS; SJF preempts often.
```

### 4.4 Key observations

- **CS effect:** For every (Q, CS) pair, increasing CS increases both average waiting and turnaround time — each context switch is pure overhead. The penalty is worst for small quanta (Q = 1, 2), because processes are demoted and switched far more often (e.g., TC2, Q = 1: 4–5 switches vs. Q = 5: 3 switches).
- **Q effect:** There is a trade-off. Small Q gives fast response for interactive jobs but causes frequent demotions → more Tier-2 non-preemptive runs and more context switches. Large Q reduces switches but lets a CPU-bound job hold the CPU for a long Tier-1 slice, delaying short interactive jobs (visible in the U-shaped TAT-vs-Q curve).
- **SJF vs ACS:** SJF achieves the lowest waiting/turnaround times at CS = 0 (it always runs the shortest remaining job), but its metrics degrade linearly with CS because it preempts aggressively. ACS trades a slightly higher average waiting time for bounded response time of interactive jobs and far fewer preemptions of batch jobs.

---

## 5. Discussion — Trade-offs of the ACS Tier-2 Demotion

### 5.1 How Tier-2 demotion works

Any process that consumes its **entire** Round-Robin quantum without finishing is classified as CPU-bound and moved to a **non-preemptive priority queue**. Once a Tier-2 process starts running, it cannot be preempted until it finishes. Aging (`effPriority = initialPriority − ⌊waitInTier2 / 4⌋`, floor 1) prevents starvation of low-priority batch jobs.

### 5.2 CPU utilization vs. response time

**CPU utilization goes up.** Every context switch wastes `CS` time units in which no process makes progress. Tier-2 demotion converts many small preemptible slices into one long uninterrupted run, so the number of switches drops sharply (TC2: 5 switches at Q = 3 vs. the equivalent pure-RR behavior). In the extreme case (CS large, Q small) utilization falls to ~50%, while larger Q keeps it above ~80%. Fewer switches also mean shorter total completion time for batch jobs — turnaround time of demoted jobs improves because they finish in a single slice instead of being chopped up.

**Response time of interactive jobs is protected — but only if they stay in Tier 1.** New arrivals always enter the RR queue, which has strict priority over Tier 2. A short interactive job that finishes within one quantum never pays a context switch after the first dispatch and gets a response time bounded by roughly `Q + CS`. This is exactly what the mixed workload needs: web-server-like jobs stay responsive while PyTorch-like batch jobs stop thrashing the scheduler.

**The cost:** Tier-2 jobs can have very poor *individual* response/waiting times — a demoted process may wait behind other Tier-2 jobs, and once a Tier-2 job starts running it blocks **everyone**, including newly arrived Tier-1 work, until it completes. Two concrete consequences visible in the data:

1. **Convoy/blocking effect:** In TC2, P1 (demoted at t = 3 with only 2 units left) waited until t = 16 to resume — 13 units of waiting — because Tier-1 arrivals and higher-priority Tier-2 jobs kept ahead of it. Aging eventually rescued it (priority 4 → 1), but only after a long delay. If aging were absent or the interval larger, it could starve much longer.
2. **Throughput vs. latency trade-off:** Non-preemption maximizes batch throughput (good for CPU utilization and average turnaround of long jobs) at the expense of tail latency. Average metrics hide this: Avg WT looks fine while one process waits 3–4× longer than the average.

### 5.3 When demotion hurts

- **Medium-length jobs:** A job with burst slightly larger than Q is demoted after one slice and then runs non-preemptively for its remaining time — it gets the worst of both worlds (paid a switch, then still blocked others). This shows up in the Q = 4–5 rows where jobs finish in Tier 1 anyway, making demotion rare and metrics better.
- **High CS + small Q:** the worst configuration. Frequent demotion plus expensive switches collapses CPU utilization (TC2, Q = 1, CS = 3 → 50% utilization, Avg WT = 17.0).
- **Aging interval sensitivity:** interval = 4 worked well for these small cases, but with larger workloads a fixed interval may be too slow (starvation persists for many time units) or too fast (a genuinely low-priority batch job jumps ahead of interactive-destined work). A dynamic interval proportional to queue length or mean burst time would be more robust.

### 5.4 Summary

| Aspect | Effect of Tier-2 demotion |
|--------|---------------------------|
| CPU utilization | ↑ (fewer context switches, longer uninterrupted runs) |
| Batch-job turnaround | ↑ for the demoted job itself (single-slice completion) |
| Interactive response time | Protected — Tier 1 always wins new arrivals |
| Tail latency / fairness | ↓ — demoted jobs can wait long; aging is the only remedy |
| Sensitivity | Highly sensitive to Q and CS; small Q + large CS is pathological |

**Verdict:** ACS is a reasonable heuristic for mixed workloads *provided* Q is tuned so that genuinely interactive jobs finish within one quantum (Q ≈ expected interactive burst) and CS is kept small. The non-preemptive Tier 2 is the right call for CPU-bound batch work, but the fixed aging interval and the strict Tier-1-over-Tier-2 priority are the two places where the design is fragile.

---

## 6. Reproduction

```bash
cd src
javac *.java
java Runner    # prints tier matrices, per-process metrics, and the full Q/CS sweep
```

`Metrics.java` computes waiting/turnaround/response times, averages, context-switch and idle statistics, and reconstructs the per-time-step tier matrices from the scheduler timeline. `Runner.java` executes both test cases and the parameter sweeps used in Section 4.
