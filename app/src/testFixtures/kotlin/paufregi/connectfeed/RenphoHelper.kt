package paufregi.connectfeed

import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.api.renpho.utils.RenphoCrypto
import kotlin.time.Duration.Companion.days

val renphoUser = UserDto(1, "Paul", "ACCESS_TOKEN", "https://example.com/avatar.png")
val secret = "ePQg2N1g5DGjbRr4"
private val renphoCrypto = RenphoCrypto(secret)


val renphoLoginJson = """
{
    "login": {
        "id": ${renphoUser.id},
        "email": "paul@example.com",
        "encryptedPassword": "",
        "supplyerId": "0",
        "token": "${renphoUser.token}",
        "isPushData": "0",
        "isPushEmailMessage": "0",
        "isPushFriendMessage": "0",
        "accountName": "${renphoUser.name}",
        "roleType": 0,
        "gender": 1,
        "height": 179.0,
        "heightUnit": 0,
        "birthday": "1987-01-01",
        "waistline": 0,
        "hip": 0,
        "avatar": "${renphoUser.avatar}",
        "personType": 1,
        "categoryType": 0,
        "weightUnit": 1,
        "currentGoalWeight": 0.0,
        "weightGoalUnit": 1,
        "weightGoal": 80.0,
        "weightGoalDate": null,
        "deletedAt": null,
        "rememberCreatedAt": null,
        "createdAt": "2022-01-01 00:00:00",
        "updatedAt": "2026-01-01 00:00:00",
        "locale": "en",
        "facebookAccount": null,
        "twitterAccount": null,
        "lineAccount": null,
        "debugFlag": 0,
        "weight": 74.5,
        "resistance": 0,
        "secResistance": 0,
        "platform": "android",
        "appId": "Renpho",
        "appRevision": "6.6.0-ConnectFeed",
        "cellphoneType": "ANDROID_DEVICE",
        "systemType": "16",
        "sportGoal": 0,
        "sleepGoal": 0,
        "areaCode": "NZ",
        "testFlag": 0,
        "userCode": null,
        "agreeFlag": 1,
        "bodyfatGoal": 20.0,
        "initialWeight": 77.3,
        "initialBodyfat": 23.8,
        "reachGoalWeightFlag": 0,
        "reachGoalBodyfatFlag": 1,
        "clientIp": "0.0.0.0",
        "extraField": "{\"stature\":0.0,\"sell_flag\":0,\"custom\":\"\",\"set_goal_at\":1658000357}",
        "timeStamp": 1677603916,
        "phone": null,
        "firstName": null,
        "lastName": null,
        "method": 2,
        "measureLastTime": "",
        "measureLastWeight": "",
        "timeZone": null,
        "userUuid": null,
        "revise": 0,
        "language": null,
        "area": null,
        "dailyExercise": 4,
        "mileageUnit": null,
        "migrateTag": 1,
        "issAt": null,
        "expAt": null,
        "registerAppVersion": null,
        "needSetPassword": null,
        "thirdPartUser": null,
        "calmDown": false,
        "firstLogin": null,
        "emailValid": true
    },
    "bindingList": {
        "bluetooth": [
            {
                "deviceType": "00008",
                "deviceName": "Radio Scale",
                "deviceNumber": "0000800008DEVICE000001",
                "mac": "00:00:00:00:00:00",
                "deviceModel": "ES-26M-B(V1)",
                "firmwareVersion": "0",
                "deviceInfoId": "1000000000000000000",
                "uuid": "",
                "deviceNickName": null,
                "style": null,
                "bindingTimestamp": 1677619816,
                "protocolVersion": null
            }
        ],
        "wifi": []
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
    "userId": ${renphoUser.id},
    "token": "${renphoUser.token}"
}
""".trimIndent()

val renphoEncryptedTokenTimeJson = """
{
    "code":101,
    "msg": "success",
    "data":"${renphoCrypto.encrypt(renphoTokenTimeJson.toByteArray())}"
}
""".trimIndent()

val renphoDeviceInfo = """
{
    "staticGoalTotal": 1,
    "thirdData": 0,
    "activityTotalTotal": 0,
    "sportDataCount": 0,
    "rope": 0,
    "scale": [
        {
            "userIds": [
                1
            ],
            "count": 119,
            "tableName": "measurements_info_1"
        },
        {
            "userIds": [
                2
            ],
            "count": 1453,
            "tableName": "measurements_info_2"
        },
        {
            "userIds": [
                3
            ],
            "count": 72,
            "tableName": "measurements_info_3"
        },
    ],
    "scaleGoalV2": 6,
    "girthGoal": 0,
    "scaleGoal": 5,
    "treadmillFat": 0,
    "girth": 0,
    "stepCount": 0,
    "treadmill": {
        "total": 0,
        "hasMileageUnitSet": false,
        "userUnit": {
            "mileageUnit": 1
        }
    }
}
""".trimIndent()

val renphoEncryptedDeviceInfo = """
{
    "code":101,
    "msg": "success",
    "data":"${renphoCrypto.encrypt(renphoDeviceInfo.toByteArray())}"
}
""".trimIndent()

