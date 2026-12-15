package paufregi.connectfeed.presentation.ui.icons.renpho

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import paufregi.connectfeed.presentation.ui.icons.RenphoIcons

val RenphoIcons.Logo: ImageVector
    get() = image ?: ImageVector.Builder(
            name = "Renpho",
            defaultWidth = 48.dp,
            defaultHeight = 48.dp,
            viewportWidth = 40f,
            viewportHeight = 40f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF5664D7)),
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.25f, 13.5f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0f, 6.5f)
                horizontalLineToRelative(11.653f)
                lineTo(7.952f, 33.95f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0f, 4.598f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 4.597f, 0f)
                lineToRelative(13.952f, -13.951f)
                verticalLineToRelative(11.652f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 6.5f, 0f)
                verticalLineToRelative(-19.5f)
                arcToRelative(3.2f, 3.2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -0.115f, -0.833f)
                curveToRelative(-0.077f, -0.286f, -0.179f, -0.532f, -0.33f, -0.795f)
                reflectiveCurveToRelative(-0.317f, -0.478f, -0.507f, -0.67f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2.298f, -0.952f)
                close()
                moveTo(10.25f, 0.5f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0f, 6.5f)
                horizontalLineToRelative(19.5f)
                arcToRelative(3.25f, 3.25f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0f, -6.5f)
                close()
            }
        }.build().also { image = it }

private var image: ImageVector? = null
