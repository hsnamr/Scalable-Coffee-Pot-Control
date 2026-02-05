package htcpcp

import htcpcp.domain.*
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.*

object JsonCodecs:
  implicit val additiveDecoder: Decoder[Additive] = deriveDecoder[Additive]
  implicit val additiveEncoder: Encoder[Additive] = deriveEncoder[Additive]

  implicit val beverageDecoder: Decoder[Beverage] = Decoder.decodeString.emap {
    case "coffee" => Right(Coffee)
    case "tea"    => Right(Tea)
    case s        => Left(s"Unknown beverage: $s")
  }
  implicit val beverageEncoder: Encoder[Beverage] = Encoder.encodeString.contramap {
    case Coffee => "coffee"
    case Tea    => "tea"
  }

  implicit val strengthDecoder: Decoder[CoffeeStrength] = Decoder.decodeString.emap {
    case "weak"   => Right(Weak)
    case "normal" => Right(Normal)
    case "strong" => Right(Strong)
    case s        => Left(s"Unknown strength: $s")
  }
  implicit val strengthEncoder: Encoder[CoffeeStrength] = Encoder.encodeString.contramap {
    case Weak   => "weak"
    case Normal => "normal"
    case Strong => "strong"
  }

  implicit val brewRequestDecoder: Decoder[BrewRequest] = deriveDecoder[BrewRequest]
  implicit val brewRequestEncoder: Encoder[BrewRequest] = deriveEncoder[BrewRequest]

  implicit val potStateDecoder: Decoder[PotState] = Decoder.decodeString.emap {
    case "idle"     => Right(Idle)
    case "brewing"  => Right(Brewing)
    case "finished" => Right(Finished)
    case "error"    => Right(ErrorState)
    case s          => Left(s"Unknown state: $s")
  }
  implicit val potStateEncoder: Encoder[PotState] = Encoder.encodeString.contramap {
    case Idle      => "idle"
    case Brewing   => "brewing"
    case Finished  => "finished"
    case ErrorState => "error"
  }

  implicit val coffeePotDecoder: Decoder[CoffeePot] = deriveDecoder[CoffeePot]
  implicit val coffeePotEncoder: Encoder[CoffeePot] = deriveEncoder[CoffeePot]
