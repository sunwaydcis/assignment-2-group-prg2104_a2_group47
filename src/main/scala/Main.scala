import scala.util.{Success, Failure}


object Main:

  def main(args: Array[String]): Unit =


    CSVLoader.loadCSV("data.csv") match

      case Success(data) =>

        println("===== Q1 Top 5 Countries by Revenue =====")

        question1(data)


        println("\n===== Q2 Total Quantity Sold Per Country =====")

        question2(data)


        println("\n===== Q3 High Performing Countries =====")

        question3(data)



      case Failure(error) =>

        println(
          s"Failed loading CSV: ${error.getMessage}"
        )




  // Question 1

  def question1(data: List[Retail]): Unit =


    val topCountries = data

      .groupBy(_.country)

      .map { case (country, items) =>

        CountryRevenue(
          country,
          items
            .map(x => x.quantity * x.unitPrice)
            .sum
        )

      }

      .toList

      .sortBy(-_.revenue)

      .take(5)



    topCountries.zipWithIndex.foreach {

      case (result, index) =>

        println(
          s"${index + 1}. ${result.country}: ${result.revenue}"
        )

    }



  // Question 2


  def question2(data: List[Retail]): Unit =


    val quantityByCountry = data

      .groupBy(_.country)

      .map { case (country, items) =>

        val totalQuantity =
          items
            .map(_.quantity)
            .sum


        (country, totalQuantity)

      }

      .toList

      .sortBy(-_._2)



    quantityByCountry.take(10)
      .foreach {

        case (country, quantity) =>

          println(
            s"$country : $quantity"
          )

      }




  // Question 3

  def question3(data: List[Retail]): Unit =


    val averageRevenue = data

      .map(x => x.quantity * x.unitPrice)

      .sum / data.size



    val result = data

      .groupBy(_.country)

      .map { case (country, items) =>


        val orders =
          items
            .map(_.invoiceNo)
            .distinct
            .size


        val revenue =
          items
            .map(x => x.quantity * x.unitPrice)
            .sum


        val avgRevenue =
          revenue / orders


        (country, orders, avgRevenue)


      }


      .filter {

        case (_, orders, avgRevenue) =>

          orders > 1000 &&
            avgRevenue > averageRevenue

      }


      .toList


      .sortBy(-_._3)



    result.foreach {

      case (country, orders, avgRevenue) =>

        println(
          s"$country | Orders: $orders | Avg Revenue: $avgRevenue"
        )

    }
