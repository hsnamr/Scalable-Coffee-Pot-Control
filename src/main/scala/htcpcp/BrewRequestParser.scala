package htcpcp

import cats.effect.IO
import htcpcp.domain.*
import org.http4s.{MediaType, Request}
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.headers.`Content-Type`

object BrewRequestParser:
  import JsonCodecs.given

  /** Parse BREW body: message/coffeepot "start" → defaults, or JSON → BrewRequest. */
  def parseBrewRequest(req: Request[IO]): IO[Either[String, BrewRequest]] =
    req.contentType match
      case Some(ct) if ct.mediaType == CoffeeMediaTypes.messageCoffeepot =>
        req.as[String].map { body =>
          val trimmed = body.trim.toLowerCase
          if trimmed == "start" then
            Right(BrewRequest(Coffee, Normal, Nil))
          else
            Left(s"Unknown message/coffeepot command: $body")
        }
      case Some(ct) if ct.mediaType == CoffeeMediaTypes.applicationCoffeePotCommand =>
        req.as[String].map { body =>
          val trimmed = body.trim.toLowerCase
          if trimmed == "start" then Right(BrewRequest(Coffee, Normal, Nil))
          else Left(s"Unknown coffee-pot-command: $body")
        }
      case Some(ct) if ct.mediaType == MediaType.application.json =>
        req.as[BrewRequest].attempt.map {
          case Right(br) => Right(br)
          case Left(e)   => Left(s"Invalid JSON: ${e.getMessage}")
        }
      case _ =>
        req.as[String].attempt.flatMap {
          case Right("start") | Right("") => IO.pure(Right(BrewRequest(Coffee, Normal, Nil)))
          case Right(s)                  => IO.pure(Left(s"Unsupported body: $s"))
          case Left(_)                   => IO.pure(Right(BrewRequest(Coffee, Normal, Nil)))
        }
