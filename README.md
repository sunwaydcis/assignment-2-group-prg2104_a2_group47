# PRG2104 Assignment 2 — UK Online Retail (Group 47)

Dataset: 2

## Roles
- Architect: [Vitalii Markov] — data model (CaseClass.scala), CSV loading (CSVLoader.scala)
- Coder: [Sherlyn Callista Hutama Pribadi] — Section 1 analytical questions (Main.scala: Q1, Q2, Q3)
- Documenter: [Waniya Mehak] — README, Section 2 discussion, AI Interaction Log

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

