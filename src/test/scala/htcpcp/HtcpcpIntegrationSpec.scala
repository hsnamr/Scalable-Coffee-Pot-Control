package htcpcp

import cats.effect.IO
import htcpcp.domain.*
import htcpcp.repository.PotRepository
import munit.CatsEffectSuite
import org.http4s.*
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.implicits.*
import htcpcp.JsonCodecs.given

/** Integration-style: run the app (routes) and use the same app as "client"
  * to send BREW/GET and verify responses.
  */
class HtcpcpIntegrationSpec extends CatsEffectSuite:

  test("BREW /pot-1 with message/coffeepot body start then GET returns brewing state") {
    val repo = new PotRepository
    val app = new HtcpcpRoutes(repo).routes.orNotFound

    val brewReq = Request[IO](method = HtcpcpMethods.BREW, uri = uri"/pot-1")
      .withEntity("start")
      .putHeaders(Header.Raw(ci"Content-Type", "message/coffeepot"))

    for
      brewResp <- app.run(brewReq)
      _        <- IO(assertEquals(brewResp.status.code, 202))
      getReq   <- IO(Request[IO](method = Method.GET, uri = uri"/pot-1"))
      getResp  <- app.run(getReq)
      _        <- IO(assertEquals(getResp.status.code, 200))
      pot      <- getResp.as[CoffeePot]
      _        <- IO(assertEquals(pot.id, "pot-1"))
      _        <- IO(assertEquals(pot.state, Brewing))
      _        <- IO(assert(pot.lastBrew.isDefined))
    yield ()
  }

  test("BREW with JSON body then GET returns pot with lastBrew") {
    val repo = new PotRepository
    val app = new HtcpcpRoutes(repo).routes.orNotFound

    val brewReq = Request[IO](method = HtcpcpMethods.BREW, uri = uri"/pot-json")
      .withEntity(BrewRequest(Coffee, Strong, List(Additive("cream"))))
      .putHeaders(Header.Raw(ci"Content-Type", "application/json"))

    for
      brewResp <- app.run(brewReq)
      _        <- IO(assertEquals(brewResp.status.code, 202))
      getResp  <- app.run(Request[IO](method = Method.GET, uri = uri"/pot-json"))
      pot      <- getResp.as[CoffeePot]
      _        <- IO(assertEquals(pot.lastBrew.get.strength, Strong))
      _        <- IO(assertEquals(pot.lastBrew.get.additives.map(_.name), List("cream")))
    yield ()
  }
