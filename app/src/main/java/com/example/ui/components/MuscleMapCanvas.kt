package com.example.ui.components

import android.graphics.Region
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalOxygenStyle

private data class MusclePathSpec(
    val muscle: String,
    val pathData: String,
)

private const val DT_PATH = "M78 80 C66 78 52 84 49 98 C48 108 54 114 60 112 C62 102 70 94 84 90 Z"
private const val AR_PATH = "M53 114 C46 122 44 138 47 152 L57 152 C61 140 61 126 58 114 Z"
private const val FA_PATH = "M47 154 C44 168 43 184 44 198 L51 200 C56 188 59 170 57 154 Z"
private const val TR_PATH = "M98 56 C92 60 84 68 74 78 L82 84 C88 78 94 72 99 68 Z"

private val FRONT_MUSCLES = listOf(
    MusclePathSpec("Traps", TR_PATH),
    MusclePathSpec("Shoulders", DT_PATH),
    MusclePathSpec("Chest", "M99 92 L84 90 C72 92 65 100 66 110 C69 121 83 128 99 126 Z"),
    MusclePathSpec("Obliques", "M72 128 C70 150 72 176 78 198 L86 190 C84 170 83 150 85 133 C80 133 76 131 72 128 Z"),
    MusclePathSpec("Obliques", "M69 112 L76 111 L77 118 L70 119 Z"),
    MusclePathSpec("Obliques", "M69 121 L77 120 L78 127 L71 128 Z"),
    MusclePathSpec("Abs", "M98.5 130 L88 129.5 C86.5 134 86.5 142 88 146.5 L98.5 147 Z"),
    MusclePathSpec("Abs", "M98.5 149 L87.5 148.5 C86 154 86 161 87.5 165.5 L98.5 166 Z"),
    MusclePathSpec("Abs", "M98.5 168 L87.5 167.5 C86.5 172 87 178 89 183 L98.5 184 Z"),
    MusclePathSpec("Abs", "M98.5 186 L89.5 185 C90.5 190 92 194 95 197 L98.5 198 Z"),
    MusclePathSpec("Biceps", AR_PATH),
    MusclePathSpec("Forearms", FA_PATH),
    MusclePathSpec("Quads", "M78 206 L68 208 C61 230 61 262 69 290 L78 290 C80 262 79 232 78 206 Z"),
    MusclePathSpec("Quads", "M79.5 206 L92 206 C93 232 92 262 88 288 L79.5 290 C81 262 81 232 79.5 206 Z"),
    MusclePathSpec("Quads", "M91 236 C96 232 99 238 99 252 C98 272 95 284 89 290 C91 272 92 252 91 236 Z"),
    MusclePathSpec("Calves", "M70 302 C65 328 68 360 75 388 L89 388 C95 360 97 328 93 302 Z"),
)

private val BACK_MUSCLES = listOf(
    MusclePathSpec("Lats", "M84 112 C72 116 66 130 68 148 C70 168 80 184 92 192 L99 196 L99 134 C94 124 90 116 84 112 Z"),
    MusclePathSpec("Lower back", "M99 150 C93 154 90 164 91 178 L94 196 L99 198 Z"),
    MusclePathSpec("Traps", "M100 62 C92 66 82 72 76 80 C84 92 94 108 100 126 Z"),
    MusclePathSpec("Traps", "M99 100 L88 94 C84 98 84 106 88 112 L99 124 Z"),
    MusclePathSpec("Shoulders", DT_PATH),
    MusclePathSpec("Lats", "M74 106 C72 112 74 118 80 120 C84 116 86 112 85 106 Z"),
    MusclePathSpec("Triceps", AR_PATH),
    MusclePathSpec("Forearms", FA_PATH),
    MusclePathSpec("Glutes", "M99 200 L69 200 C62 212 63 232 75 241 C87 245 97 241 99 237 Z"),
    MusclePathSpec("Hamstrings", "M80 248 C72 249 67 248 66 247 C64 264 66 282 72 296 L80 295 C82 280 82 262 80 248 Z"),
    MusclePathSpec("Hamstrings", "M81 248 C89 250 95 248 99 246 C100 262 100 278 96 294 L82 295 C84 280 84 262 81 248 Z"),
    MusclePathSpec("Calves", "M70 302 C64 324 66 352 74 378 L81 378 C83 350 83 324 81 302 Z"),
    MusclePathSpec("Calves", "M82 302 C82 324 82 350 84 378 L90 378 C96 352 98 324 94 302 Z"),
)

