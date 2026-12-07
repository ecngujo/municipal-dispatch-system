# GreedyDispatcher Heuristic Design, Complexity, and Limitations

## 1. Overview of `GreedyDispatcher`

[`GreedyDispatcher`](../src/algorithms/GreedyDispatcher.java) implements two deterministic greedy heuristics for municipal field crew operations over a weighted service-zone [`Graph`](../src/algorithms/Graph.java):

### 1.1 Single-Request Crew Assignment (`selectBestCrew`)

Given a citizen `Request`, a list of `Crew` candidates (`ArrayList<Crew>`), the zone `Graph`, and a `workloadWeight` (`DEFAULT_WORKLOAD_WEIGHT = 1`), `selectBestCrew` performs a single-pass greedy selection:

1. **Eligibility Filtering:** Retains only crews where:
   - `candidate.isAvailable()` is `true`
   - `candidate.getSpecialty() == request.getCategory()`
   - `graph.shortestDistance(candidate.getCurrentZoneId(), request.getZoneId()) >= 0` (the request zone is reachable from the crew's current zone)
2. **Linear Cost Scoring (`computeScore`):** Each eligible candidate receives a combined distance-and-workload score:
   - `score = distance + (activeWorkload * workloadWeight)`
3. **Deterministic Selection (`isBetterCandidate`):** Selects the locally minimum-cost crew, breaking ties across four levels:
   1. Lower `score`
   2. Shorter `distance`
   3. Lower `activeWorkload`
   4. Lexicographically smaller `crewId` (`candidate.getCrewId().compareTo(currentBest.getCrewId()) < 0`)

### 1.2 Multi-Stop Zone Routing (`buildGreedyRoute` and `buildRequestRoute`)

Given a `startZoneId`, a list of target zones (or `Request` objects in `buildRequestRoute`, which extracts each `request.getZoneId()`), and the zone `Graph`:

1. **Deduplication:** Collects unique target zones, excluding `startZoneId`.
2. **Nearest-Neighbor Construction:** Starts the route at `startZoneId`. While reachable unvisited targets remain, queries `graph.shortestDistance(currentZone, candidateZone)` for every remaining stop, appends the closest reachable target (breaking distance ties by lexicographically smaller `zoneId`), updates `currentZone`, and removes the visited stop from `remaining`. If no remaining stop is reachable (`bestIndex == -1`), route construction stops early.
3. **Total Route Distance (`calculateRouteDistance`):** Sums `graph.shortestDistance(route.get(i), route.get(i + 1))` across consecutive route legs, returning `-1` if any leg is unreachable.

---

## 2. Time and Auxiliary-Space Complexity (Big-O)

Let:
- `V` = number of zones (vertices) in `Graph`
- `E` = number of routes (edges) in `Graph`
- `C` = number of crews in `crews`
- `T` = raw size of input `targetZones` or `requests`
- `K` = number of unique reachable target stops (`K <= T`, `K < V`)
- `L` = number of zones in a route passed to `calculateRouteDistance`

### Underlying Shortest-Path Cost (`Graph.shortestDistance`)

`Graph` stores routes as adjacency lists (`ArrayList<ArrayList<Integer>>`) and computes shortest paths using Dijkstra's algorithm backed by a binary heap (`java.util.PriorityQueue<int[]>`). A single `shortestDistance(fromZoneId, toZoneId)` call runs in `O((V + E) log V)` time and uses `O(V + E)` worst-case auxiliary space (since stale heap entries are pushed lazily upon relaxation without decrease-key). Zone name lookups (`indexOf` / `containsZone`) scan `zoneNames` linearly in `O(V)` time.

### Complexity Summary by Method

| Method | Time Complexity (Worst Case) | Auxiliary Space | Notes |
| :--- | :--- | :--- | :--- |
| `computeScore` | `O(1)` | `O(1)` | Arithmetic validation and linear combination only |
| `selectBestCrew` | `O(C * (V + E) log V)` | `O(V + E)` | Validates `C` crew zones in `O(C * V)`, then runs Dijkstra up to `C` times (`O(V + C * V)` best-case if no crew is available and matching); Dijkstra workspace is reclaimed between sequential calls while `selectBestCrew` holds `O(1)` extra state |
| `buildGreedyRoute` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(K + V + E)` | Validates and deduplicates `T` input strings, then executes `K + (K - 1) + ... + 1 = K(K + 1)/2` shortest-path queries; `remaining` and `route` hold `O(K)` items plus `O(V + E)` per Dijkstra call |
| `buildRequestRoute` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(K + V + E)` | Extracts `T` zone IDs into a temporary list (`O(T)` space) and delegates to `buildGreedyRoute` |
| `calculateRouteDistance` | `O(L * (V + E) log V)` | `O(V + E)` | Validates `L` route entries in `O(L * V)` and evaluates `L - 1` consecutive legs |

---

## 3. Concrete Limitations and Counterexamples

Because greedy heuristics commit to the best immediate choice without lookahead or global backtracking, `GreedyDispatcher` can produce suboptimal outcomes in both single-crew assignment and multi-stop routing.

### Counterexample 1: Sequential Dispatch Myopia (Suboptimal Fleet-Wide Assignment)

**Setup:** Consider an undirected linear road network with 4 zones:

```text
Z04 --(6 km)-- Z01 --(1 km)-- Z02 --(2 km)-- Z03
```

- Pairwise shortest distances:
  - `d(Z02, Z01) = 1 km`
  - `d(Z02, Z03) = 2 km`
  - `d(Z04, Z01) = 6 km`
  - `d(Z04, Z03) = 6 + 1 + 2 = 9 km`
- Available `WATER` crews (both with `activeWorkload = 0`):
  - **Crew A (`C01`)** stationed at `Z02`
  - **Crew B (`C02`)** stationed at `Z04`
- Incoming urgent requests dispatched sequentially:
  - **Request `R1`:** `WATER` in `Z01` (urgency `4`), processed first
  - **Request `R2`:** `WATER` in `Z03` (urgency `5`), processed immediately after `R1`

**Greedy Outcome (`selectBestCrew`):**
1. When dispatching `R1` (`Z01`), `selectBestCrew` evaluates Crew A (`score = 1`) vs. Crew B (`score = 6`) and assigns **Crew A (`1 km`)**, marking Crew A unavailable.
2. When dispatching `R2` (`Z03`), Crew A is no longer available, leaving only **Crew B** at distance `9 km`.
- **Greedy total travel distance:** `1 + 9 = 10 km`, and the critical urgency-5 request `R2` waits for a `9 km` response.

**Globally Optimal Batch Assignment:**
- Assign **Crew B** to `R1` (`6 km`) and keep **Crew A** for `R2` (`2 km`):
- **Optimal total travel distance:** `6 + 2 = 8 km` (`20%` shorter overall, and critical `R2` receives a `2 km` response instead of `9 km`).

**Why it fails:** `selectBestCrew` optimizes one request at a time in isolation and cannot reserve a centrally located crew (`C01` at `Z02`) for an adjacent critical request (`R2` at `Z03`).

---

### Counterexample 2: Nearest-Neighbor Multi-Stop Backtracking Trap (`buildGreedyRoute`)

**Setup:** Consider a single crew starting at depot `Z01` that must visit targets `[Z02, Z03, Z04]` in an undirected corridor graph with a West corridor and an East spur:

```text
Z04 --(3 km)-- Z02 --(3 km)-- Z01 --(4 km)-- Z03
```

- Key pairwise shortest distances:
  - `d(Z01, Z02) = 3 km`, `d(Z01, Z03) = 4 km`, `d(Z01, Z04) = 6 km`
  - `d(Z02, Z04) = 3 km`, `d(Z02, Z03) = 7 km`, `d(Z04, Z03) = 10 km`

**Greedy Route (`buildGreedyRoute("Z01", [Z02, Z03, Z04], graph)`):**
1. From `Z01`, the nearest target is `Z02` (`3 km < 4 km < 6 km`).
2. From `Z02`, the nearest unvisited target is `Z04` (`3 km < 7 km`).
3. From `Z04`, the only remaining target is `Z03`, forcing a full backtrack past `Z02` and `Z01` (`10 km`).
- **Greedy route:** `[Z01, Z02, Z04, Z03]`
- **Greedy total distance:** `3 + 3 + 10 = 16 km`

**Globally Optimal Open Route:**
- Visit the shorter East spur (`Z03`, `4 km`) first so the crew only backtracks `4 km` through `Z01` instead of `6 km` from the far end of the West corridor:
- **Optimal route:** `[Z01, Z03, Z02, Z04]`
- **Optimal total distance:** `4 + 7 + 3 = 14 km` (`2 km` shorter).

**Why it fails:** Nearest-Neighbor commits greedily to the West cluster (`Z02 -> Z04`) without accounting for the return cost of the unvisited East spur (`Z03`).

---

### Counterexample 3: Urgency-Blind Stop Ordering and Static Linear Scoring

**Setup:** Consider a crew at `Z01` assigned two queued stops via `buildRequestRoute`:
- **Stop 1:** Request `R10` in `Z02` (`2 km` away), `urgencyLevel = 1` (routine tree trimming)
- **Stop 2:** Request `R11` in `Z03` (`3 km` away), `urgencyLevel = 5` (downed power line hazard)

**Greedy Behavior:**
- `buildRequestRoute` copies only `request.getZoneId()` into a list of target strings and delegates directly to `buildGreedyRoute`. Because `d(Z01, Z02) = 2 km < d(Z01, Z03) = 3 km`, it orders the route `[Z01, Z02, Z03]`, servicing the routine urgency-1 request before the critical urgency-5 hazard.
- Similarly, in `selectBestCrew`, `computeScore = distance + (activeWorkload * workloadWeight)` combines `distance` (kilometers) and `activeWorkload` (integer job count) linearly under static edge weights. It assumes all active tasks take equal time to finish (e.g., treating a 15-minute valve inspection identically to a 6-hour main repair) and ignores time-dependent road congestion or directional delays.

---

## 4. Why Greedy Dispatch Is Still Used and Potential Improvements

Despite not guaranteeing global optimality, `GreedyDispatcher` is effective for interactive municipal dispatch because:
- **Predictable Low Latency:** Dispatch decisions and routes run in low-degree polynomial time without combinatorial search timeouts.
- **Deterministic Behavior:** Explicit multi-level tie-breaking (`score` -> `distance` -> `activeWorkload` -> `crewId` for crews, and `distance` -> `zoneId` for routes) keeps behavior reproducible across runs and unit tests.
- **Zero External Solver Dependencies:** Runs cleanly using only core Java arrays/`ArrayList` and `Graph.shortestDistance`.

If global optimality is required in a larger production system, `GreedyDispatcher` could be extended with:
1. **Min-Cost Bipartite Matching (e.g., Hungarian Algorithm):** Assign batches of simultaneous requests to available crews to minimize total fleet travel distance and urgency-weighted wait time.
2. **2-Opt Local Search or Held-Karp Dynamic Programming:** Refine `buildGreedyRoute` output (2-opt edge swaps) or compute the exact shortest open Hamiltonian path when stop counts per crew are small.
3. **Urgency-Weighted and Time-Estimated Scoring:** Weight route stops by `urgencyLevel` and use estimated remaining minutes on active jobs rather than raw task counts.
