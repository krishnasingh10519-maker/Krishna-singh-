package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.LocalOxygenStyle
import kotlin.math.hypot

data class ExerciseJoints(
    val s: Offset, val e: Offset, val w: Offset,
    val h: Offset, val k: Offset, val a: Offset,
    val t: Offset, val hd: Offset,
)

data class ExerciseAnimSpec(
    val name: String,
    val start: ExerciseJoints,
    val end: ExerciseJoints,
    val cue: String,
    val phases: List<String>,
    val hasBar: Boolean = false,
)

private fun pt(x: Float, y: Float) = Offset(x, y)

val EXERCISE_ANIMS = listOf(
    ExerciseAnimSpec(
        name = "Push-up",
        start = ExerciseJoints(pt(106f, 56f), pt(107f, 71f), pt(108f, 86f), pt(64f, 70f), pt(43f, 77f), pt(22f, 84f), pt(16f, 90f), pt(120f, 48f)),
        end = ExerciseJoints(pt(108f, 76f), pt(96f, 80f), pt(108f, 88f), pt(64f, 82f), pt(43f, 85f), pt(22f, 88f), pt(16f, 91f), pt(122f, 70f)),
        cue = "Keep one straight line. Lower until your chest is a fist from the floor, elbows about 45° back, then press the floor away.",
        phases = listOf("Top", "Lower", "Bottom", "Press"),
    ),
    ExerciseAnimSpec(
        name = "Squat",
        start = ExerciseJoints(pt(80f, 26f), pt(92f, 34f), pt(104f, 32f), pt(80f, 52f), pt(82f, 72f), pt(80f, 88f), pt(93f, 90f), pt(82f, 13f)),
        end = ExerciseJoints(pt(90f, 46f), pt(102f, 48f), pt(114f, 44f), pt(66f, 70f), pt(96f, 66f), pt(80f, 88f), pt(93f, 90f), pt(96f, 34f)),
        cue = "Feet flat, knees track over toes, chest up. Sit back and down until thighs are parallel, then drive up.",
        phases = listOf("Stand", "Sit back", "Bottom", "Drive up"),
    ),
    ExerciseAnimSpec(
        name = "Pull-up",
        start = ExerciseJoints(pt(88f, 46f), pt(89f, 32f), pt(88f, 18f), pt(86f, 70f), pt(86f, 81f), pt(85f, 90f), pt(91f, 91f), pt(90f, 34f)),
        end = ExerciseJoints(pt(91f, 24f), pt(101f, 30f), pt(88f, 18f), pt(90f, 48f), pt(90f, 60f), pt(89f, 72f), pt(95f, 74f), pt(92f, 11f)),
        cue = "Start from a dead hang, pull the shoulder blades down first, then drive elbows to your ribs until the chin clears the bar.",
        phases = listOf("Hang", "Pull", "Chin over bar", "Lower slow"),
        hasBar = true,
    ),
    ExerciseAnimSpec(
        name = "Plank hold",
        start = ExerciseJoints(pt(110f, 62f), pt(108f, 84f), pt(134f, 85f), pt(66f, 72f), pt(44f, 78f), pt(24f, 84f), pt(18f, 90f), pt(127f, 52f)),
        end = ExerciseJoints(pt(110f, 61f), pt(108f, 84f), pt(134f, 85f), pt(66f, 70f), pt(44f, 77f), pt(24f, 84f), pt(18f, 90f), pt(127f, 51f)),
        cue = "Elbows under shoulders, squeeze glutes and abs, breathe slowly. Do not let the hips sag or pike.",
        phases = listOf("Brace", "Breathe", "Hold", "Breathe"),
    ),
    ExerciseAnimSpec(
        name = "Scapular push-up",
        start = ExerciseJoints(pt(106f, 58f), pt(107f, 73f), pt(108f, 86f), pt(64f, 71f), pt(43f, 78f), pt(22f, 84f), pt(16f, 90f), pt(119f, 51f)),
        end = ExerciseJoints(pt(106f, 54f), pt(107f, 70f), pt(108f, 86f), pt(64f, 69f), pt(43f, 76f), pt(22f, 84f), pt(16f, 90f), pt(119f, 46f)),
        cue = "Arms stay straight. Sink between the shoulder blades, then push the floor away so the upper back rounds slightly.",
        phases = listOf("Reach", "Sink", "Squeeze", "Push away"),
    ),
    ExerciseAnimSpec(
        name = "Planche lean",
        start = ExerciseJoints(pt(106f, 54f), pt(107f, 70f), pt(108f, 86f), pt(64f, 69f), pt(43f, 76f), pt(22f, 84f), pt(16f, 90f), pt(120f, 46f)),
        end = ExerciseJoints(pt(116f, 52f), pt(114f, 69f), pt(108f, 86f), pt(74f, 58f), pt(52f, 64f), pt(30f, 70f), pt(24f, 76f), pt(130f, 44f)),
        cue = "Straight arms, hands turned out slightly. Lean the shoulders far past the wrists while keeping the body hollow.",
        phases = listOf("Start", "Lean", "Hold", "Return"),
    ),
)