private const val TORSO_BASE_PATH = "M70 78 C58 84 60 130 68 160 L72 205 L128 205 L132 160 C140 130 142 84 130 78 Z"
private const val FRONT_LINES_DATA =
    "M99 112 C90 115 78 113 70 108 M99 120 C88 124 78 122 72 118 M62 92 C64 100 62 108 60 112 M52 134 C55 140 56 146 56 150 M80 214 C82 240 82 264 81 288 M92 242 C94 262 93 276 90 288 M82 312 C82 340 84 362 82 384 M88 192 C84 196 80 200 76 204 M55 160 C54 172 52 184 51 194"
private const val BACK_LINES_DATA =
    "M90 92 C84 100 84 110 90 118 M76 140 C82 158 88 174 94 188 M81 250 V292 M82 304 V376 M52 126 C54 134 56 140 56 148 M88 140 C92 150 94 160 94 172 M70 204 C76 208 88 208 98 204 M64 146 C66 162 72 178 80 190"

private class ParsedMuscle(
    val muscle: String,
    val path: Path,
    val region: Region,
)

private fun parsePath(data: String): Path = PathParser().parsePathString(data).toPath()

private fun buildRegion(path: Path): Region {
    val androidPath = path.asAndroidPath()
    val bounds = android.graphics.RectF()
    androidPath.computeBounds(bounds, true)
    val clip = Region(
        bounds.left.toInt() - 4,
        bounds.top.toInt() - 4,
        bounds.right.toInt() + 4,
        bounds.bottom.toInt() + 4,
    )
    return Region().apply { setPath(androidPath, clip) }
}

