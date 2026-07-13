# PRG2104 Assignment 2 — UK Online Retail

Dataset: [E-Commerce Data](https://www.kaggle.com/datasets/carrie1/ecommerce-data) (curated shortlist #2).

## Architect scope

`src/main/scala/Main.scala` defines the `RetailTransaction` case class, loads and validates the CSV through `RetailDataLoader`, and exposes the high-level cancellation pipeline in `CancellationAnalysis`. File and parsing failures return `Either[String, ...]`; no I/O exception is exposed to the user.

The dataset has no named segment column, so `Country` is used as the customer-segment proxy. A cancellation is an invoice number beginning with `C`. Potential lost revenue is calculated as `abs(Quantity) * UnitPrice` for cancelled rows. Cancellation rate is cancelled line count divided by total line count within each product or country.

## Run

Place the Kaggle CSV at `data/ecommerce-data.csv`, then run:

```text
sbt clean compile
sbt "run data/ecommerce-data.csv"
```

The program prints the five products, five country segments, and total potential revenue lost.
