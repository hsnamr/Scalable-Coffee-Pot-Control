package htcpcp

import cats.effect.{IO, IOApp}
import com.comcast.ip4s.*
import htcpcp.repository.PotRepository
import org.http4s.ember.server.EmberServerBuilder

object HtcpcpServer extends IOApp.Simple:

  def run: IO[Unit] =
    val repo = new PotRepository
    val routes = new HtcpcpRoutes(repo).routes

    EmberServerBuilder
      .default[IO]
      .withHost(host"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(routes.orNotFound)
      .build
      .useForever
