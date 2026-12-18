package com.patternforge.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.patternforge.app.model.AnomalyCell
import com.patternforge.app.model.MatrixCellSpec
import kotlin.math.cos
import kotlin.math.sin

val patternPalette = listOf(
    Color(0xFF38BDF8), // Cyan
    Color(0xFFA855F7), // Violet
    Color(0xFFF59E0B), // Amber
    Color(0xFF10B981)  // Emerald
)

private fun DrawScope.drawGeoShape(
    shape: Int,
    center: Offset,
    radius: Float,
    color: Color,
    filled: Boolean,
    rotationDeg: Int
) {
    val style = if (filled) Fill else Stroke(width = 4f)
    rotate(degrees = rotationDeg.toFloat(), pivot = center) {
        when (shape % 5) {
            0 -> { // Circle with directional notch when rotated
                drawCircle(color = color, radius = radius, center = center, style = style)
                if (!filled) {
                    drawCircle(color = color, radius = radius * 0.25f, center = center)
                }
            }
            1 -> { // Triangle (clearly shows rotation!)
                val path = Path().apply {
                    moveTo(center.x, center.y - radius)
                    lineTo(center.x + radius * 0.92f, center.y + radius * 0.78f)
                    lineTo(center.x - radius * 0.92f, center.y + radius * 0.78f)
                    close()
                }
                drawPath(path, color = color, style = style)
            }
            2 -> { // Square with top accent bar to show orientation
                drawRect(
                    color = color,
                    topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
                    size = Size(radius * 1.56f, radius * 1.56f),
                    style = style
                )
            }
            3 -> { // Diamond
                val path = Path().apply {
                    moveTo(center.x, center.y - radius)
                    lineTo(center.x + radius * 0.85f, center.y)
                    lineTo(center.x, center.y + radius)
                    lineTo(center.x - radius * 0.85f, center.y)
                    close()
                }
                drawPath(path, color = color, style = style)
            }
            else -> { // Hexagon
                val path = Path().apply {
                    for (i in 0 until 6) {
                        val angle = Math.toRadians((60 * i - 30).toDouble())
                        val px = center.x + (radius * cos(angle)).toFloat()
                        val py = center.y + (radius * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path, color = color, style = style)
            }
        }
    }
}

@Composable
fun MatrixCellCanvas(spec: MatrixCellSpec, modifier: Modifier = Modifier) {
    val color = patternPalette[spec.colorIndex % patternPalette.size]
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseR = minOf(w, h) * when (spec.count) {
            1 -> 0.30f
            2 -> 0.21f
            else -> 0.16f
        }
        val centers = when (spec.count) {
            1 -> listOf(Offset(w * 0.5f, h * 0.5f))
            2 -> listOf(Offset(w * 0.30f, h * 0.5f), Offset(w * 0.70f, h * 0.5f))
            else -> listOf(
                Offset(w * 0.5f, h * 0.28f),
                Offset(w * 0.28f, h * 0.70f),
                Offset(w * 0.72f, h * 0.70f)
            )
        }
        centers.forEach { ctr ->
            drawGeoShape(
                shape = spec.shape,
                center = ctr,
                radius = baseR,
                color = color,
                filled = spec.filled,
                rotationDeg = spec.rotationDeg
            )
        }
    }
}

@Composable
fun SpatialGridCanvas(
    cells: Set<Pair<Int, Int>>,
    accent: Color = Color(0xFF38BDF8),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = minOf(size.width, size.height) / 5f
        val pad = step * 0.12f
        val offsetX = (size.width - step * 5f) / 2f
        val offsetY = (size.height - step * 5f) / 2f

        for (r in 0 until 5) {
            for (c in 0 until 5) {
                val active = (r to c) in cells
                drawRoundRect(
                    color = if (active) accent else Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(offsetX + c * step + pad, offsetY + r * step + pad),
                    size = Size(step - pad * 2, step - pad * 2),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}

@Composable
fun AnomalyCellCanvas(cell: AnomalyCell, modifier: Modifier = Modifier) {
    MatrixCellCanvas(
        spec = MatrixCellSpec(
            shape = cell.shape,
            count = cell.count,
            rotationDeg = cell.rotationDeg,
            filled = true,
            colorIndex = cell.colorIndex
        ),
        modifier = modifier
    )
}
