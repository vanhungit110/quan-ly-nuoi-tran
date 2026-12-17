package com.nongnghiepviet.tranviet.presentation.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom 24x24dp Material-style rounded vector icon depicting a coiled python
 * (replaces generic paw-print Icons.Rounded.Pets).
 */
val PythonIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PythonIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Sinuous coiled python body
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(10.2f, 5.8f)
            curveTo(15.2f, 4.8f, 18.8f, 6.3f, 18.8f, 9.2f)
            curveTo(18.8f, 12.1f, 5.4f, 11.4f, 5.4f, 15.0f)
            curveTo(5.4f, 18.4f, 13.6f, 19.0f, 17.6f, 17.6f)
            curveTo(19.5f, 16.9f, 20.6f, 18.2f, 19.6f, 19.8f)
        }

        // Tapered tail tip
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(19.6f, 19.8f)
            curveTo(19.0f, 20.6f, 17.8f, 21.0f, 16.6f, 20.8f)
        }

        // Distinct python head with EvenOdd eye cutout
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd
        ) {
            moveTo(11.1f, 5.8f)
            curveTo(11.1f, 4.1f, 9.5f, 3.3f, 7.6f, 3.8f)
            lineTo(5.4f, 4.5f)
            curveTo(4.5f, 4.8f, 4.5f, 6.5f, 5.4f, 6.9f)
            lineTo(7.6f, 7.6f)
            curveTo(9.5f, 8.1f, 11.1f, 7.4f, 11.1f, 5.8f)
            close()

            // Eye cutout
            moveTo(8.5f, 5.2f)
            arcTo(0.75f, 0.75f, 0f, isMoreThanHalf = true, isPositiveArc = true, 7.0f, 5.2f)
            arcTo(0.75f, 0.75f, 0f, isMoreThanHalf = true, isPositiveArc = true, 8.5f, 5.2f)
            close()
        }

        // Subtle forked tongue
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.1f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4.7f, 5.7f)
            lineTo(3.0f, 5.7f)
            moveTo(3.3f, 5.7f)
            lineTo(2.2f, 4.8f)
            moveTo(3.3f, 5.7f)
            lineTo(2.2f, 6.6f)
        }
    }.build()
}

