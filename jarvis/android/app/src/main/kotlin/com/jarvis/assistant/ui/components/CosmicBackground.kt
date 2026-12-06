package com.jarvis.assistant.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.jarvis.assistant.ui.theme.JarvisBg
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisGreen
import com.jarvis.assistant.ui.theme.LocalReducedMotion
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ambient particle network used behind the main surfaces.
 *
 * Deliberately restrained: low alpha, few nodes, no scanning lines or glitch
 * effects. Freezes when the app is backgrounded and when the user has asked
 * the system to remove animations.
 */
@Composable
fun CosmicBackground(modifier: Modifier = Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var resumed by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            resumed = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val reducedMotion = LocalReducedMotion.current

    val rng = remember { Random(42) }
    val nodes = remember {
        List(20) { _ ->
            Node(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = 0.015f + rng.nextFloat() * 0.03f,
                size = 1.2f + rng.nextFloat() * 2.0f,
                phase = rng.nextFloat() * 6.28f,
                cyan = rng.nextFloat() > 0.45f
            )
        }
    }

    if (resumed && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "cosmic")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(90000, easing = LinearEasing), RepeatMode.Restart),
            label = "drift"
        )
        CosmicCanvas(modifier, nodes, value)
    } else {
        CosmicCanvas(modifier, nodes, 0f)
    }
}

@Composable
private fun CosmicCanvas(modifier: Modifier, nodes: List<Node>, value: Float) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val linkRadius = (kotlin.math.sqrt(w * h) * 0.05f)
        val linkRadiusSq = linkRadius * linkRadius

        for (i in nodes.indices) {
            val n = nodes[i]
            val px = (n.x + sin((value * 0.01f + n.phase) * n.speed) * 0.08f) * w
            val py = (n.y + cos((value * 0.008f + n.phase) * n.speed) * 0.08f) * h
            val pulse = 0.55f + 0.45f * sin(value * 0.05f + n.phase)
            val color = if (n.cyan) JarvisCyan else JarvisGreen

            for (j in i + 1 until nodes.size) {
                val m = nodes[j]
                val qx = (m.x + sin((value * 0.01f + m.phase) * m.speed) * 0.08f) * w
                val qy = (m.y + cos((value * 0.008f + m.phase) * m.speed) * 0.08f) * h
                val dx = px - qx
                val dy = py - qy
                if (dx * dx + dy * dy < linkRadiusSq) {
                    drawLine(
                        color = JarvisCyan.copy(alpha = 0.10f),
                        start = Offset(px, py),
                        end = Offset(qx, qy),
                        strokeWidth = 1f
                    )
                }
            }

            drawCircle(
                color = color.copy(alpha = pulse * 0.35f),
                radius = n.size * pulse,
                center = Offset(px, py)
            )
        }

        drawCircle(
            color = JarvisCyan.copy(alpha = 0.035f),
            radius = w * 0.5f,
            center = Offset(w / 2f, h * 0.9f)
        )
        drawCircle(
            color = JarvisGreen.copy(alpha = 0.025f),
            radius = w * 0.35f,
            center = Offset(w / 2f, h * 0.92f)
        )
    }
}

@Composable
fun CosmicScreen(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(JarvisBg, Color(0xFF060D16), JarvisBg)
                )
            )
    ) {
        CosmicBackground()
        content()
    }
}

private data class Node(
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val phase: Float,
    val cyan: Boolean
)
