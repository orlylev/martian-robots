# Martian Robots

An implementation of the **Martian Robots** problem written in **Java 21**, with zero third-party runtime dependencies.

---

## 1. Prerequisites
* **Java 21 LTS** or later (`java --version`)
* No Maven installation required — the repository includes the **Maven Wrapper** (`./mvnw` / `mvnw.cmd`). If you already have Maven 3.9+ installed, standard `mvn` commands also work.

---

## 2. How to Run

### Option A: Run the Demo (Default Sample Input)
Runs the simulation against the sample input bundled in `src/main/resources/sample-input.txt`:
```bash
# macOS / Linux
./mvnw compile exec:java

# Windows (PowerShell / CMD)
.\mvnw.cmd compile exec:java
```

### Option B: Run With an Input File
Pass the path to any input file as an argument:
```bash
# macOS / Linux
./mvnw compile exec:java -Dexec.args="path/to/input.txt"

# Windows (PowerShell / CMD)
.\mvnw.cmd compile exec:java -Dexec.args="path\to\input.txt"
```

### Option C: Run the Packaged JAR
```bash
# Build the JAR
./mvnw clean package

# Run with demo sample
java -jar target/martian-robots-1.0.0.jar

# Run with a file argument
java -jar target/martian-robots-1.0.0.jar path/to/input.txt

# Or pipe input via stdin
cat src/main/resources/sample-input.txt | java -jar target/martian-robots-1.0.0.jar -
```

### Verbose Telemetry (`--debug`)
* **Default:** Prints **strictly the specification output** (`1 1 E`, `3 3 N LOST`, `2 3 S`) with zero log clutter.
* **`--debug` (or `-d`):** Enables diagnostic telemetry on `stderr` showing grid boundaries, 1-square moves, 90° rotations, and scent protection events:
  ```bash
  java -jar target/martian-robots-1.0.0.jar --debug
  # Or via wrapper:
  ./mvnw compile exec:java -Dexec.args="--debug"
  ```

---

## 3. Running Tests & Building

### Run All Tests
```bash
# macOS / Linux
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test

# (Or using local Maven: mvn test)
```
*Executes all 70 unit, edge case, and end-to-end acceptance tests in < 1 second.*

### Build Executable JAR
```bash
# macOS / Linux
./mvnw clean package

# Windows (PowerShell / CMD)
.\mvnw.cmd clean package
```
*Produces the standalone executable at `target/martian-robots-1.0.0.jar`.*

---

## 4. Key Architectural Decisions & Design Rationale

The architecture emphasizes clean domain modeling, immutable state transitions, and strong typing with modern Java 21, keeping the core engine lightweight, self-contained, and free of unnecessary external dependencies.

### A. Discrete Finite-State Machine: `(State, World) -> NextState`
A robot navigating Mars is modeled as an immutable state transition:
* `RobotState` is an immutable Java 21 `record (Coordinate, Orientation, isLost)`.
* Every rotation or movement returns a fresh snapshot without mutating existing references, eliminating temporal bugs and concurrency side-effects.

### B. Command Extensibility (Open-Closed Principle)
The system supports adding new movement or action commands without modifying existing domain, parser, or simulation classes:
* Commands implement a functional transition interface:
  ```java
  @FunctionalInterface
  public interface Command {
      RobotState apply(RobotState current, Grid grid);
  }
  ```
* Commands are registered dynamically in a `CommandRegistry`. Adding new instructions (e.g., `'B'` for Reverse or `'U'` for U-Turn) requires **zero changes** to existing code:
  ```java
  registry.register('B', (current, grid) -> current.withCoordinate(
      current.coordinate().translate(-current.orientation().dx(), -current.orientation().dy())
  ));
  ```

