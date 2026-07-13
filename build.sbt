ThisBuild / scalaVersion := "3.3.7"

Compile / scalacOptions ++= Seq("-Wunused:all")

libraryDependencies += "com.github.tototoshi" %% "scala-csv" % "2.0.0"

Compile / run / fork := true
