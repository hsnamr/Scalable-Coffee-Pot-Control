val scala3Version = "3.3.3"

lazy val root = project
  .in(file("."))
  .settings(
    name := "scalable-coffee-pot-control",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scala3Version,
    Compile / run / mainClass := Some("htcpcp.HtcpcpServer"),
    libraryDependencies ++= Seq(
      "com.comcast" %% "ip4s-core" % "3.4.0",
      "org.http4s" %% "http4s-ember-server" % "0.23.27",
      "org.http4s" %% "http4s-ember-client" % "0.23.27",
      "org.http4s" %% "http4s-circe" % "0.23.27",
      "org.http4s" %% "http4s-dsl" % "0.23.27",
      "io.circe" %% "circe-core" % "0.14.7",
      "io.circe" %% "circe-generic" % "0.14.7",
      "org.typelevel" %% "cats-effect" % "3.5.4",
      "org.typelevel" %% "munit-cats-effect-3" % "2.0.0" % Test,
      "org.scalameta" %% "munit" % "1.0.0" % Test,
      "org.scalameta" %% "munit-scalacheck" % "1.0.0" % Test
    )
  )
