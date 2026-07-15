# PRG2104 Assignment 2 — UK Online Retail (Group 47)

Dataset: 2

## Roles
- Architect: [Vitalii Markov] — data model (CaseClass.scala), CSV loading (CSVLoader.scala)
- Coder: [Sherlyn Callista Hutama Pribadi] — Section 1 analytical questions (Main.scala: Q1, Q2, Q3)
- Documenter: [Waniya Mehak] — README, Section 2 discussion, AI Interaction Log,Section 1,2,3 answers (.docx)

## Project Structure
.
├── build.sbt
├── project/
│   └── build.properties
├── src/main/
│   ├── resources/
│   │   └── data.csv
│   └── scala/
│       ├── CaseClass.scala
│       ├── CSVLoader.scala
│       └── Main.scala
├── docs/
│   └── output.txt
└── data.csv.zip

## Design Notes
`CaseClass.scala` defines `Retail` (one transaction line) and `CountryRevenue`
(country + aggregated revenue). `CSVLoader.scala` reads `data.csv` from the
classpath via `getResourceAsStream`, parses each row with a
for-comprehension over `Option`s (`toIntOption`, `toDoubleOption`), and
returns `Try[List[Retail]]` — no exception escapes to the caller.
`Main.scala` pattern-matches on `Success`/`Failure` and runs all three
analyses.

## Section 1 Question Targets
- **Q1 (Top-N):** Top 5 countries by total revenue
- **Q2 (Aggregation by group):** Total quantity sold per country
- **Q3 (Filter + relational pipeline):** Countries with more than 1000
  orders AND average revenue per order above the dataset-wide average

## Requirements
- Scala 3.3.8
- sbt 1.12.11
- scala-csv 2.0.0 (declared in `build.sbt`)

## Instructions to run the code
1. Clone this repository:
```bash
   git clone https://github.com/sunwaydcis/assignment-2-group-prg2104_a2_group47.git
```
2. Extract `data.csv.zip` to `src/main/resources/`
3. Delete the `dat` placeholder file in `src/main/resources/`
4. Navigate to the project directory:
```bash
   cd UKOnlineRetailAnalysis
```
5. Compile:
```bash
   sbt clean compile
```
6. Run:
```bash
   sbt run
```

## Sample Output
See `docs/output.txt` for a full sample run.

