package paufregi.connectfeed

val renphoLoginJson = """
{
    "login": {
        "id": 2399477596099238310,
        "token": "<redacted>"
    }
}
""".trimIndent()

val renphoTokenTimeJson = """
{
    "issAt": 1796885625000,
    "expAt": 1802069625000,
    "userId": 2399477596099238310
}
""".trimIndent()

val renphoDeviceInfoJson = """
{
    "scale": [
        {
            "userIds": [
                2399804488241175859
            ],
            "count": 119,
            "tableName": "measurements_info_19"
        },
        {
            "userIds": [
                2399477596099238310
            ],
            "count": 1447,
            "tableName": "measurements_info_6"
        },
        {
            "userIds": [
                2399802671486783944
            ],
            "count": 72,
            "tableName": "measurements_info_16"
        },
        {
            "userIds": [
                5521776742351142784
            ],
            "count": 97,
            "tableName": "measurements_info_0"
        }
    ]
}
""".trimIndent()

val renphoMeasurementsPage1Json = """
[
    {
        "id": 2400584193533804617,
        "timeStamp": 1657821966,
        "weight": 77.9,
        "bmi": 24.3,
        "bodyfat": 23.7,
        "visfat": 7.0,
        "water": 55.1,
        "muscle": 49.3,
        "bone": 2.97,
        "bmr": 1653,
        "bodyage": 33
    },
    {
        "id": 2402142557556441187,
        "timeStamp": 1657914851,
        "weight": 77.3,
        "bmi": 24.1,
        "bodyfat": 23.4,
        "visfat": 7.0,
        "water": 55.3,
        "muscle": 49.5,
        "bone": 2.96,
        "bmr": 1648,
        "bodyage": 33
    },
    {
        "id": 2403578997691646048,
        "timeStamp": 1658000470,
        "weight": 77.4,
        "bmi": 24.2,
        "bodyfat": 23.5,
        "visfat": 7.0,
        "water": 55.2,
        "muscle": 49.4,
        "bone": 2.96,
        "bmr": 1648,
        "bodyage": 33
    },
    {
        "id": 2404933113403670842,
        "timeStamp": 1658081181,
        "weight": 77.85,
        "bmi": 24.3,
        "bodyfat": 23.7,
        "visfat": 7.0,
        "water": 55.1,
        "muscle": 49.3,
        "bone": 2.97,
        "bmr": 1653,
        "bodyage": 33
    },
    {
        "id": 2406391526692225211,
        "timeStamp": 1658168110,
        "weight": 77.05,
        "bmi": 24.0,
        "bodyfat": 23.3,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.96,
        "bmr": 1646,
        "bodyage": 33
    },
    {
        "id": 2407833219622764590,
        "timeStamp": 1658254042,
        "weight": 77.25,
        "bmi": 24.1,
        "bodyfat": 23.4,
        "visfat": 7.0,
        "water": 55.3,
        "muscle": 49.5,
        "bone": 2.96,
        "bmr": 1648,
        "bodyage": 33
    },
    {
        "id": 2409281109050261807,
        "timeStamp": 1658340342,
        "weight": 77.05,
        "bmi": 24.0,
        "bodyfat": 23.3,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.96,
        "bmr": 1646,
        "bodyage": 33
    },
    {
        "id": 2410731839447630078,
        "timeStamp": 1658426812,
        "weight": 76.95,
        "bmi": 24.0,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.6,
        "bone": 2.96,
        "bmr": 1646,
        "bodyage": 33
    },
    {
        "id": 2412237528347181141,
        "timeStamp": 1658516558,
        "weight": 76.9,
        "bmi": 24.0,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.95,
        "bmr": 1645,
        "bodyage": 33
    },
    {
        "id": 2413687824483090624,
        "timeStamp": 1658603002,
        "weight": 76.8,
        "bmi": 24.0,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.6,
        "bone": 2.95,
        "bmr": 1644,
        "bodyage": 33
    },
    {
        "id": 2415081548735840436,
        "timeStamp": 1658686077,
        "weight": 76.75,
        "bmi": 24.0,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.7,
        "bone": 2.95,
        "bmr": 1643,
        "bodyage": 33
    },
    {
        "id": 2416530885500207485,
        "timeStamp": 1658772464,
        "weight": 76.4,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 7.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.94,
        "bmr": 1640,
        "bodyage": 32
    },
    {
        "id": 2417978110768054480,
        "timeStamp": 1658858725,
        "weight": 76.6,
        "bmi": 23.9,
        "bodyfat": 23.1,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.7,
        "bone": 2.95,
        "bmr": 1642,
        "bodyage": 32
    },
    {
        "id": 2419427960881676392,
        "timeStamp": 1658945142,
        "weight": 76.9,
        "bmi": 24.0,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.95,
        "bmr": 1645,
        "bodyage": 33
    },
    {
        "id": 2420878236868149523,
        "timeStamp": 1659031585,
        "weight": 77.2,
        "bmi": 24.1,
        "bodyfat": 23.4,
        "visfat": 7.0,
        "water": 55.3,
        "muscle": 49.5,
        "bone": 2.96,
        "bmr": 1647,
        "bodyage": 33
    },
    {
        "id": 2422386982811336960,
        "timeStamp": 1659121513,
        "weight": 76.4,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 7.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.94,
        "bmr": 1640,
        "bodyage": 32
    },
    {
        "id": 2423835235264233646,
        "timeStamp": 1659207835,
        "weight": 76.4,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 7.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.94,
        "bmr": 1640,
        "bodyage": 32
    },
    {
        "id": 2425223747590947156,
        "timeStamp": 1659290597,
        "weight": 76.6,
        "bmi": 23.9,
        "bodyfat": 23.1,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.7,
        "bone": 2.95,
        "bmr": 1642,
        "bodyage": 32
    },
    {
        "id": 2426676554487562534,
        "timeStamp": 1659377193,
        "weight": 76.9,
        "bmi": 24.0,
        "bodyfat": 23.3,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.95,
        "bmr": 1644,
        "bodyage": 33
    },
    {
        "id": 2428125347334586576,
        "timeStamp": 1659463547,
        "weight": 77.3,
        "bmi": 24.1,
        "bodyfat": 23.5,
        "visfat": 7.0,
        "water": 55.3,
        "muscle": 49.5,
        "bone": 2.96,
        "bmr": 1647,
        "bodyage": 33
    },
    {
        "id": 2429577992649834712,
        "timeStamp": 1659550132,
        "weight": 77.15,
        "bmi": 24.1,
        "bodyfat": 23.5,
        "visfat": 7.0,
        "water": 55.3,
        "muscle": 49.5,
        "bone": 2.96,
        "bmr": 1644,
        "bodyage": 34
    },
    {
        "id": 2431030393655263273,
        "timeStamp": 1659636701,
        "weight": 76.6,
        "bmi": 23.9,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.7,
        "bone": 2.95,
        "bmr": 1640,
        "bodyage": 33
    },
    {
        "id": 2432533552198320409,
        "timeStamp": 1659726296,
        "weight": 76.65,
        "bmi": 23.9,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.4,
        "muscle": 49.6,
        "bone": 2.94,
        "bmr": 1641,
        "bodyage": 33
    },
    {
        "id": 2433982275386343506,
        "timeStamp": 1659812647,
        "weight": 76.65,
        "bmi": 23.9,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.6,
        "bone": 2.95,
        "bmr": 1641,
        "bodyage": 33
    },
    {
        "id": 2435371741162242297,
        "timeStamp": 1659895465,
        "weight": 76.15,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1638,
        "bodyage": 33
    },
    {
        "id": 2436823078106300679,
        "timeStamp": 1659981971,
        "weight": 75.85,
        "bmi": 23.7,
        "bodyfat": 22.8,
        "visfat": 6.0,
        "water": 55.8,
        "muscle": 49.9,
        "bone": 2.93,
        "bmr": 1634,
        "bodyage": 33
    },
    {
        "id": 2438271247260319836,
        "timeStamp": 1660068289,
        "weight": 76.15,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1636,
        "bodyage": 33
    },
    {
        "id": 2439720020427669875,
        "timeStamp": 1660154644,
        "weight": 76.1,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.93,
        "bmr": 1637,
        "bodyage": 33
    },
    {
        "id": 2441174350041186638,
        "timeStamp": 1660241329,
        "weight": 76.1,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.93,
        "bmr": 1637,
        "bodyage": 33
    },
    {
        "id": 2442679650447524189,
        "timeStamp": 1660331051,
        "weight": 76.05,
        "bmi": 23.7,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.6,
        "muscle": 49.8,
        "bone": 2.93,
        "bmr": 1636,
        "bodyage": 33
    },
    {
        "id": 2444129502389862456,
        "timeStamp": 1660417469,
        "weight": 76.55,
        "bmi": 23.9,
        "bodyfat": 23.2,
        "visfat": 7.0,
        "water": 55.5,
        "muscle": 49.6,
        "bone": 2.94,
        "bmr": 1639,
        "bodyage": 33
    },
    {
        "id": 2445522091965940089,
        "timeStamp": 1660500474,
        "weight": 76.1,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1637,
        "bodyage": 33
    },
    {
        "id": 2446972369663688709,
        "timeStamp": 1660586917,
        "weight": 75.7,
        "bmi": 23.6,
        "bodyfat": 22.8,
        "visfat": 6.0,
        "water": 55.8,
        "muscle": 49.9,
        "bone": 2.93,
        "bmr": 1632,
        "bodyage": 33
    },
    {
        "id": 2448424265523921271,
        "timeStamp": 1660673456,
        "weight": 75.95,
        "bmi": 23.7,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.93,
        "bmr": 1634,
        "bodyage": 33
    },
    {
        "id": 2449867936454672449,
        "timeStamp": 1660759506,
        "weight": 76.25,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 6.0,
        "water": 55.6,
        "muscle": 49.7,
        "bone": 2.94,
        "bmr": 1638,
        "bodyage": 33
    },
    {
        "id": 2451376337860952349,
        "timeStamp": 1660849416,
        "weight": 76.15,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1638,
        "bodyage": 33
    },
    {
        "id": 2452832210458247383,
        "timeStamp": 1660936190,
        "weight": 76.15,
        "bmi": 23.8,
        "bodyfat": 22.9,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1638,
        "bodyage": 33
    },
    {
        "id": 2454280012442894697,
        "timeStamp": 1661022486,
        "weight": 76.15,
        "bmi": 23.8,
        "bodyfat": 23.0,
        "visfat": 6.0,
        "water": 55.7,
        "muscle": 49.8,
        "bone": 2.94,
        "bmr": 1636,
        "bodyage": 33
    },
    {
        "id": 2455671031973544120,
        "timeStamp": 1661105397,
        "weight": 75.6,
        "bmi": 23.6,
        "bodyfat": 22.7,
        "visfat": 6.0,
        "water": 55.8,
        "muscle": 49.9,
        "bone": 2.92,
        "bmr": 1632,
        "bodyage": 33
    },
    {
        "id": 2457118253399408699,
        "timeStamp": 1661191659,
        "weight": 75.45,
        "bmi": 23.5,
        "bodyfat": 22.6,
        "visfat": 6.0,
        "water": 55.9,
        "muscle": 50.0,
        "bone": 2.92,
        "bmr": 1631,
        "bodyage": 33
    },
    {
        "id": 2458568965090181395,
        "timeStamp": 1661278129,
        "weight": 75.15,
        "bmi": 23.5,
        "bodyfat": 22.5,
        "visfat": 6.0,
        "water": 56.0,
        "muscle": 50.1,
        "bone": 2.92,
        "bmr": 1628,
        "bodyage": 33
    },
    {
        "id": 2460033331236962367,
        "timeStamp": 1661365412,
        "weight": 75.6,
        "bmi": 23.6,
        "bodyfat": 22.7,
        "visfat": 6.0,
        "water": 55.8,
        "muscle": 49.9,
        "bone": 2.92,
        "bmr": 1632,
        "bodyage": 33
    },
    {
        "id": 2461525168313336048,
        "timeStamp": 1661454331,
        "weight": 75.5,
        "bmi": 23.6,
        "bodyfat": 22.7,
        "visfat": 6.0,
        "water": 55.8,
        "muscle": 50.0,
        "bone": 2.92,
        "bmr": 1630,
        "bodyage": 33
    },
    {
        "id": 2462975885322485771,
        "timeStamp": 1661540800,
        "weight": 75.6,
        "bmi": 23.6,
        "bodyfat": 22.7,
        "visfat": 6.0,
        "water": 55.9,
        "muscle": 50.0,
        "bone": 2.93,
        "bmr": 1632,
        "bodyage": 33
    },
    {
        "id": 2464422152443527292,
        "timeStamp": 1661627006,
        "weight": 75.4,
        "bmi": 23.5,
        "bodyfat": 22.6,
        "visfat": 6.0,
        "water": 55.9,
        "muscle": 50.0,
        "bone": 2.92,
        "bmr": 1630,
        "bodyage": 33
    },
    {
        "id": 2465811976614314289,
        "timeStamp": 1661709846,
        "weight": 75.45,
        "bmi": 23.5,
        "bodyfat": 22.6,
        "visfat": 6.0,
        "water": 55.9,
        "muscle": 50.0,
        "bone": 2.92,
        "bmr": 1631,
        "bodyage": 33
    },
    {
        "id": 2467302241665548360,
        "timeStamp": 1661798673,
        "weight": 74.75,
        "bmi": 23.3,
        "bodyfat": 22.2,
        "visfat": 6.0,
        "water": 56.1,
        "muscle": 50.2,
        "bone": 2.91,
        "bmr": 1626,
        "bodyage": 32
    },
    {
        "id": 2468714412937052204,
        "timeStamp": 1661882845,
        "weight": 75.15,
        "bmi": 23.5,
        "bodyfat": 22.4,
        "visfat": 6.0,
        "water": 56.0,
        "muscle": 50.1,
        "bone": 2.92,
        "bmr": 1629,
        "bodyage": 33
    },
    {
        "id": 2512209990333235447,
        "timeStamp": 1664475382,
        "weight": 72.5,
        "bmi": 22.6,
        "bodyfat": 21.1,
        "visfat": 5.0,
        "water": 57.0,
        "muscle": 51.0,
        "bone": 2.86,
        "bmr": 1605,
        "bodyage": 31
    },
    {
        "id": 2513648902775767053,
        "timeStamp": 1664561149,
        "weight": 72.4,
        "bmi": 22.6,
        "bodyfat": 21.0,
        "visfat": 5.0,
        "water": 57.0,
        "muscle": 51.0,
        "bone": 2.86,
        "bmr": 1605,
        "bodyage": 31
    }
]
""".trimIndent()