data class ReferenceArtSpec(
    val title: String,
    val cue: String,
    val kind: String,
)

val REFERENCE_ARTS = listOf(
    ReferenceArtSpec("Plank hold", "Elbows under shoulders, glutes and abs tight, one straight line from head to heels. Hold 20–60s.", "plank"),
    ReferenceArtSpec("Elbow lever", "Hands flat, elbows tucked into the belly. Lean forward until your feet lift and your body is flat.", "elbow_lever"),
    ReferenceArtSpec("Planche", "Straight arms, shoulders forward of the hands, protracted. Body parallel to the floor.", "planche"),
    ReferenceArtSpec("Front lever", "Straight arms under the bar, pull the body flat. Lats, core and shoulder depression do the work.", "front_lever"),
    ReferenceArtSpec("L-sit", "Arms locked, shoulders pushed down, legs straight and parallel to the floor.", "lsit"),
    ReferenceArtSpec("Handstand", "Stack wrists, shoulders and hips. Push tall through the shoulders and keep the ribs tucked.", "handstand"),
    ReferenceArtSpec("Scapula retraction", "Pull the shoulder blades together and down toward the spine. Used in rows and pull-ups.", "retract"),
    ReferenceArtSpec("Scapula protraction", "Push the floor away so the blades spread around the ribs. Used in push-up plus and planche.", "protract"),
)

private fun smoothStep(x: Float): Float = x * x * (3f - 2f * x)
private fun lerpOffset(a: Offset, b: Offset, f: Float) = Offset(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)

private fun DrawScope.drawArtLimb(a: Offset, b: Offset, width1: Float, width2: Float, color: Color, outline: Color) {
    val avg = (width1 + width2) / 2f
    drawLine(color = outline, start = a, end = b, strokeWidth = avg + 2.2f, cap = StrokeCap.Round)
    drawLine(color = color, start = a, end = b, strokeWidth = avg, cap = StrokeCap.Round)
    // Subtle highlight
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val sign = if (ny > 0) -1f else 1f
    val shift = avg * 0.22f * sign
    drawLine(
        color = Color(0x6BFFE2CD),
        start = Offset(a.x + dx * 0.16f + nx * shift, a.y + dy * 0.16f + ny * shift),
        end = Offset(b.x - dx * 0.16f + nx * shift, b.y - dy * 0.16f + ny * shift),
        strokeWidth = avg * 0.25f,
        cap = StrokeCap.Round,
    )
}