@Composable
fun InteractiveMuscleMap(
    bodyView: String,
    selectedArea: String,
    flexMuscle: String?,
    heatForArea: (String) -> Float,
    onSelectArea: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalOxygenStyle.current
    val baseFill = lerp(MaterialTheme.colorScheme.surface, style.muted, 0.22f)
    val baseOutline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val muscleUnheated = lerp(MaterialTheme.colorScheme.surface, style.muted, 0.28f)
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
    val selStroke = MaterialTheme.colorScheme.onSurface

    val specs = if (bodyView == "back") BACK_MUSCLES else FRONT_MUSCLES
    val parsedMuscles = remember(bodyView) {
        specs.map { s ->
            val p = parsePath(s.pathData)
            ParsedMuscle(s.muscle, p, buildRegion(p))
        }
    }
    val torsoPath = remember { parsePath(TORSO_BASE_PATH) }
    val detailLines = remember(bodyView) {
        parsePath(if (bodyView == "back") BACK_LINES_DATA else FRONT_LINES_DATA)
    }

    val pulse = if (style.animStyle == "off") {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "muscle_pulse")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_v",
        )
        v
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .fillMaxWidth()
                .aspectRatio(200f / 410f)
                .drawBehindRadialGlow(style.accent)
                .pointerInput(bodyView, parsedMuscles) {
                    detectTapGestures { tap ->
                        val scale = minOf(size.width / 200f, size.height / 410f)
                        val offsetX = (size.width - 200f * scale) / 2f
                        val offsetY = (size.height - 410f * scale) / 2f
                        val vx = (tap.x - offsetX) / scale
                        val vy = (tap.y - offsetY) / scale
                        val mx = if (vx > 100f) 200f - vx else vx
                        val hit = parsedMuscles.lastOrNull { it.region.contains(mx.toInt(), vy.toInt()) }
                        if (hit != null) onSelectArea(hit.muscle)
                    }
                }
                .testTag("muscle_map_canvas"),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scale = minOf(size.width / 200f, size.height / 410f)
                val offsetX = (size.width - 200f * scale) / 2f
                val offsetY = (size.height - 410f * scale) / 2f

                withTransform({
                    translate(left = offsetX, top = offsetY)
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                }) {
                    // Base body silhouette
                    drawBaseSilhouette(torsoPath, baseFill, baseOutline)

                    // Bilateral muscle groups
                    parsedMuscles.forEach { m ->
                        val h = heatForArea(m.muscle).coerceIn(0.07f, 1f)
                        val isSel = m.muscle == selectedArea
                        val isFlex = m.muscle == flexMuscle
                        val fillColor = lerp(muscleUnheated, style.accent, h).let { c ->
                            if (isFlex) lerp(c, Color.White, 0.25f * pulse) else c
                        }
                        val strokeCol = when {
                            isSel -> selStroke.copy(alpha = 0.72f + 0.28f * pulse)
                            isFlex -> style.accent
                            else -> selStroke.copy(alpha = 0.22f)
                        }
                        val strokeW = if (isSel) 1.7f else 0.75f

                        // Left side
                        drawPath(m.path, color = fillColor)
                        drawPath(m.path, color = strokeCol, style = Stroke(width = strokeW, join = StrokeJoin.Round))

                        // Right side (mirrored)
                        withTransform({
                            translate(left = 200f, top = 0f)
                            scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                        }) {
                            drawPath(m.path, color = fillColor)
                            drawPath(m.path, color = strokeCol, style = Stroke(width = strokeW, join = StrokeJoin.Round))
                        }
                    }

                    // Muscle definition lines
                    drawPath(detailLines, color = lineColor, style = Stroke(width = 0.75f, cap = StrokeCap.Round))
                    withTransform({
                        translate(left = 200f, top = 0f)
                        scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                    }) {
                        drawPath(detailLines, color = lineColor, style = Stroke(width = 0.75f, cap = StrokeCap.Round))
                    }
                    // Centerline
                    val topY = if (bodyView == "back") 66f else 92f
                    drawLine(lineColor, Offset(100f, topY), Offset(100f, 198f), strokeWidth = 0.8f)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Heat legend bar
        Box(
            modifier = Modifier
                .widthIn(max = 200.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Brush.horizontalGradient(listOf(muscleUnheated, style.accent))),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Less trained → more trained",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun DrawScope.drawBaseSilhouette(torsoPath: Path, fill: Color, stroke: Color) {
    val st = Stroke(width = 0.8f)
    // Head & ears
    drawCircle(fill, radius = 20f, center = Offset(100f, 34f))
    drawCircle(stroke, radius = 20f, center = Offset(100f, 34f), style = st)
    drawOval(fill, topLeft = Offset(77f, 28f), size = Size(6f, 12f))
    drawOval(fill, topLeft = Offset(117f, 28f), size = Size(6f, 12f))
    // Neck
    drawRoundRect(fill, topLeft = Offset(91f, 50f), size = Size(18f, 18f), cornerRadius = CornerRadius(6f))
    // Torso
    drawPath(torsoPath, color = fill)
    drawPath(torsoPath, color = stroke, style = st)
    // Arms & hands
    drawRoundRect(fill, topLeft = Offset(40f, 96f), size = Size(22f, 108f), cornerRadius = CornerRadius(11f))
    drawRoundRect(fill, topLeft = Offset(138f, 96f), size = Size(22f, 108f), cornerRadius = CornerRadius(11f))
    drawCircle(fill, radius = 8f, center = Offset(48f, 214f))
    drawCircle(fill, radius = 8f, center = Offset(152f, 214f))
    // Legs & feet
    drawRoundRect(fill, topLeft = Offset(62f, 200f), size = Size(36f, 198f), cornerRadius = CornerRadius(14f))
    drawRoundRect(fill, topLeft = Offset(102f, 200f), size = Size(36f, 198f), cornerRadius = CornerRadius(14f))
    drawOval(fill, topLeft = Offset(64f, 396f), size = Size(28f, 12f))
    drawOval(fill, topLeft = Offset(108f, 396f), size = Size(28f, 12f))
}

private fun Modifier.drawBehindRadialGlow(accent: Color): Modifier = this.background(
    Brush.radialGradient(
        colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
    ),
)
