ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.7.4"

lazy val root = (project in file("."))
  .settings(
    name := "decline-example"
  )

libraryDependencies += "com.monovore" %% "decline" % "2.5.0"

libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test

libraryDependencies += "org.scalacheck" %% "scalacheck" % "1.19.0" % "test"