val renphoFamilyMembers = """
[
    {
        "id": 2,
        "email": null,
        "encryptedPassword": null,
        "supplyerId": "0",
        "token": "",
        "isPushData": "0",
        "isPushEmailMessage": "0",
        "isPushFriendMessage": "0",
        "accountName": "Family Member 1",
        "roleType": 0,
        "gender": 0,
        "height": 160.0,
        "heightUnit": 0,
        "birthday": "1990-01-01",
        "waistline": 0,
        "hip": 0,
        "avatar": null,
        "personType": 0,
        "categoryType": 0,
        "weightUnit": 1,
        "currentGoalWeight": 0.0,
        "weightGoalUnit": 1,
        "weightGoal": 0.0,
        "weightGoalDate": null,
        "deletedAt": null,
        "rememberCreatedAt": null,
        "createdAt": "2022-01-01 00:00:00",
        "updatedAt": "2022-01-01 00:00:00",
        "locale": "en",
        "facebookAccount": null,
        "twitterAccount": null,
        "lineAccount": null,
        "debugFlag": 0,
        "weight": 0.0,
        "resistance": 0,
        "secResistance": 0,
        "platform": null,
        "appId": "Renpho",
        "appRevision": null,
        "cellphoneType": null,
        "systemType": null,
        "sportGoal": 0,
        "sleepGoal": 0,
        "areaCode": null,
        "testFlag": 0,
        "userCode": null,
        "agreeFlag": 0,
        "bodyfatGoal": 0.0,
        "initialWeight": 0.0,
        "initialBodyfat": 0.0,
        "reachGoalWeightFlag": 0,
        "reachGoalBodyfatFlag": 0,
        "clientIp": null,
        "extraField": "{\"stature\":0.0}",
        "timeStamp": null,
        "phone": null,
        "firstName": null,
        "lastName": null,
        "method": 2,
        "measureLastTime": "2024-01-01 00:00:00",
        "measureLastWeight": "60.0",
        "timeZone": null,
        "userUuid": null,
        "revise": -1,
        "language": null,
        "area": null,
        "dailyExercise": null,
        "mileageUnit": null,
        "migrateTag": null,
        "issAt": null,
        "expAt": null,
        "registerAppVersion": null,
        "needSetPassword": null,
        "thirdPartUser": null,
        "calmDown": null,
        "firstLogin": null,
        "emailValid": null
    },
    {
        "id": 3,
        "email": null,
        "encryptedPassword": null,
        "supplyerId": "0",
        "token": "",
        "isPushData": "0",
        "isPushEmailMessage": "0",
        "isPushFriendMessage": "0",
        "accountName": "Family Member 2",
        "roleType": 0,
        "gender": 0,
        "height": 0.0,
        "heightUnit": 0,
        "birthday": "2020-01-01",
        "waistline": 0,
        "hip": 0,
        "avatar": null,
        "personType": 0,
        "categoryType": 1,
        "weightUnit": 1,
        "currentGoalWeight": 0.0,
        "weightGoalUnit": 1,
        "weightGoal": 0.0,
        "weightGoalDate": null,
        "deletedAt": null,
        "rememberCreatedAt": null,
        "createdAt": "2022-01-01 00:00:00",
        "updatedAt": "2022-01-01 00:00:00",
        "locale": "en",
        "facebookAccount": null,
        "twitterAccount": null,
        "lineAccount": null,
        "debugFlag": 0,
        "weight": 0.0,
        "resistance": 0,
        "secResistance": 0,
        "platform": null,
        "appId": "Renpho",
        "appRevision": null,
        "cellphoneType": null,
        "systemType": null,
        "sportGoal": 0,
        "sleepGoal": 0,
        "areaCode": null,
        "testFlag": 0,
        "userCode": null,
        "agreeFlag": 0,
        "bodyfatGoal": 0.0,
        "initialWeight": 0.0,
        "initialBodyfat": 0.0,
        "reachGoalWeightFlag": 0,
        "reachGoalBodyfatFlag": 0,
        "clientIp": null,
        "extraField": "{\"weighing_mode\":0}",
        "timeStamp": null,
        "phone": null,
        "firstName": null,
        "lastName": null,
        "method": 2,
        "measureLastTime": "2024-01-01 00:01:00",
        "measureLastWeight": "20.0",
        "timeZone": null,
        "userUuid": null,
        "revise": -1,
        "language": null,
        "area": null,
        "dailyExercise": null,
        "mileageUnit": null,
        "migrateTag": null,
        "issAt": null,
        "expAt": null,
        "registerAppVersion": null,
        "needSetPassword": null,
        "thirdPartUser": null,
        "calmDown": null,
        "firstLogin": null,
        "emailValid": null
    }
]
""".trimIndent()

val renphoEncryptedFamilyMembers = """
{
    "code":101,
    "msg": "success",
    "data":"${renphoCrypto.encrypt(renphoFamilyMembers.toByteArray())}"
}
""".trimIndent()

const val renphoPort = 8086