### C. Streaming I/O & Continuous Stream Support ($O(1)$ Memory)
* Rather than loading the entire file into memory upfront, `StreamingMissionRunner` processes input sequentially line-by-line via `BufferedReader`.
* As each robot completes its instructions, its final position is emitted immediately, and its state goes out of scope—ensuring no historical robot objects accumulate in memory.
* **Support for Long Files & Endless Streams:** The runner can process arbitrarily large files or continuous, unbounded input streams piped from `stdin` without memory growth.
* **Alternative Considered & Trade-off (Upfront Batch Validation):**
  * *The Trade-off:* Pre-loading the full file allows validating every robot definition upfront before executing any instructions. However, this approach requires $O(N)$ heap memory, risks `OutOfMemoryError` on large datasets, and fundamentally cannot support continuous streaming.
  * *Why Streaming was Chosen:* Streaming delivers constant $O(1)$ memory overhead, zero execution latency, and still pinpoints the exact line number on syntax failures.

### D. Bounded Scent State
The only persistent state retained across robot missions is the grid's scent registry (`Set<Coordinate> scents`). Because scents are only deposited along boundary coordinates, memory overhead remains minimal and bounded throughout execution.

### E. Fail-Fast Validation & State Integrity (Robots Are Not Stateless)
* Inputs violating constraints—such as coordinates exceeding 50 (e.g. `51 10`), negative coordinates, invalid orientations, unknown commands, or instruction strings $\ge 100$ characters—are **never silently ignored or skipped**.
* The application strictly enforces **fail-fast execution**: any constraint or syntax violation immediately raises a line-numbered `ValidationException` (e.g. `Line 1: Grid maxX must be between 0 and 50, but received: 51`), outputs the error to `stderr`, and exits with status code 1.
* **Architectural Rationale:** While an individual robot's movements can be modeled as pure transitions, **robots in a sequence are not stateless relative to each other**. They are statefully coupled through the grid's shared scent registry. If an invalid robot definition were silently skipped in an attempt at "resilience", any scent that robot would have left upon falling off an edge is lost, causing subsequent robots to fall off and corrupting downstream simulation outcomes.

---

## 5. Assumptions & Edge Case Decisions

1. **Corner Scent Behavior:**
   * Scents are tracked per grid `Coordinate`. At corner coordinates (e.g. `(5, 3)`), a robot falling off North leaves a scent on `(5, 3)`. That scent protects any subsequent robot standing on `(5, 3)` from falling off the grid in any direction (including East).
2. **Commands Sent to Lost Robots:**
   * If a robot falls off the grid, it immediately stops moving and halts further instruction execution.
3. **Whitespace & Blank Lines:**
   * In accordance with the Robustness Principle, blank lines (whether leading, separating robot blocks, or trailing at the end of the file) and lines starting with `#` are safely treated as whitespace delimiters. This ensures compatibility with both dense inputs and human-spaced test files.

---

## 6. Input Format & Sample Verification

### Input Specification & Constraints
* **Grid Bounds (Line 1):** Upper-right coordinates `maxX maxY` (e.g. `5 3`). The lower-left coordinate is assumed to be `(0, 0)`.
* **Robot Sequence (Two lines per robot):**
  * *Line 1:* Initial position and orientation `x y Orientation` (e.g. `1 1 E`). Valid orientations are `N`, `S`, `E`, and `W`.
  * *Line 2:* Command instruction string (e.g. `RFRFRFRF`) composed of `L` (Left 90°), `R` (Right 90°), and `F` (Forward 1 unit).
* **Core Constraints:**
  * **Coordinate Upper Limit (≤ 50):** The maximum value for any coordinate ($x$ or $y$) is **50**.
  * **Instruction String Length (< 100):** Instruction strings must be strictly less than 100 characters in length.

### Sample Input (`src/main/resources/sample-input.txt`):
```text
5 3
1 1 E
RFRFRFRF
3 2 N
FRRFLLFFRRFLL
0 3 W
LLFFFLFLFL
```

### Expected Output:
```text
1 1 E
3 3 N LOST
2 3 S
```
*Note: Specification output is written strictly to `stdout` (`System.out`), while diagnostic telemetry (`--debug`) and errors are routed to `stderr`.*

---

## 7. What I Would Do With More Time
* **CI/CD Pipeline:** Add a lightweight GitHub Actions workflow (`.github/workflows/ci.yml`) to automatically compile, verify, and package the project on every push and pull request.
* **CLI Flag Parsing:** Introduce explicit `--help` handling and validation against unrecognized command-line arguments.
