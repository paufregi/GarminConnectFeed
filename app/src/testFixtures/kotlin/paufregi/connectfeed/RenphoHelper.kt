package paufregi.connectfeed

import paufregi.connectfeed.data.api.renpho.utils.RenphoCrypto
import kotlin.time.Duration.Companion.days

val secret = "ePQg2N1g5DGjbRr4"
private val renphoCrypto = RenphoCrypto(secret)

val renphoLoginJson = """
{
    "login": {
        "id": 1,
        "token": "ACCESS_TOKEN"
    }
}
""".trimIndent()

val renphoEncryptedLoginJson = """
{
    "code":101,
    "msg": "success",
    "data":"${renphoCrypto.encrypt(renphoLoginJson.toByteArray())}"
}
""".trimIndent()

val renphoTokenTimeJson = """
{
    "issAt": ${today.minus(1.days).toEpochMilliseconds()},
    "expAt": ${today.toEpochMilliseconds()},
    "userId": 1,
    "token": "ACCESS_TOKEN"
}
""".trimIndent()

val renphoEncryptedTokenTimeJson = """
{
    "code":101,
    "msg": "success",
    "data":"${renphoCrypto.encrypt(renphoTokenTimeJson.toByteArray())}"
}
""".trimIndent()