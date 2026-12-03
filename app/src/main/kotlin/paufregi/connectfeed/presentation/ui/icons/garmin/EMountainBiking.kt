package paufregi.connectfeed.presentation.ui.icons.garmin

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import paufregi.connectfeed.presentation.ui.icons.ConnectIcons

val ConnectIcons.EBikingMountain: ImageVector
    get() = image ?: ImageVector.Builder(
        name = "Connect.EBikingMountain",
        defaultWidth = 522.dp,
        defaultHeight = 512.dp,
        viewportWidth = 522f,
        viewportHeight = 512f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(446f, 391f)
            lineToRelative(-90f, 22f)
            lineToRelative(-45f, -11f)
            lineToRelative(-34f, 34f)
            lineToRelative(-33f, -12f)
            lineToRelative(-57f, 45f)
            horizontalLineToRelative(292f)
            verticalLineToRelative(-45f)
            close()
            moveTo(304f, 340f)
            quadToRelative(15f, 22f, 40f, 32.5f)
            reflectiveQuadToRelative(51.5f, 5.5f)
            reflectiveQuadToRelative(46f, -24.5f)
            reflectiveQuadToRelative(25f, -46f)
            reflectiveQuadToRelative(-5f, -52f)
            reflectiveQuadToRelative(-33.5f, -40.5f)
            quadToRelative(-26f, -18f, -58.5f, -14.5f)
            reflectiveQuadToRelative(-55f, 26f)
            reflectiveQuadToRelative(-25.5f, 54.5f)
            reflectiveQuadToRelative(15f, 59f)
            close()
            moveTo(378f, 222f)
            quadToRelative(20f, 0f, 37.5f, 11.5f)
            reflectiveQuadToRelative(25f, 30.5f)
            reflectiveQuadToRelative(3.5f, 39f)
            reflectiveQuadToRelative(-18f, 34.5f)
            reflectiveQuadToRelative(-34.5f, 18.5f)
            reflectiveQuadToRelative(-39f, -4f)
            reflectiveQuadToRelative(-30f, -25f)
            reflectiveQuadToRelative(-11.5f, -37f)
            quadToRelative(0f, -28f, 20f, -48f)
            reflectiveQuadToRelative(47f, -20f)
            close()
            moveTo(217f, 307f)
            quadToRelative(-15f, -22f, -40.5f, -32.5f)
            reflectiveQuadToRelative(-52f, -5.5f)
            reflectiveQuadToRelative(-45f, 24.5f)
            reflectiveQuadToRelative(-24.5f, 46f)
            reflectiveQuadToRelative(4.5f, 51.5f)
            reflectiveQuadToRelative(33.5f, 40.5f)
            reflectiveQuadToRelative(49f, 15.5f)
            quadToRelative(38f, 0f, 64f, -26f)
            quadToRelative(22f, -23f, 25.5f, -55f)
            reflectiveQuadToRelative(-14.5f, -59f)
            close()
            moveTo(142f, 424f)
            quadToRelative(-27f, 0f, -47f, -19.5f)
            reflectiveQuadToRelative(-20f, -47.5f)
            reflectiveQuadToRelative(20f, -47.5f)
            reflectiveQuadToRelative(47f, -19.5f)
            lineToRelative(-44f, 78f)
            horizontalLineToRelative(44f)
            verticalLineToRelative(56f)
            close()
            moveTo(142f, 424f)
            lineToRelative(45f, -78f)
            horizontalLineToRelative(-45f)
            verticalLineToRelative(-56f)
            quadToRelative(28f, 0f, 48f, 19.5f)
            reflectiveQuadToRelative(20f, 47.5f)
            reflectiveQuadToRelative(-20f, 47.5f)
            reflectiveQuadToRelative(-48f, 19.5f)
            close()
            moveTo(139f, 236f)
            lineToRelative(87f, 27f)
            lineToRelative(34f, 94f)
            lineToRelative(12f, -11f)
            lineToRelative(-12f, -105f)
            lineToRelative(-58f, -24f)
            lineToRelative(19f, -51f)
            lineToRelative(56f, 23f)
            lineToRelative(68f, -34f)
            lineToRelative(-12f, -11f)
            lineToRelative(-56f, 14f)
            lineToRelative(-56f, -37f)
            horizontalLineToRelative(-45f)
            lineToRelative(-44f, 98f)
            quadToRelative(-2f, 5f, 0f, 10f)
            reflectiveQuadToRelative(7f, 7f)
            close()
            moveTo(232f, 110f)
            quadToRelative(10f, 0f, 19f, -6f)
            reflectiveQuadToRelative(12.5f, -15f)
            reflectiveQuadToRelative(1.5f, -19f)
            reflectiveQuadToRelative(-9f, -17.5f)
            reflectiveQuadToRelative(-17f, -9.5f)
            reflectiveQuadToRelative(-19.5f, 2f)
            reflectiveQuadToRelative(-15f, 12.5f)
            reflectiveQuadToRelative(-5.5f, 18.5f)
            quadToRelative(0f, 14f, 10f, 24f)
            reflectiveQuadToRelative(23f, 10f)
            close()
        }
    }.build().also { image = it }

private var image: ImageVector? = null
