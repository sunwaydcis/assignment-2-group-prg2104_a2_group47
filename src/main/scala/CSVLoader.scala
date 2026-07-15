import com.github.*
import com.github.tototoshi.csv.*

import scala.util.Try
import java.io.InputStreamReader

object CSVLoader:

  def loadCSV(filename: String): Try[List[Retail]] =

    Try:

      val stream = getClass
        .getClassLoader
        .getResourceAsStream(filename)

      val reader = CSVReader.open(
        InputStreamReader(stream)
      )

      val rows = reader.allWithHeaders()

      reader.close()

      rows.flatMap { row =>

        for
          invoice <- row.get("InvoiceNo")
          stock <- row.get("StockCode")
          description <- row.get("Description")
          quantity <- row.get("Quantity").flatMap(_.toIntOption)
          price <- row.get("UnitPrice").flatMap(_.toDoubleOption)
          country <- row.get("Country")

        yield Retail(
          invoice,
          stock,
          stock,
          quantity,
          price,
          country
        )
      }