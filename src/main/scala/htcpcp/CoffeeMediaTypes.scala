package htcpcp

import org.http4s.MediaType

object CoffeeMediaTypes:
  val applicationCoffeePotCommand: MediaType =
    MediaType.unsafeParse("application/coffee-pot-command")
  val messageCoffeepot: MediaType =
    MediaType.unsafeParse("message/coffeepot")
