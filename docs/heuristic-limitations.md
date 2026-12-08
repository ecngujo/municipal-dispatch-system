# GreedyDispatcher Design, Complexity, and Limitations

## 1. How `GreedyDispatcher` Works

[`GreedyDispatcher`](../src/algorithms/GreedyDispatcher.java) uses two greedy methods on the weighted service-zone [`Graph`](../src/algorithms/Graph.java):

### 1.1 Picking the Best Crew for One Request (`selectBestCrew`)

Given one `Request`, a list of `Crew` candidates, the zone `Graph`, and a `workloadWeight` (`DEFAULT_WORKLOAD_WEIGHT = 1`), `selectBestCrew` checks each crew in one pass:

- **Eligibility Checks:** Keeps only crews where:
  - `candidate.isAvailable()` is `true`
  - `candidate.getSpecialty() == request.getCategory()`
  - `graph.shortestDistance(candidate.getCurrentZoneId(), request.getZoneId()) >= 0` (there is a valid road path from the crew's zone to the request zone)
- **Score Formula (`computeScore`):** Gives each valid crew a score combining travel distance and current workload:
  - `score = distance + (activeWorkload * workloadWeight)`
- **Tie-Breaking (`isBetterCandidate`):** Picks the crew with the lowest score. If two crews tie, it picks in this order:
  1. Lower `score`
  2. Shorter `distance`
  3. Lower `activeWorkload`
  4. Smaller `crewId` using `compareCrewIds` (compares letter prefixes ignoring uppercase/lowercase and compares trailing numbers numerically, so `C2` comes before `C10`)

### 1.2 Multi-Stop Zone Routing (`buildGreedyRoute` and `buildRequestRoute`)

Given a starting zone `startZoneId`, a list of target zones (or `Request` objects in `buildRequestRoute`, which reads each `request.getZoneId()`), and the zone `Graph`:

- **Remove Duplicates:** Collects unique target zones and skips `startZoneId`.
- **Nearest-Neighbor Route:** Starts at `startZoneId`. At each step, checks `graph.shortestDistance(currentZone, candidateZone)` for every unvisited stop, picks the closest reachable zone (breaking ties alphabetically by `zoneId`), moves there, and stops early if the remaining stops are unreachable.
- **Total Route Distance (`calculateRouteDistance`):** Adds `graph.shortestDistance(route.get(i), route.get(i + 1))` across each leg of the route, returning `-1` if any leg cannot be reached.

---

## 2. Big-O Time and Space Complexity

Let:
- `V` = number of zones in `Graph`
- `E` = number of road routes in `Graph`
- `C` = number of crews in `crews`
- `T` = raw size of input `targetZones` or `requests`
- `K` = number of unique reachable stops (`K <= T`, `K < V`)
- `L` = number of zones in a finished route

### Shortest-Path Helper (`Graph.shortestDistance`)

`Graph` stores routes as adjacency lists (`ArrayList<ArrayList<Integer>>`) and finds shortest paths using Dijkstra's algorithm with a `java.util.PriorityQueue<int[]>`. One call to `shortestDistance` takes `O((V + E) log V)` time on average and in the worst case, and uses `O(V + E)` space for distances and heap entries. Zone name lookups (`indexOf` / `containsZone`) scan the zone list in `O(V)` time.

| Method | Average Time | Worst-Case Time | Space Complexity | Simple Note |
| :--- | :--- | :--- | :--- | :--- |
| `Graph.shortestDistance` | `O((V + E) log V)` | `O((V + E) log V)` | `O(V + E)` space | Dijkstra shortest path from one zone to another |
| `computeScore` | `O(1)` | `O(1)` | `O(1)` space | Simple arithmetic (`distance + activeWorkload * workloadWeight`) |
| `selectBestCrew` | `O(C * (V + E) log V)` | `O(C * (V + E) log V)` | `O(V + E)` space | Runs `shortestDistance` up to `C` times (`O(V + C * V)` if no crew matches) |
| `buildGreedyRoute` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(K + V + E)` space | Finds nearest remaining stop `K` times (`K(K + 1)/2` shortest-path calls) |
| `buildRequestRoute` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(T * (V + K) + K^2 * (V + E) log V)` | `O(K + V + E)` space | Copies `T` zone IDs into a list (`O(T)` space) and calls `buildGreedyRoute` |
| `calculateRouteDistance` | `O(L * (V + E) log V)` | `O(L * (V + E) log V)` | `O(V + E)` space | Checks `L - 1` consecutive route legs |

---

## 3. Examples Where Greedy Is Not Globally Best

Greedy algorithms pick the best option right in front of them without looking ahead at later requests or future stops. Below are three concrete cases where `GreedyDispatcher` misses the best overall solution.

### Example 1: Picking the Closest Crew Now Hurts the Next Emergency (`selectBestCrew`)

Suppose we have four connected zones in a straight line:

```text
Z04 --(6 km)-- Z01 --(1 km)-- Z02 --(2 km)-- Z03
```

- Distances between zones:
  - `Z02` to `Z01` = `1 km`
  - `Z02` to `Z03` = `2 km`
  - `Z04` to `Z01` = `6 km`
  - `Z04` to `Z03` = `6 + 1 + 2 = 9 km`
- Available `WATER` crews (both with `activeWorkload = 0`):
  - **Crew A (`C01`)** at `Z02`
  - **Crew B (`C02`)** at `Z04`
- Two urgent requests dispatched one right after the other:
  - **Request `R1`:** `WATER` at `Z01` (urgency `4`), dispatched first
  - **Request `R2`:** `WATER` at `Z03` (urgency `5`), dispatched second

**What Greedy Does:**
1. For `R1` (`Z01`), Crew A is `1 km` away and Crew B is `6 km` away, so `selectBestCrew` sends **Crew A (`1 km`)** and marks Crew A busy.
2. For `R2` (`Z03`), only **Crew B** is left, so Crew B must drive `9 km`.
- **Total travel distance:** `1 + 9 = 10 km`, and the urgency-5 emergency `R2` waits for a `9 km` drive.

**Better Overall Pairing:**
- Send **Crew B** to `R1` (`6 km`) and keep **Crew A** for `R2` (`2 km`):
- **Total travel distance:** `6 + 2 = 8 km` (`2 km` less overall, and critical `R2` gets help in `2 km` instead of `9 km`).

---

### Example 2: Nearest-Neighbor Routing Causes Extra Backtracking (`buildGreedyRoute`)

Suppose one crew starts at `Z01` and needs to visit `[Z02, Z03, Z04]` on this road layout:

```text
Z04 --(3 km)-- Z02 --(3 km)-- Z01 --(4 km)-- Z03
```

- Distances:
  - `Z01` to `Z02` = `3 km`, `Z01` to `Z03` = `4 km`, `Z01` to `Z04` = `6 km`
  - `Z02` to `Z04` = `3 km`, `Z02` to `Z03` = `7 km`, `Z04` to `Z03` = `10 km`

**What `buildGreedyRoute("Z01", [Z02, Z03, Z04], graph)` Picks:**
1. From `Z01`, the closest stop is `Z02` (`3 km` vs. `4 km` to `Z03`).
2. From `Z02`, the closest unvisited stop is `Z04` (`3 km` vs. `7 km` to `Z03`).
3. From `Z04`, it must drive all the way back past `Z02` and `Z01` to reach `Z03` (`10 km`).
- **Greedy route:** `[Z01, Z02, Z04, Z03]`
- **Greedy total distance:** `3 + 3 + 10 = 16 km`

**Shorter Overall Route:**
- Visit `Z03` (`4 km` east spur) first so the backtrack is shorter, then finish the west side (`Z02 -> Z04`):
- **Best route:** `[Z01, Z03, Z02, Z04]`
- **Best total distance:** `4 + 7 + 3 = 14 km` (`2 km` shorter).

---

### Example 3: Multi-Stop Order Ignores Urgency and Repair Time (`buildRequestRoute` and `computeScore`)

Suppose a crew at `Z01` has two assigned requests:
- **Stop 1:** Request `R10` in `Z02` (`2 km` away), urgency `1` (routine tree trimming)
- **Stop 2:** Request `R11` in `Z03` (`3 km` away), urgency `5` (downed power line hazard)

**What Greedy Does:**
- `buildRequestRoute` copies only each request's `zoneId` string and calls `buildGreedyRoute`. Because `Z02` (`2 km`) is closer than `Z03` (`3 km`), it puts `Z02` first even though `R11` is an urgency-5 electrical hazard.
- In `selectBestCrew`, `computeScore = distance + (activeWorkload * workloadWeight)` also treats every active task as equal weight (a quick 15-minute valve check counts the same as a 6-hour pipe repair) and uses fixed road weights that ignore live traffic.

---

## 4. Why We Still Use Greedy Dispatch and Possible Improvements

Even though greedy dispatch is not always globally optimal, it fits a real-time municipal simulator because:
- **Fast Response:** Crew selection and routes finish quickly without slow brute-force search over every possible combination.
- **Consistent Tie-Breaking:** Equal scores always pick the same winner using distance, workload, and `compareCrewIds` (and zone ID order for routes).
- **Simple Code:** Runs using only `ArrayList` and `Graph.shortestDistance` with no external libraries.

If the system needed globally optimal plans later, we could improve it by:
- **Matching Urgent Batches Together:** Pair multiple pending urgent requests with available crews at once to minimize total city-wide travel distance.
- **Swapping Route Legs (2-Opt):** Check pairs of stops in the greedy route and swap them whenever doing so reduces total distance.
- **Weighted Stop Priority:** Factor `urgencyLevel` and estimated repair minutes into stop ordering and crew workload scores.
