package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.MintAccent
import com.example.ui.theme.RoseMawar
import com.example.ui.theme.RoseMawarDeep

@Composable
fun RoseWatermarkContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle rose motif in top-left corner
            translate(left = -size.minDimension * 0.14f, top = -size.minDimension * 0.10f) {
                rotate(degrees = -15f, pivot = Offset(size.minDimension * 0.25f, size.minDimension * 0.25f)) {
                    drawBotanicalRose(
                        center = Offset(size.minDimension * 0.28f, size.minDimension * 0.28f),
                        radius = size.minDimension * 0.34f,
                        alphaFactor = 0.085f
                    )
                }
            }

            // Subtle rose motif in bottom-right corner
            translate(left = size.width * 0.42f, top = size.height * 0.55f) {
                rotate(degrees = 28f, pivot = Offset(size.minDimension * 0.32f, size.minDimension * 0.32f)) {
                    drawBotanicalRose(
                        center = Offset(size.minDimension * 0.32f, size.minDimension * 0.32f),
                        radius = size.minDimension * 0.36f,
                        alphaFactor = 0.09f
                    )
                }
            }
        }
        content()
    }
}

private fun DrawScope.drawBotanicalRose(
    center: Offset,
    radius: Float,
    alphaFactor: Float
) {
    val petalBrush = Brush.radialGradient(
        colors = listOf(
            RoseMawar.copy(alpha = alphaFactor * 1.4f),
            RoseMawarDeep.copy(alpha = alphaFactor * 0.7f),
            Color.Transparent
        ),
        center = center,
        radius = radius
    )
    drawCircle(brush = petalBrush, radius = radius, center = center)

    val strokeColor = RoseMawarDeep.copy(alpha = alphaFactor * 1.9f)
    val leafColor = MintAccent.copy(alpha = alphaFactor * 1.8f)

    // Left and right botanical leaves
    val leftLeaf = Path().apply {
        moveTo(center.x - radius * 0.15f, center.y + radius * 0.25f)
        cubicTo(
            center.x - radius * 0.72f, center.y + radius * 0.10f,
            center.x - radius * 0.92f, center.y + radius * 0.55f,
            center.x - radius * 0.45f, center.y + radius * 0.70f
        )
        close()
    }
    drawPath(leftLeaf, color = leafColor.copy(alpha = alphaFactor * 0.75f))
    drawPath(
        leftLeaf,
        color = leafColor,
        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val rightLeaf = Path().apply {
        moveTo(center.x + radius * 0.15f, center.y + radius * 0.25f)
        cubicTo(
            center.x + radius * 0.72f, center.y + radius * 0.10f,
            center.x + radius * 0.92f, center.y + radius * 0.55f,
            center.x + radius * 0.45f, center.y + radius * 0.70f
        )
        close()
    }
    drawPath(rightLeaf, color = leafColor.copy(alpha = alphaFactor * 0.75f))
    drawPath(
        rightLeaf,
        color = leafColor,
        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Outer petals & concentric blooming spiral
    val outerPetalAngles = listOf(0f, 60f, 120f, 180f, 240f, 300f)
    outerPetalAngles.forEach { deg ->
        rotate(degrees = deg, pivot = center) {
            val petal = Path().apply {
                moveTo(center.x, center.y - radius * 0.15f)
                cubicTo(
                    center.x - radius * 0.48f, center.y - radius * 0.55f,
                    center.x + radius * 0.48f, center.y - radius * 0.55f,
                    center.x, center.y - radius * 0.15f
                )
            }
            drawPath(petal, color = RoseMawar.copy(alpha = alphaFactor * 0.65f))
            drawPath(
                petal,
                color = strokeColor,
                style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }

    // Inner spiral rings
    listOf(0.32f, 0.20f, 0.10f).forEach { factor ->
        drawCircle(
            color = strokeColor,
            radius = radius * factor,
            center = center,
            style = Stroke(width = 2.4f)
        )
    }
}
