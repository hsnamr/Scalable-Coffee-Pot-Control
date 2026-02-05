package htcpcp.domain

sealed trait Beverage
case object Coffee extends Beverage
case object Tea extends Beverage

sealed trait CoffeeStrength
case object Weak extends CoffeeStrength
case object Normal extends CoffeeStrength
case object Strong extends CoffeeStrength

final case class Additive(name: String)

final case class BrewRequest(
    beverage: Beverage,
    strength: CoffeeStrength,
    additives: List[Additive]
)

sealed trait PotState
case object Idle extends PotState
case object Brewing extends PotState
case object Finished extends PotState
case object ErrorState extends PotState

final case class CoffeePot(
    id: String,
    state: PotState,
    lastBrew: Option[BrewRequest]
)
