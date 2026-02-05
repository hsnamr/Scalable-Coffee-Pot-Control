package htcpcp

import cats.effect.IO
import cats.syntax.all._
import org.http4s.{Response, Status}

object HtcpcpResponses:
  def notAcceptable(msg: String): IO[Response[IO]] =
    Response[IO](Status.NotAcceptable).withEntity(msg).pure[IO]

  def teapot(msg: String = "I'm a teapot"): IO[Response[IO]] =
    Response[IO](Status.ImATeapot).withEntity(msg).pure[IO]

  def badRequest(msg: String): IO[Response[IO]] =
    Response[IO](Status.BadRequest).withEntity(msg).pure[IO]

  def notFound(msg: String = "No such pot"): IO[Response[IO]] =
    Response[IO](Status.NotFound).withEntity(msg).pure[IO]

  def internalError(msg: String): IO[Response[IO]] =
    Response[IO](Status.InternalServerError).withEntity(msg).pure[IO]

  def ok(body: String): IO[Response[IO]] =
    Response[IO](Status.Ok).withEntity(body).pure[IO]

  def accepted(body: String): IO[Response[IO]] =
    Response[IO](Status.Accepted).withEntity(body).pure[IO]
