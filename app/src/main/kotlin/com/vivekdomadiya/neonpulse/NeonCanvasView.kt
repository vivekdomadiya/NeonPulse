package com.vivekdomadiya.neonpulse

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class NeonCanvasView(context: Context) : View(context) {

    enum class Mode(val label: String) {
        RIPPLES("Ripples"),
        FIREWORKS("Fireworks"),
        AURORA("Aurora")
    }

    private data class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var radius: Float,
        var color: Int,
        var alpha: Float,
        var decay: Float,
        var prevX: Float = x,
        var prevY: Float = y
    )

    private data class Ripple(
        var x: Float,
        var y: Float,
        var radius: Float,
        var maxRadius: Float,
        var strokeWidth: Float,
        var color: Int,
        var alpha: Float,
        var speed: Float
    )

    private data class Star(
        val nx: Float,
        val ny: Float,
        val radius: Float,
        val phase: Float,
        val speed: Float
    )

    private val palette = intArrayOf(
        Color.parseColor("#00E5FF"), // cyan
        Color.parseColor("#FF2E93"), // magenta
        Color.parseColor("#7C4DFF"), // violet
        Color.parseColor("#00FFA3"), // mint
        Color.parseColor("#FFD600"), // gold
        Color.parseColor("#FF6D00")  // neon orange
    )

    private val particles = ArrayList<Particle>(600)
    private val ripples = ArrayList<Ripple>(40)
    private val stars = List(65) {
        Star(
            nx = Random.nextFloat(),
            ny = Random.nextFloat(),
            radius = 1f + Random.nextFloat() * 2.2f,
            phase = Random.nextFloat() * (2f * PI.toFloat()),
            speed = 0.8f + Random.nextFloat() * 1.8f
        )
    }

    private val bgPaint = Paint()
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
    }
    private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(115, 210, 225, 255)
        textAlign = Paint.Align.CENTER
    }

    private var colorCursor = 0
    private var lastFrameNanos = 0L
    private var fpsTimerNanos = 0L
    private var frameCounter = 0
    private var elapsedSec = 0f
    private var hasInteracted = false
    private val density = context.resources.displayMetrics.density

    var mode: Mode = Mode.RIPPLES
        private set

    var gravityEnabled: Boolean = true
        private set

    var fps: Int = 0
        private set

    var tapCount: Int = 0
        private set

    val activeCount: Int
        get() = particles.size + ripples.size

    var onStatsListener: ((fps: Int, active: Int, taps: Int) -> Unit)? = null

    init {
        isFocusable = true
        isClickable = true
        hintPaint.textSize = 15f * density
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(
                Color.parseColor("#040510"),
                Color.parseColor("#0B0B26"),
                Color.parseColor("#071222")
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        if (!hasInteracted && w > 0 && h > 0) {
            spawnBurst(w * 0.5f, h * 0.45f, count = 28)
        }
    }

    fun cycleMode(): Mode {
        val all = Mode.values()
        mode = all[(mode.ordinal + 1) % all.size]
        return mode
    }

    fun toggleGravity(): Boolean {
        gravityEnabled = !gravityEnabled
        return gravityEnabled
    }

    fun clearCanvas() {
        particles.clear()
        ripples.clear()
        tapCount = 0
        hasInteracted = true
        onStatsListener?.invoke(fps, 0, tapCount)
        invalidate()
    }

    fun triggerPulse() {
        if (width <= 0 || height <= 0) return
        hasInteracted = true
        repeat(3) {
            val rx = width * (0.2f + Random.nextFloat() * 0.6f)
            val ry = height * (0.25f + Random.nextFloat() * 0.45f)
            spawnBurst(rx, ry, count = 36)
        }
        tapCount += 3
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    private fun nextColor(): Int {
        val c = palette[colorCursor % palette.size]
        colorCursor++
        return c
    }

    private fun spawnBurst(x: Float, y: Float, count: Int) {
        val baseColor = nextColor()
        when (mode) {
            Mode.RIPPLES -> {
                ripples.add(
                    Ripple(
                        x = x,
                        y = y,
                        radius = 12f * density,
                        maxRadius = (150f + Random.nextFloat() * 140f) * density,
                        strokeWidth = 3.5f * density,
                        color = baseColor,
                        alpha = 1f,
                        speed = (190f + Random.nextFloat() * 90f) * density
                    )
                )
                repeat(count / 2) {
                    val angle = Random.nextFloat() * 2f * PI.toFloat()
                    val spd = (90f + Random.nextFloat() * 260f) * density
                    particles.add(
                        Particle(
                            x = x,
                            y = y,
                            vx = cos(angle) * spd,
                            vy = sin(angle) * spd,
                            radius = (2.2f + Random.nextFloat() * 3.8f) * density,
                            color = if (Random.nextBoolean()) baseColor else nextColor(),
                            alpha = 1f,
                            decay = 0.75f + Random.nextFloat() * 0.7f
                        )
                    )
                }
            }

            Mode.FIREWORKS -> {
                val secondary = nextColor()
                ripples.add(
                    Ripple(
                        x = x,
                        y = y,
                        radius = 6f * density,
                        maxRadius = 105f * density,
                        strokeWidth = 2.5f * density,
                        color = baseColor,
                        alpha = 0.85f,
                        speed = 240f * density
                    )
                )
                repeat(count) { i ->
                    val angle = (2f * PI.toFloat() * i / count) + (Random.nextFloat() - 0.5f) * 0.25f
                    val spd = (140f + Random.nextFloat() * 360f) * density
                    particles.add(
                        Particle(
                            x = x,
                            y = y,
                            vx = cos(angle) * spd,
                            vy = sin(angle) * spd,
                            radius = (2.0f + Random.nextFloat() * 3.6f) * density,
                            color = if (i % 3 == 0) secondary else baseColor,
                            alpha = 1f,
                            decay = 0.55f + Random.nextFloat() * 0.45f
                        )
                    )
                }
            }

            Mode.AURORA -> {
                repeat(count / 2) {
                    val angle = Random.nextFloat() * 2f * PI.toFloat()
                    val spd = (40f + Random.nextFloat() * 110f) * density
                    particles.add(
                        Particle(
                            x = x,
                            y = y,
                            vx = cos(angle) * spd,
                            vy = sin(angle) * spd - 45f * density,
                            radius = (9f + Random.nextFloat() * 18f) * density,
                            color = baseColor,
                            alpha = 0.65f,
                            decay = 0.35f + Random.nextFloat() * 0.25f
                        )
                    )
                }
            }
        }
        trimPools()
    }

    private fun spawnTrail(x: Float, y: Float) {
        val c = palette[(colorCursor + (elapsedSec * 2f).toInt()) % palette.size]
        val count = if (mode == Mode.AURORA) 2 else 3
        repeat(count) {
            val spread = if (mode == Mode.AURORA) 50f else 115f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = (Random.nextFloat() - 0.5f) * spread * density,
                    vy = (Random.nextFloat() - 0.5f) * spread * density,
                    radius = if (mode == Mode.AURORA) {
                        (10f + Random.nextFloat() * 14f) * density
                    } else {
                        (2.2f + Random.nextFloat() * 3.4f) * density
                    },
                    color = c,
                    alpha = if (mode == Mode.AURORA) 0.55f else 0.95f,
                    decay = if (mode == Mode.AURORA) 0.45f else 1.05f
                )
            )
        }
        if (mode == Mode.RIPPLES && Random.nextFloat() < 0.16f) {
            ripples.add(
                Ripple(
                    x = x,
                    y = y,
                    radius = 8f * density,
                    maxRadius = 110f * density,
                    strokeWidth = 2.2f * density,
                    color = c,
                    alpha = 0.85f,
                    speed = 180f * density
                )
            )
        }
        trimPools()
    }

    private fun trimPools() {
        val maxParticles = 700
        if (particles.size > maxParticles) {
            particles.subList(0, particles.size - maxParticles).clear()
        }
        val maxRipples = 40
        if (ripples.size > maxRipples) {
            ripples.subList(0, ripples.size - maxRipples).clear()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        hasInteracted = true
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                spawnBurst(event.getX(idx), event.getY(idx), count = 42)
                tapCount++
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val px = event.getX(i)
                    val py = event.getY(i)
                    spawnTrail(px, py)
                }
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.elapsedRealtimeNanos()
        if (lastFrameNanos == 0L) {
            lastFrameNanos = now
            fpsTimerNanos = now
        }
        val dt = ((now - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNanos = now
        elapsedSec += dt

        frameCounter++
        if (now - fpsTimerNanos >= 400_000_000L) {
            fps = ((frameCounter * 1_000_000_000L) / (now - fpsTimerNanos)).toInt()
            frameCounter = 0
            fpsTimerNanos = now
            onStatsListener?.invoke(fps, activeCount, tapCount)
        }

        val w = width.toFloat()
        val h = height.toFloat()

        // Background gradient
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Twinkling starfield
        for (s in stars) {
            val twinkle = 0.25f + 0.55f * (0.5f + 0.5f * sin(elapsedSec * s.speed + s.phase))
            starPaint.alpha = (twinkle * 255).toInt()
            canvas.drawCircle(s.nx * w, s.ny * h, s.radius * density * 0.6f, starPaint)
        }

        // Expanding neon ripples
        val ripIt = ripples.iterator()
        while (ripIt.hasNext()) {
            val r = ripIt.next()
            r.radius += r.speed * dt
            val progress = r.radius / r.maxRadius
            r.alpha = (1f - progress).coerceAtLeast(0f)
            if (r.alpha <= 0.01f) {
                ripIt.remove()
                continue
            }
            ripplePaint.color = r.color
            ripplePaint.strokeWidth = r.strokeWidth * (0.35f + 0.65f * r.alpha)
            ripplePaint.alpha = (r.alpha * 220).toInt()
            canvas.drawCircle(r.x, r.y, r.radius, ripplePaint)

            // Inner soft halo
            ripplePaint.strokeWidth = r.strokeWidth * 2.8f * r.alpha
            ripplePaint.alpha = (r.alpha * 50).toInt()
            canvas.drawCircle(r.x, r.y, r.radius, ripplePaint)
        }

        // Particles update & draw
        val gravity = if (gravityEnabled && mode != Mode.AURORA) 420f * density else 0f
        val drag = if (mode == Mode.AURORA) 0.965f else 0.985f

        val pIt = particles.iterator()
        while (pIt.hasNext()) {
            val p = pIt.next()
            p.prevX = p.x
            p.prevY = p.y
            p.vy += gravity * dt
            p.vx *= drag
            p.vy *= drag
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.alpha -= p.decay * dt

            // Soft bounce on bottom floor when gravity is enabled
            if (gravityEnabled && p.y > h - p.radius) {
                p.y = h - p.radius
                p.vy *= -0.58f
                p.vx *= 0.85f
            }

            if (p.alpha <= 0.02f || p.x < -80f || p.x > w + 80f || p.y < -80f) {
                pIt.remove()
                continue
            }

            if (mode == Mode.AURORA) {
                val r = p.radius * (1.25f - p.alpha * 0.35f)
                val a = (p.alpha * 130).toInt().coerceIn(0, 255)
                glowPaint.shader = RadialGradient(
                    p.x, p.y, r,
                    Color.argb(a, Color.red(p.color), Color.green(p.color), Color.blue(p.color)),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(p.x, p.y, r, glowPaint)
            } else {
                val speed = hypot(p.vx, p.vy)
                if (speed > 45f * density) {
                    trailPaint.color = p.color
                    trailPaint.strokeWidth = p.radius * 1.15f
                    trailPaint.alpha = (p.alpha * 120).toInt().coerceIn(0, 255)
                    canvas.drawLine(p.prevX, p.prevY, p.x, p.y, trailPaint)
                }

                // Soft outer glow
                particlePaint.color = p.color
                particlePaint.alpha = (p.alpha * 70).toInt().coerceIn(0, 255)
                canvas.drawCircle(p.x, p.y, p.radius * 2.1f, particlePaint)

                // Crisp core
                particlePaint.alpha = (p.alpha * 255).toInt().coerceIn(0, 255)
                canvas.drawCircle(p.x, p.y, p.radius, particlePaint)
            }
        }

        if (!hasInteracted) {
            val pulse = (0.55f + 0.45f * sin(elapsedSec * 2.4f))
            hintPaint.alpha = (pulse * 165).toInt()
            canvas.drawText("Tap or drag anywhere", w * 0.5f, h * 0.58f, hintPaint)
        }

        postInvalidateOnAnimation()
    }
}
