package com.ishara.app.core

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.ishara.app.data.GestureAction
import com.ishara.app.data.SensitivityLevel
import com.ishara.app.data.SideEdge
import kotlin.math.abs

/**
 * Feature 5: Side Deck floating edge panel overlay.
 * Adds a thin invisible swipe strip on the left or right edge of the screen.
 * Swiping inward opens a sleek dark floating panel containing Torch, Screenshot,
 * Lock Screen, and up to 8 user-selected favourite apps. Tapping outside closes it.
 */
class SideDeckOverlayManager(
    private val context: Context,
    private val actionExecutor: ActionExecutor,
    private val isBlockedByPocket: () -> Boolean
) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var stripView: View? = null
    private var panelScrimView: FrameLayout? = null

    private var isEnabled = false
    private var edge = SideEdge.RIGHT
    private var stripWidthDp = 18
    private var sensitivity = SensitivityLevel.MEDIUM
    private var favouriteApps: List<String> = emptyList()

    fun updateConfig(
        enabled: Boolean,
        edge: SideEdge,
        widthDp: Int,
        sensitivity: SensitivityLevel,
        apps: List<String>
    ) {
        this.isEnabled = enabled
        this.edge = edge
        this.stripWidthDp = widthDp.coerceIn(8, 36)
        this.sensitivity = sensitivity
        this.favouriteApps = apps.take(8)

        mainHandler.post {
            if (enabled && PermissionHelper.canDrawOverlays(context)) {
                recreateStrip()
            } else {
                removeAllOverlays()
            }
        }
    }

    fun stop() {
        isEnabled = false
        mainHandler.post { removeAllOverlays() }
    }

    private fun removeAllOverlays() {
        dismissPanel()
        stripView?.let { v ->
            runCatching { windowManager.removeView(v) }
        }
        stripView = null
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun recreateStrip() {
        stripView?.let { v ->
            runCatching { windowManager.removeView(v) }
        }
        stripView = null

        val widthPx = dp(stripWidthDp)
        val heightPx = (context.resources.displayMetrics.heightPixels * 0.56f).toInt()
        val gravity = if (edge == SideEdge.RIGHT) {
            Gravity.END or Gravity.CENTER_VERTICAL
        } else {
            Gravity.START or Gravity.CENTER_VERTICAL
        }

        val params = WindowManager.LayoutParams(
            widthPx,
            heightPx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
        }

        val thresholdPx = when (sensitivity) {
            SensitivityLevel.LOW -> dp(52)
            SensitivityLevel.MEDIUM -> dp(32)
            SensitivityLevel.HIGH -> dp(18)
        }

        val view = View(context).apply {
            // Nearly invisible strip so the user's screen stays clean
            setBackgroundColor(Color.argb(1, 45, 212, 191))
            var startX = 0f
            var startY = 0f
            var triggered = false

            setOnTouchListener { _, event ->
                if (!isEnabled || isBlockedByPocket()) return@setOnTouchListener false
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        startY = event.rawY
                        triggered = false
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (!triggered) {
                            val dx = event.rawX - startX
                            val dy = abs(event.rawY - startY)
                            val inward = if (edge == SideEdge.RIGHT) -dx else dx
                            if (inward >= thresholdPx && inward > dy * 1.15f) {
                                triggered = true
                                HapticHelper.tick(context, 30L, 150)
                                showPanel()
                            }
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        triggered = false
                        true
                    }
                    else -> false
                }
            }
        }

        runCatching {
            windowManager.addView(view, params)
            stripView = view
        }
    }

    private fun showPanel() {
        if (panelScrimView != null || !PermissionHelper.canDrawOverlays(context)) return

        val scrim = FrameLayout(context).apply {
            setBackgroundColor(Color.argb(120, 4, 6, 10))
            setOnClickListener { dismissPanel() }
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val pad = dp(16)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#F0131823"))
                setStroke(dp(1), Color.parseColor("#442DD4BF"))
            }
            elevation = dp(12).toFloat()
            // Consume clicks inside the card so only outside taps dismiss
            setOnClickListener { }
        }

        // Header
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(makeText("سائیڈ ڈیک", 16f, Color.parseColor("#F1F5F9"), bold = true))
        titleCol.addView(makeText("Side Deck", 11f, Color.parseColor("#94A3B8")))
        header.addView(titleCol)

        val closeBtn = makeText("✕", 16f, Color.parseColor("#94A3B8"), bold = true).apply {
            setPadding(dp(10), dp(4), dp(6), dp(4))
            setOnClickListener { dismissPanel() }
        }
        header.addView(closeBtn)
        card.addView(header)

        // Quick tools row: Torch, Screenshot, Lock Screen
        val quickRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }
        quickRow.addView(
            makeQuickActionButton("ٹارچ", "Torch", "⚡") {
                dismissPanel()
                actionExecutor.execute(GestureAction.TORCH)
            }
        )
        quickRow.addView(
            makeQuickActionButton("شاٹ", "Shot", "⌑", marginStartDp = 8) {
                dismissPanel()
                actionExecutor.execute(GestureAction.SCREENSHOT)
            }
        )
        quickRow.addView(
            makeQuickActionButton("لاک", "Lock", "◈", marginStartDp = 8) {
                dismissPanel()
                actionExecutor.execute(GestureAction.LOCK_SCREEN)
            }
        )
        card.addView(quickRow)

        // Favourite apps grid (up to 8 apps in 4 columns)
        val divider = View(context).apply {
            setBackgroundColor(Color.parseColor("#243044"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply { bottomMargin = dp(12) }
        }
        card.addView(divider)

        if (favouriteApps.isEmpty()) {
            val emptyText = makeText(
                "اشارہ کی سیٹنگز میں 8 پسندیدہ ایپس منتخب کریں\nChoose up to 8 apps in Side Deck settings",
                12f,
                Color.parseColor("#94A3B8")
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(14), dp(8), dp(10))
            }
            card.addView(emptyText)
        } else {
            val grid = GridLayout(context).apply {
                columnCount = 4
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            favouriteApps.take(8).forEach { pkg ->
                grid.addView(makeAppTile(pkg))
            }
            card.addView(grid)
        }

        val cardWidth = dp(284).coerceAtMost(context.resources.displayMetrics.widthPixels - dp(32))
        val cardParams = FrameLayout.LayoutParams(
            cardWidth,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = (if (edge == SideEdge.RIGHT) Gravity.END else Gravity.START) or Gravity.CENTER_VERTICAL
            setMargins(dp(12), dp(16), dp(12), dp(16))
        }
        scrim.addView(card, cardParams)

        val windowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        card.alpha = 0f
        card.translationX = if (edge == SideEdge.RIGHT) dp(36).toFloat() else -dp(36).toFloat()

        runCatching {
            windowManager.addView(scrim, windowParams)
            panelScrimView = scrim
            card.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(180L)
                .start()
        }
    }

    private fun dismissPanel() {
        val view = panelScrimView ?: return
        panelScrimView = null
        runCatching { windowManager.removeView(view) }
    }

    private fun makeQuickActionButton(
        urdu: String,
        english: String,
        symbol: String,
        marginStartDp: Int = 0,
        onClick: () -> Unit
    ): View {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(10), dp(6), dp(10))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(Color.parseColor("#1D2638"))
                setStroke(dp(1), Color.parseColor("#332DD4BF"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(marginStartDp)
            }
            addView(makeText(symbol, 16f, Color.parseColor("#2DD4BF"), bold = true))
            addView(makeText(urdu, 12f, Color.parseColor("#F1F5F9"), bold = true).apply {
                setPadding(0, dp(3), 0, 0)
            })
            addView(makeText(english, 10f, Color.parseColor("#94A3B8")))
            setOnClickListener {
                HapticHelper.tick(context, 25L, 120)
                onClick()
            }
        }
    }

    private fun makeAppTile(packageName: String): View {
        val label = InstalledAppsLoader.getAppLabel(context, packageName)
        val iconDrawable = InstalledAppsLoader.getAppIcon(context, packageName)
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(4), dp(8), dp(4), dp(8))
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }

            val iconView = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
                scaleType = ImageView.ScaleType.FIT_CENTER
                if (iconDrawable != null) {
                    setImageDrawable(iconDrawable)
                }
            }
            addView(iconView)

            val nameView = makeText(label, 10f, Color.parseColor("#E2E8F0")).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, 0)
            }
            addView(nameView)

            setOnClickListener {
                HapticHelper.tick(context, 25L, 120)
                dismissPanel()
                val launch = context.packageManager.getLaunchIntentForPackage(packageName)
                if (launch != null) {
                    launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(launch) }
                } else {
                    Toast.makeText(
                        context,
                        "ایپ نہیں ملی / App not found",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun makeText(
        text: String,
        sizeSp: Float,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(context).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_HORIZONTAL
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
}
