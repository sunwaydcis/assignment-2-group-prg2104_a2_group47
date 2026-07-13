import com.github.tototoshi.csv.CSVReader

import java.io.File
import scala.util.Try

final case class RetailTransaction(
    invoiceNo: String,
    stockCode: String,
    description: String,
    quantity: Int,
    unitPrice: BigDecimal,
    customerId: Option[String],
    country: String
) {
  val cancelled: Boolean = invoiceNo.trim.toUpperCase.startsWith("C")
  val revenue: BigDecimal = BigDecimal(quantity.abs) * unitPrice
}

final case class CancellationSummary(
    name: String,
    totalLines: Int,
    cancelledLines: Int,
    cancellationRate: BigDecimal,
    lostRevenue: BigDecimal
)

object RetailDataLoader {
  private val requiredHeaders = Set(
    "InvoiceNo",
    "StockCode",
    "Description",
    "Quantity",
    "UnitPrice",
    "CustomerID",
    "Country"
  )

  def load(path: String): Either[String, List[RetailTransaction]] =
    Try {
      val reader = CSVReader.open(new File(path))
      try reader.allWithHeaders()
      finally reader.close()
    }.toEither.left.map(error => s"Could not read CSV '$path': ${error.getMessage}").flatMap { rows =>
      rows.headOption match {
        case Some(row) if !requiredHeaders.subsetOf(row.keySet) =>
          Left(s"CSV is missing required headers: ${requiredHeaders.diff(row.keySet).mkString(", ")}")
        case _ =>
          rows.zipWithIndex.foldLeft[Either[String, List[RetailTransaction]]](Right(Nil)) {
            case (Right(parsed), (row, index)) =>
              parseRow(row, index + 2).map(parsed :+ _)
            case (left @ Left(_), _) => left
          }
      }
    }

  private def parseRow(row: Map[String, String], line: Int): Either[String, RetailTransaction] =
    for {
      invoiceNo <- nonEmpty(row.getOrElse("InvoiceNo", ""), "InvoiceNo", line)
      stockCode <- nonEmpty(row.getOrElse("StockCode", ""), "StockCode", line)
      description = row.getOrElse("Description", "").trim
      quantity <- parseInt(row.getOrElse("Quantity", ""), "Quantity", line)
      unitPrice <- parseDecimal(row.getOrElse("UnitPrice", ""), "UnitPrice", line)
      country <- nonEmpty(row.getOrElse("Country", ""), "Country", line)
    } yield RetailTransaction(
      invoiceNo,
      stockCode,
      description,
      quantity,
      unitPrice,
      Option(row.getOrElse("CustomerID", "").trim).filter(_.nonEmpty),
      country
    )

  private def nonEmpty(value: String, field: String, line: Int): Either[String, String] =
    Option(value.trim).filter(_.nonEmpty).toRight(s"Line $line has an empty $field")

  private def parseInt(value: String, field: String, line: Int): Either[String, Int] =
    value.trim.toIntOption.toRight(s"Line $line has an invalid $field: '$value'")

  private def parseDecimal(value: String, field: String, line: Int): Either[String, BigDecimal] =
    Try(BigDecimal(value.trim)).toEither.left.map(_ => s"Line $line has an invalid $field: '$value'")
}

object CancellationAnalysis {
  def summarize(transactions: List[RetailTransaction], key: RetailTransaction => String): List[CancellationSummary] =
    transactions
      .groupBy(key)
      .toList
      .map { case (name, rows) =>
        val cancelled = rows.count(_.cancelled)
        CancellationSummary(
          name,
          rows.size,
          cancelled,
          BigDecimal(cancelled) / rows.size * 100,
          rows.filter(_.cancelled).map(_.revenue).sum
        )
      }
      .sortBy(summary => (-summary.cancellationRate, -summary.lostRevenue, summary.name))

  def productCancellationRates(transactions: List[RetailTransaction]): List[CancellationSummary] =
    summarize(transactions, _.stockCode)

  // Country is the only explicit customer-segment field in this dataset.
  def segmentCancellationRates(transactions: List[RetailTransaction]): List[CancellationSummary] =
    summarize(transactions, _.country)

  def totalLostRevenue(transactions: List[RetailTransaction]): BigDecimal =
    transactions.filter(_.cancelled).map(_.revenue).sum
}

object Main {
  def main(args: Array[String]): Unit = {
    val path = args.headOption.getOrElse("data/ecommerce-data.csv")
    RetailDataLoader.load(path) match {
      case Left(error) => Console.err.println(error)
      case Right(transactions) =>
        println(s"Loaded ${transactions.size} transaction lines from $path")
        printTop("Products with highest cancellation rates", CancellationAnalysis.productCancellationRates(transactions))
        printTop("Customer segments with highest cancellation rates", CancellationAnalysis.segmentCancellationRates(transactions))
        println(f"Potential revenue lost through cancelled transactions: GBP ${CancellationAnalysis.totalLostRevenue(transactions)}%.2f")
    }
  }

  private def printTop(title: String, summaries: List[CancellationSummary]): Unit = {
    println(s"\n$title")
    summaries.take(5).zipWithIndex.foreach { case (summary, index) =>
      println(f"${index + 1}%d. ${summary.name}%-40s ${summary.cancellationRate}%.2f%% cancelled, GBP ${summary.lostRevenue}%.2f lost")
    }
  }
}
