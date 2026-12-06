package vn.bdbp.chambia.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import vn.bdbp.chambia.data.AppConfig
import vn.bdbp.chambia.model.BulletHole
import vn.bdbp.chambia.model.DiagnosisResult
import vn.bdbp.chambia.model.TargetType

object TargetRenderer {

    private val ringTextPaintLight = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        isAntiAlias = true
    }

    private val ringTextPaintDark = Paint().apply {
        color = android.graphics.Color.rgb(30, 35, 30)
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        isAntiAlias = true
    }

    private val shotNumberPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 20f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        isAntiAlias = true
    }

    fun drawTarget(
        scope: DrawScope,
        targetType: TargetType,
        shots: List<BulletHole>,
        diagnosis: DiagnosisResult?,
        holeScale: Float = 1f
    ) = with(scope) {
        when (targetType) {
            TargetType.BIA_4 -> drawBia4(this, targetType)
            TargetType.BIA_7 -> drawBia7(this, targetType)
            TargetType.BIA_8 -> drawBia8(this, targetType)
            TargetType.BIA_K54 -> drawBiaK54(this, targetType)
        }

        // Draw cluster circle & MPI if available
        if (diagnosis != null && shots.isNotEmpty()) {
            val mpi = Offset(diagnosis.mpiX, diagnosis.mpiY)
            if (shots.size >= 2) {
                drawCircle(
                    color = Color(0xFFFF9800).copy(alpha = 0.16f),
                    radius = diagnosis.clusterRadiusWorld,
                    center = mpi
                )
                drawCircle(
                    color = Color(0xFFFF9800),
                    radius = diagnosis.clusterRadiusWorld,
                    center = mpi,
                    style = Stroke(
                        width = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                )
            }
            // MPI Crosshair
            val cross = 18f * holeScale
            drawLine(Color(0xFFFF6D00), Offset(mpi.x - cross, mpi.y), Offset(mpi.x + cross, mpi.y), strokeWidth = 5f * holeScale)
            drawLine(Color(0xFFFF6D00), Offset(mpi.x, mpi.y - cross), Offset(mpi.x, mpi.y + cross), strokeWidth = 5f * holeScale)
            drawCircle(Color(0xFFFF6D00), radius = 6f * holeScale, center = mpi)
        }

        // Draw bullet holes
        shots.forEachIndexed { idx, hole ->
            val center = Offset(hole.x, hole.y)
            scale(scaleX = holeScale, scaleY = holeScale, pivot = center) {
                // Outer bright rim
                drawCircle(color = Color.White, radius = 19f, center = center)
                // Inner hole color (red if hit, dark gray if 0)
                val fillCol = if (hole.score > 0) Color(0xFFD32F2F) else Color(0xFF455A64)
                drawCircle(color = fillCol, radius = 15f, center = center)
                drawContext.canvas.nativeCanvas.drawText(
                    "${idx + 1}",
                    center.x,
                    center.y + 7f,
                    shotNumberPaint
                )
            }
        }
    }

    private fun drawBia4(scope: DrawScope, t: TargetType) = with(scope) {
        // Paper background
        drawRect(Color(0xFFDDE7D8), topLeft = Offset.Zero, size = Size(AppConfig.CANVAS_SIZE, AppConfig.CANVAS_SIZE))
        // Silhouette (head + shoulders/torso)
        val silColor = Color(0xFF28422B)
        drawRoundRect(
            color = silColor,
            topLeft = Offset(410f, 110f),
            size = Size(180f, 195f),
            cornerRadius = CornerRadius(45f, 45f)
        )
        drawRoundRect(
            color = silColor,
            topLeft = Offset(140f, 290f),
            size = Size(720f, 640f),
            cornerRadius = CornerRadius(80f, 80f)
        )

        val center = Offset(t.bullseyeX, t.bullseyeY)
        val rings = listOf(72f to "10", 140f to "9", 210f to "8", 280f to "7", 350f to "6")
        rings.forEach { (r, label) ->
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r,
                center = center,
                style = Stroke(width = 3f)
            )
            if (label != "10") {
                val prevR = rings[rings.indexOfFirst { it.second == label } - 1].first
                val midR = (r + prevR) / 2f
                drawContext.canvas.nativeCanvas.drawText(label, center.x, center.y - midR + 8f, ringTextPaintLight)
                drawContext.canvas.nativeCanvas.drawText(label, center.x, center.y + midR + 8f, ringTextPaintLight)
                drawContext.canvas.nativeCanvas.drawText(label, center.x - midR, center.y + 8f, ringTextPaintLight)
                drawContext.canvas.nativeCanvas.drawText(label, center.x + midR, center.y + 8f, ringTextPaintLight)
            }
        }
        drawCircle(color = Color(0xFFFBC02D), radius = 8f, center = center)
        drawContext.canvas.nativeCanvas.drawText("10", center.x, center.y - 32f, ringTextPaintLight)
        drawContext.canvas.nativeCanvas.drawText("5", 210f, 870f, ringTextPaintLight)
        drawContext.canvas.nativeCanvas.drawText("5", 790f, 870f, ringTextPaintLight)
    }

    private fun drawBia7(scope: DrawScope, t: TargetType) = with(scope) {
        drawRect(Color(0xFFE5ECE2), topLeft = Offset.Zero, size = Size(AppConfig.CANVAS_SIZE, AppConfig.CANVAS_SIZE))
        val silColor = Color(0xFF28422B)
        // Head
        drawRoundRect(silColor, Offset(430f, 70f), Size(140f, 150f), CornerRadius(40f, 40f))
        // Upper body
        drawRoundRect(silColor, Offset(260f, 210f), Size(480f, 410f), CornerRadius(55f, 55f))
        // Lower body
        drawRoundRect(silColor, Offset(320f, 600f), Size(360f, 350f), CornerRadius(30f, 30f))

        val center = Offset(t.bullseyeX, t.bullseyeY)
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        listOf(80f to "10", 165f to "9", 260f to "8").forEach { (r, lbl) ->
            drawCircle(Color.White.copy(alpha = 0.65f), radius = r, center = center, style = Stroke(2.5f, pathEffect = dash))
            drawContext.canvas.nativeCanvas.drawText(lbl, center.x, center.y - r + 26f, ringTextPaintLight)
        }
        drawCircle(Color(0xFFFBC02D), radius = 7f, center = center)
    }

    private fun drawBia8(scope: DrawScope, t: TargetType) = with(scope) {
        drawRect(Color(0xFFE5ECE2), topLeft = Offset.Zero, size = Size(AppConfig.CANVAS_SIZE, AppConfig.CANVAS_SIZE))
        val silColor = Color(0xFF28422B)
        // Head
        drawRoundRect(silColor, Offset(435f, 85f), Size(140f, 140f), CornerRadius(40f, 40f))
        // Torso
        drawRoundRect(silColor, Offset(275f, 215f), Size(460f, 445f), CornerRadius(50f, 50f))
        // Running legs silhouette
        val legs = Path().apply {
            moveTo(315f, 650f)
            lineTo(445f, 650f)
            lineTo(395f, 945f)
            lineTo(305f, 945f)
            close()
            moveTo(525f, 650f)
            lineTo(695f, 650f)
            lineTo(710f, 945f)
            lineTo(605f, 945f)
            close()
        }
        drawPath(legs, silColor)

        val center = Offset(t.bullseyeX, t.bullseyeY)
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        listOf(85f to "10", 175f to "9", 270f to "8").forEach { (r, lbl) ->
            drawCircle(Color.White.copy(alpha = 0.65f), radius = r, center = center, style = Stroke(2.5f, pathEffect = dash))
            drawContext.canvas.nativeCanvas.drawText(lbl, center.x, center.y - r + 26f, ringTextPaintLight)
        }
        drawCircle(Color(0xFFFBC02D), radius = 7f, center = center)
    }

    private fun drawBiaK54(scope: DrawScope, t: TargetType) = with(scope) {
        drawRect(Color(0xFFF6F4E8), topLeft = Offset.Zero, size = Size(AppConfig.CANVAS_SIZE, AppConfig.CANVAS_SIZE))
        val center = Offset(t.bullseyeX, t.bullseyeY)
        val ringWidth = 43f

        // Black center (rings 10, 9, 8, 7)
        drawCircle(color = Color(0xFF1E241F), radius = ringWidth * 4f, center = center)

        for (ring in 1..10) {
            val r = (11 - ring) * ringWidth
            val isDarkZone = ring >= 7
            val lineCol = if (isDarkZone) Color.White.copy(alpha = 0.8f) else Color(0xFF2B332C)
            drawCircle(color = lineCol, radius = r, center = center, style = Stroke(width = 2.5f))

            if (ring < 10) {
                val textR = r - ringWidth / 2f
                val txtPaint = if (isDarkZone) ringTextPaintLight else ringTextPaintDark
                drawContext.canvas.nativeCanvas.drawText("$ring", center.x, center.y - textR + 8f, txtPaint)
                drawContext.canvas.nativeCanvas.drawText("$ring", center.x, center.y + textR + 8f, txtPaint)
                drawContext.canvas.nativeCanvas.drawText("$ring", center.x - textR, center.y + 8f, txtPaint)
                drawContext.canvas.nativeCanvas.drawText("$ring", center.x + textR, center.y + 8f, txtPaint)
            }
        }
        drawCircle(color = Color(0xFFFBC02D), radius = 7f, center = center)
    }
}
