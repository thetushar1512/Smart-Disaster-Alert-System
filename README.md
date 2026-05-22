# Smart Disaster Alert System
## ECOM F213 — Object Oriented Programming Project

---

## How to Run
please change directory to  SmartDisasterAlertSystem before running
```bash
javac -d out src/disaster/*.java
java -cp out disaster.Main
```

**Demo login credentials:**
| Username | Password  | Role   |
|----------|-----------|--------|
| admin    | admin123  | ADMIN  |
| staff1   | staff123  | STAFF  |
| viewer   | view123   | PUBLIC |

---

## Input Format (Menu Option 3)



---

## OOP Requirements Rubric

| # | Requirement              | Count | Where Used |
|---|--------------------------|-------|------------|
| 1 | **Nested classes**       | 2     | `HistoricalDataStore.ParameterStats` (static nested), `SeverityLevel.fromProbability()` in same file as Alert |
| 2 | **Abstract class**       | 2     | `DisasterModel` (abstract base for all 4 models), `BaseUser` (abstract base for user roles) |
| 3 | **Interface**            | 2     | `Alertable` (implemented by `AlertSystem`), `User` (implemented by `BaseUser` and all role classes) |
| 4 | **Hierarchical inheritance** | 2  | `DisasterModel → FloodModel / EarthquakeModel / HeatwaveModel / StormModel`; `BaseUser → AdminUser / StaffUser / PublicUser` |
| 5 | **Package**              | 1     | All classes in `disaster` package |
| 6 | **Exception handling**   | 4     | `DataFileException`, `InsufficientDataException`, `InvalidInputException`, `AccessDeniedException` |
| 7 | **I/O (File Handling)**  | 2     | `BufferedReader` (CSV reading in `HistoricalDataStore`), `BufferedWriter` (log writing in `Logger`) |
| 8 | **Overloaded methods**   | 4     | `AlertSystem.evaluate()` (Map vs vararg), `PredictionEngine.predict()` (Reading vs raw params), `Logger.logAlerts()` (List vs single), `ReportGenerator` report methods |
| 9 | **Overloaded constructors** | 3  | `EnvironmentalReading` (with/without serial), `Logger` (with/without folder path), `DisasterModel` subclasses via constructor chain |
| 10| **Vararg overloading**   | 1     | `AlertSystem.evaluate(EnvironmentalReading, double... probs)` |
| 11| **Wrappers**             | 2     | `Integer.parseInt()` and `Double.parseDouble()` in `Main.parseReading()`, `Integer::sum` in `ReportGenerator` |

---

## System Architecture

```
Main (entry point)
 ├── AuthManager          → Login & role-based access control
 ├── HistoricalDataStore  → Reads 4 CSV files, stores readings + stats
 ├── PredictionEngine     → Trains 4 DisasterModel subclasses
 │    ├── FloodModel      extends DisasterModel (abstract)
 │    ├── EarthquakeModel extends DisasterModel
 │    ├── HeatwaveModel   extends DisasterModel
 │    └── StormModel      extends DisasterModel
 ├── AlertSystem          implements Alertable (interface)
 ├── ReportGenerator      → 3 report types
 └── Logger               → 3 log files (patterns, input, alert)
```

**Severity thresholds:**
| Severity  | Probability |
|-----------|-------------|
| LOW       | ≥ 20%       |
| MODERATE  | ≥ 40%       |
| HIGH      | ≥ 60%       |
| CRITICAL  | ≥ 80%       |

---

## File Structure

```
SmartDisasterAlertSystem/
├── run.sh
├── README.md
├── data/
│   └── historical/
│       ├── flood_history.csv
│       ├── earthquake_history.csv
│       ├── heatwave_history.csv
│       └── storm_history.csv
├── logs/                         ← auto-created at runtime
│   ├── patterns_log.txt
│   ├── input_log.txt
│   └── alert_log.txt
└── src/
    └── disaster/
        ├── Main.java
        ├── EnvironmentalReading.java
        ├── TriangularParams.java
        ├── DisasterType.java
        ├── DisasterModel.java        ← abstract
        ├── DisasterModels.java       ← 4 concrete subclasses + factory
        ├── Exceptions.java           ← 4 custom exceptions
        ├── HistoricalDataStore.java
        ├── AlertSystem.java          ← SeverityLevel, Alert, Alertable interface, AlertSystem
        ├── AuthManager.java          ← User interface, BaseUser abstract, 3 role classes
        ├── PredictionEngine.java
        ├── ReportGenerator.java
        └── Logger.java
```
