package htcpcp

import cats.effect.IO
import cats.syntax.all._
import htcpcp.domain.*
import htcpcp.repository.PotRepository
import org.http4s.*
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

class HtcpcpRoutes(repo: PotRepository):
  import HtcpcpMethods.*
  import HtcpcpResponses.*
  import JsonCodecs.given

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case req @ BREW -> Root / potId =>
      handleBrew(req, potId)

    case GET -> Root =>
      handleListPots()

    case GET -> Root / "pots" =>
      handleListPots()

    case GET -> Root / potId =>
      handleGet(potId)

    case req @ PROPFIND -> Root / potId =>
      handlePropfind(potId)

    case req @ WHEN -> Root / potId =>
      handleWhen(req, potId)

    case HEAD -> Root / potId =>
      repo.get(potId).fold(NotFound())(_ => Ok())

    case OPTIONS -> Root / potId =>
      Ok().map(_.putHeaders(Header.Raw(ci"Allow", "BREW, GET, PROPFIND, WHEN, HEAD, OPTIONS")))
  }

  private def handleBrew(req: Request[IO], potId: String): IO[Response[IO]] =
    val pot = repo.get(potId).getOrElse(CoffeePot(potId, Idle, None))
    BrewRequestParser.parseBrewRequest(req).flatMap {
      case Left(err) =>
        badRequest(err)
      case Right(brewReq) =>
        if pot.id.startsWith("teapot") && brewReq.beverage == Coffee then
          teapot()
        else
          val updated = pot.copy(state = Brewing, lastBrew = Some(brewReq))
          repo.save(updated)
          accepted(s"Brewing on pot $potId")
    }

  private def handleGet(potId: String): IO[Response[IO]] =
    repo.get(potId) match
      case None =>
        notFound()
      case Some(pot) =>
        Ok(pot)

  private def handleListPots(): IO[Response[IO]] =
    Ok(repo.all)

  private def handlePropfind(potId: String): IO[Response[IO]] =
    val methods = List("BREW", "GET", "PROPFIND", "WHEN", "HEAD", "OPTIONS")
    val body =
      s"Pot: $potId\nSupported-Methods: ${methods.mkString(", ")}\nContent-Types: message/coffeepot, application/coffee-pot-command, application/json"
    ok(body)

  private def handleWhen(req: Request[IO], potId: String): IO[Response[IO]] =
    req.as[String].attempt.flatMap {
      case Right(schedule) =>
        accepted(s"Scheduled brew on pot $potId")
      case Left(_) =>
        accepted(s"Scheduled brew on pot $potId")
    }
