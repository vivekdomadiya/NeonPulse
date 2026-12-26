package com.vivekdomadiya.neonpulse

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var canvasView: NeonCanvasView
    private lateinit var statsView: TextView
    private lateinit var modeBtn: TextView
    private lateinit var gravityBtn: TextView

    private val density by lazy { resources.displayMetrics.density }
    private fun dp(value: Int): Int = (value * density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw edge-to-edge on modern Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }

        val root = FrameLayout(this)

        canvasView = NeonCanvasView(this)
        root.addView(
            canvasView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // Top HUD pill
        val topHud = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBackground("#66101633", "#4400E5FF", 24f)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }

        val titleView = TextView(this).apply {
            text = "NEONPULSE"
            setTextColor(Color.parseColor("#00E5FF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.14f
        }

        val divider = View(this).apply {
            setBackgroundColor(Color.parseColor("#44FFFFFF"))
        }

        statsView = TextView(this).apply {
            text = "0 FPS  •  0 OBJ  •  0 TAPS"
            setTextColor(Color.parseColor("#DCE6FF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.MONOSPACE
        }

        topHud.addView(titleView)
        topHud.addView(
            divider,
            LinearLayout.LayoutParams(dp(1), dp(14)).apply {
                leftMargin = dp(12)
                rightMargin = dp(12)
            }
        )
        topHud.addView(statsView)

        val topParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        ).apply {
            topMargin = dp(48)
        }
        root.addView(topHud, topParams)

        // Bottom control bar
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = pillBackground("#70101633", "#33FFFFFF", 28f)
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }

        modeBtn = createChip("Ripples", "#00E5FF") {
            val newMode = canvasView.cycleMode()
            modeBtn.text = newMode.label
        }

        gravityBtn = createChip("Grav: ON", "#00FFA3") {
            val on = canvasView.toggleGravity()
            gravityBtn.text = if (on) "Grav: ON" else "Grav: OFF"
            gravityBtn.setTextColor(
                Color.parseColor(if (on) "#00FFA3" else "#9BA6C4")
            )
        }

        val pulseBtn = createChip("Pulse", "#FF2E93") {
            canvasView.triggerPulse()
        }

        val clearBtn = createChip("Clear", "#E6ECFF") {
            canvasView.clearCanvas()
        }

        bottomBar.addView(modeBtn)
        bottomBar.addView(gravityBtn)
        bottomBar.addView(pulseBtn)
        bottomBar.addView(clearBtn)

        val bottomParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        ).apply {
            bottomMargin = dp(32)
        }
        root.addView(bottomBar, bottomParams)

        // Respect system bar / display cutout insets
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener { _, insets ->
                val bars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                topParams.topMargin = bars.top + dp(14)
                topHud.layoutParams = topParams
                bottomParams.bottomMargin = bars.bottom + dp(18)
                bottomBar.layoutParams = bottomParams
                insets
            }
        }

        canvasView.onStatsListener = { fps, active, taps ->
            statsView.text = "$fps FPS  •  $active OBJ  •  $taps TAPS"
        }

        setContentView(root)
    }

    private fun createChip(label: String, textColorHex: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.parseColor(textColorHex))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = pillBackground("#22FFFFFF", "#00000000", 20f)
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }
        }
    }

    private fun pillBackground(fillHex: String, strokeHex: String, radiusDp: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp * density
            setColor(Color.parseColor(fillHex))
            setStroke(dp(1), Color.parseColor(strokeHex))
        }
    }
}
