package htcpcp

import cats.effect.IO
import htcpcp.domain.*
import htcpcp.repository.PotRepository
import munit.CatsEffectSuite
import org.http4s.*
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.implicits.*
import htcpcp.JsonCodecs.given

class HtcpcpRoutesSpec extends CatsEffectSuite:

  val repo = new PotRepository
  val routes = new HtcpcpRoutes(repo).routes.orNotFound

  test("BREW with valid message/coffeepot body returns 202 and state becomes Brewing") {
    val req = Request[IO](method = HtcpcpMethods.BREW, uri = uri"/pot-1")
      .withEntity("start")
      .putHeaders(Header.Raw(ci"Content-Type", "message/coffeepot"))

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 202))
      pot  <- IO(repo.get("pot-1"))
      _    <- IO(assert(pot.isDefined))
      _    <- IO(assertEquals(pot.get.state, Brewing))
      _    <- IO(assert(pot.get.lastBrew.isDefined))
    yield ()
  }

  test("BREW coffee on teapot returns 418 I'm a teapot") {
    val req = Request[IO](method = HtcpcpMethods.BREW, uri = uri"/teapot-1")
      .withEntity("start")
      .putHeaders(Header.Raw(ci"Content-Type", "message/coffeepot"))

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 418))
      body <- resp.as[String]
      _    <- IO(assert(body.contains("teapot")))
    yield ()
  }

  test("GET unknown pot returns 404") {
    val req = Request[IO](method = Method.GET, uri = uri"/pot-nonexistent")

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 404))
    yield ()
  }

  test("GET existing pot returns 200 and pot JSON") {
    repo.save(CoffeePot("pot-2", Idle, None))
    val req = Request[IO](method = Method.GET, uri = uri"/pot-2")

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 200))
      pot  <- resp.as[CoffeePot]
      _    <- IO(assertEquals(pot.id, "pot-2"))
      _    <- IO(assertEquals(pot.state, Idle))
    yield ()
  }

  test("PROPFIND returns expected methods and 200") {
    val req = Request[IO](method = HtcpcpMethods.PROPFIND, uri = uri"/pot-1")

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 200))
      body <- resp.as[String]
      _    <- IO(assert(body.contains("BREW")))
      _    <- IO(assert(body.contains("GET")))
      _    <- IO(assert(body.contains("PROPFIND")))
      _    <- IO(assert(body.contains("WHEN")))
    yield ()
  }

  test("WHEN returns 202 Accepted") {
    val req = Request[IO](method = HtcpcpMethods.WHEN, uri = uri"/pot-1")

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 202))
    yield ()
  }

  test("GET / returns list of pots") {
    val req = Request[IO](method = Method.GET, uri = uri"/")

    for
      resp <- routes.run(req)
      _    <- IO(assertEquals(resp.status.code, 200))
      list <- resp.as[List[CoffeePot]]
      _    <- IO(assert(list.nonEmpty))
    yield ()
  }