@Composable
fun AnimatedExerciseDemo(
    spec: ExerciseAnimSpec,
    modifier: Modifier = Modifier,
) {
    val style = LocalOxygenStyle.current
    var paused by remember { mutableStateOf(false) }

    val rawPhase = if (style.animStyle == "off") {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = spec.name)
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase",
        )
        v
    }
    var frozenPhase by remember { mutableStateOf(0f) }
    val ph = if (paused) frozenPhase else rawPhase

    val f = when {
        ph < 0.10f -> 0f
        ph < 0.45f -> smoothStep((ph - 0.10f) / 0.35f)
        ph < 0.57f -> 1f
        ph < 0.92f -> 1f - smoothStep((ph - 0.57f) / 0.35f)
        else -> 0f
    }
    val phaseLabel = when {
        ph < 0.10f -> spec.phases[0]
        ph < 0.45f -> spec.phases[1]
        ph < 0.57f -> spec.phases[2]
        ph < 0.92f -> spec.phases[3]
        else -> spec.phases[0]
    }

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(160f / 100f)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF4A1424), Color(0xFF1A0710)),
                    radius = 450f,
                ),
            )
            .border(1.dp, Color(0x22FFC8D7), shape)
            .clickable {
                if (!paused) frozenPhase = rawPhase
                paused = !paused
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 160f
            val sy = size.height / 100f
            val scale = minOf(sx, sy)
            val ox = (size.width - 160f * scale) / 2f
            val oy = (size.height - 100f * scale) / 2f

            withTransform({
                translate(ox, oy)
                scale(scale, scale, Offset.Zero)
            }) {
                val skin = Color(0xFFC98A63)
                val outline = Color(0xFF4A2216)
                val shorts = Color(0xFF6B1830)
                val shoe = Color(0xFF241015)

                // Floor shadow & ground line
                drawOval(Color.Black.copy(alpha = 0.38f), topLeft = Offset(18f, 89f), size = Size(124f, 6f))
                drawLine(Color(0xFFF4C9D6), Offset(6f, 91f), Offset(154f, 91f), strokeWidth = 1.6f)

                if (spec.hasBar) {
                    drawLine(Color(0xFFECE6E8), Offset(70f, 18f), Offset(108f, 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                }

                val s = lerpOffset(spec.start.s, spec.end.s, f)
                val e = lerpOffset(spec.start.e, spec.end.e, f)
                val w = lerpOffset(spec.start.w, spec.end.w, f)
                val h = lerpOffset(spec.start.h, spec.end.h, f)
                val k = lerpOffset(spec.start.k, spec.end.k, f)
                val a = lerpOffset(spec.start.a, spec.end.a, f)
                val t = lerpOffset(spec.start.t, spec.end.t, f)
                val hd = lerpOffset(spec.start.hd, spec.end.hd, f)
                val sh = lerpOffset(h, k, 0.55f)

                drawArtLimb(h, k, 17f, 12f, skin, outline)
                drawArtLimb(k, a, 11f, 7f, skin, outline)
                drawArtLimb(a, t, 8f, 7f, shoe, shoe)
                drawArtLimb(h, sh, 18.5f, 16f, shorts, outline)
                drawArtLimb(s, h, 23f, 17f, skin, outline)
                drawArtLimb(s, e, 11f, 9f, skin, outline)
                drawArtLimb(e, w, 9f, 6.5f, skin, outline)
                drawArtLimb(w, Offset(w.x + 8f, w.y + 1f), 6.5f, 5f, skin, outline)
                drawArtLimb(s, hd, 8f, 7f, skin, outline)

                // Head
                drawCircle(outline, radius = 9.3f, center = hd)
                drawCircle(skin, radius = 8.4f, center = hd)
                drawArc(
                    color = Color(0xFF1D1013),
                    startAngle = 175f,
                    sweepAngle = 165f,
                    useCenter = true,
                    topLeft = Offset(hd.x - 8.4f, hd.y - 8.4f),
                    size = Size(16.8f, 16.8f),
                )
                drawCircle(Color(0xFF1D1013), radius = 1f, center = Offset(hd.x + 4.2f, hd.y - 1f))
            }
        }
        Text(
            text = (if (paused) "PAUSED · " else "") + phaseLabel.uppercase(),
            color = Color(0xFFF8DCE4),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun ReferenceFormCanvas(
    kind: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(160f / 100f)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF4A1424), Color(0xFF1A0710)),
                    radius = 450f,
                ),
            )
            .border(1.dp, Color(0x22FFC8D7), shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = minOf(size.width / 160f, size.height / 100f)
            val ox = (size.width - 160f * scale) / 2f
            val oy = (size.height - 100f * scale) / 2f
            withTransform({
                translate(ox, oy)
                scale(scale, scale, Offset.Zero)
            }) {
                val skin = Color(0xFFC98A63)
                val outline = Color(0xFF4A2216)
                val floor = Color(0xFFF4C9D6)
                val accent = Color(0xFFE0507A)

                if (kind !in listOf("front_lever", "retract", "protract")) {
                    drawLine(floor, Offset(6f, 91f), Offset(154f, 91f), strokeWidth = 1.6f)
                }

                when (kind) {
                    "plank" -> {
                        drawArtLimb(pt(24f, 84f), pt(44f, 78f), 11f, 7f, skin, outline)
                        drawArtLimb(pt(44f, 78f), pt(66f, 72f), 17f, 12f, skin, outline)
                        drawArtLimb(pt(66f, 72f), pt(108f, 62f), 22f, 17f, skin, outline)
                        drawArtLimb(pt(108f, 62f), pt(108f, 84f), 11f, 9f, skin, outline)
                        drawArtLimb(pt(108f, 84f), pt(134f, 85f), 9f, 7f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(127f, 50f))
                        drawLine(floor, pt(18f, 80f), pt(124f, 50f), strokeWidth = 1f)
                    }
                    "elbow_lever" -> {
                        drawArtLimb(pt(24f, 56f), pt(44f, 54f), 11f, 7f, skin, outline)
                        drawArtLimb(pt(44f, 54f), pt(68f, 54f), 16f, 12f, skin, outline)
                        drawArtLimb(pt(68f, 54f), pt(106f, 52f), 22f, 16f, skin, outline)
                        drawArtLimb(pt(106f, 52f), pt(88f, 66f), 11f, 9f, skin, outline)
                        drawArtLimb(pt(88f, 66f), pt(104f, 84f), 9f, 7f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(125f, 42f))
                    }
                    "planche" -> {
                        drawArtLimb(pt(22f, 44f), pt(66f, 44f), 15f, 7f, skin, outline)
                        drawArtLimb(pt(66f, 44f), pt(106f, 44f), 22f, 16f, skin, outline)
                        drawArtLimb(pt(106f, 48f), pt(108f, 84f), 11f, 7f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(126f, 34f))
                    }
                    "front_lever" -> {
                        drawLine(Color(0xFFECE6E8), pt(88f, 16f), pt(124f, 16f), strokeWidth = 4f, cap = StrokeCap.Round)
                        drawArtLimb(pt(22f, 52f), pt(66f, 52f), 15f, 7f, skin, outline)
                        drawArtLimb(pt(66f, 52f), pt(104f, 52f), 22f, 16f, skin, outline)
                        drawArtLimb(pt(104f, 50f), pt(106f, 16f), 11f, 6f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(124f, 52f))
                    }
                    "lsit" -> {
                        drawArtLimb(pt(70f, 68f), pt(98f, 68f), 15f, 11f, skin, outline)
                        drawArtLimb(pt(98f, 68f), pt(124f, 68f), 11f, 7f, skin, outline)
                        drawArtLimb(pt(70f, 46f), pt(70f, 68f), 22f, 16f, skin, outline)
                        drawArtLimb(pt(70f, 46f), pt(70f, 88f), 11f, 7f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(76f, 28f))
                    }
                    "handstand" -> {
                        drawArtLimb(pt(80f, 4f), pt(80f, 32f), 15f, 8f, skin, outline)
                        drawArtLimb(pt(80f, 32f), pt(80f, 56f), 24f, 16f, skin, outline)
                        drawArtLimb(pt(80f, 58f), pt(80f, 90f), 11f, 7f, skin, outline)
                        drawCircle(skin, radius = 8f, center = pt(90f, 70f))
                    }
                    "retract", "protract" -> {
                        // Back view torso + animated-style scapula arrows
                        drawArtLimb(pt(80f, 36f), pt(80f, 84f), 64f, 40f, skin, outline)
                        drawArtLimb(pt(52f, 42f), pt(44f, 86f), 13f, 9f, skin, outline)
                        drawArtLimb(pt(108f, 42f), pt(116f, 86f), 13f, 9f, skin, outline)
                        drawCircle(skin, radius = 9f, center = pt(80f, 18f))
                        val spread = if (kind == "retract") 5f else 15f
                        drawRoundRect(
                            color = accent.copy(alpha = 0.85f),
                            topLeft = Offset(80f - spread - 10f, 42f),
                            size = Size(10f, 24f),
                        )
                        drawRoundRect(
                            color = accent.copy(alpha = 0.85f),
                            topLeft = Offset(80f + spread, 42f),
                            size = Size(10f, 24f),
                        )
                        // Direction arrows
                        val leftStart = if (kind == "retract") pt(46f, 56f) else pt(64f, 56f)
                        val leftEnd = if (kind == "retract") pt(64f, 56f) else pt(46f, 56f)
                        val rightStart = if (kind == "retract") pt(114f, 56f) else pt(96f, 56f)
                        val rightEnd = if (kind == "retract") pt(96f, 56f) else pt(114f, 56f)
                        drawLine(floor, leftStart, leftEnd, strokeWidth = 2.4f, cap = StrokeCap.Round)
                        drawLine(floor, rightStart, rightEnd, strokeWidth = 2.4f, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}
