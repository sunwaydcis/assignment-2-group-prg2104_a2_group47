case class Retail(
                   invoiceNo: String,
                   stockCode: String,
                   description: String,
                   quantity: Int,
                   unitPrice: Double,
                   country: String
                 )

case class CountryRevenue(
                           country: String,
                           revenue: Double
                         )