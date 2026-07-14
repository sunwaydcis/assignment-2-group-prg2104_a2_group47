ThisBuild / scalaVersion := "3.3.8"

lazy val root = project
  .in(file("."))
  .settings(
    name := "UKOnlineRetailAnalysis",

    libraryDependencies +=
      "com.github.tototoshi" %% "scala-csv" % "2.0.0"
  )
