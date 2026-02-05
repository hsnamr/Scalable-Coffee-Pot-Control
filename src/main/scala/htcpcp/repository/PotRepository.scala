package htcpcp.repository

import htcpcp.domain.CoffeePot

import scala.collection.concurrent.TrieMap

final class PotRepository:
  private val pots: TrieMap[String, CoffeePot] = TrieMap.empty

  def get(id: String): Option[CoffeePot] = pots.get(id)
  def save(pot: CoffeePot): Unit = pots.update(pot.id, pot)
  def all: List[CoffeePot] = pots.values.toList
