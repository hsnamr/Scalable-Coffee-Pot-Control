package htcpcp

import org.http4s.Method

object HtcpcpMethods:
  val BREW: Method = Method.fromString("BREW").toOption.get
  val WHEN: Method = Method.fromString("WHEN").toOption.get
  val PROPFIND: Method = Method.fromString("PROPFIND").toOption.get
