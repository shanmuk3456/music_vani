package com.vani.music.playback

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.vani.music.R
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.repository.PlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Pure-Kotlin visibility state helper for the Global Live Notch overlay (unit-testable).
 */
object LiveNotchOverlayVisibility {
    fun shouldShowGlobalOverlay(
        hasOverlayPermission: Boolean,
        liveNotchEnabled: Boolean,
        isAppInForeground: Boolean,
        isDismissedByUser: Boolean,
        hasActiveTrack: Boolean = true
    ): Boolean = hasOverlayPermission && liveNotchEnabled && !isAppInForeground && !isDismissedByUser && hasActiveTrack
}

/**
 * Pure-Kotlin vertical position calculator for WindowManager overlays using FLAG_LAYOUT_IN_SCREEN
 * (where y=0 is the physical top edge of the display, so statusBarHeight is never added twice).
 */
object LiveNotchPositionCalculator {
    fun computeSafeTopY(
        cutoutTopInsetPx: Int,
        cutoutBoundingBottomPx: Int,
        statusBarHeightPx: Int,
        gapPx: Int
    ): Int {
        val anchorBottom = maxOf(cutoutBoundingBottomPx, cutoutTopInsetPx)
        return if (anchorBottom > 0) {
            anchorBottom + gapPx
        } else {
            statusBarHeightPx.coerceAtLeast(0) + gapPx
        }
    }
}

object LiveNotchOverlayBridge {
    val isAppInForeground = MutableStateFlow(true)
    val isLiveNotchEnabled = MutableStateFlow(true)
    val isDismissedByUser = MutableStateFlow(false)
    val hasOverlayPermission = MutableStateFlow(false)

    fun refreshOverlayPermission(granted: Boolean) {
        hasOverlayPermission.value = granted
    }

    fun onAppForeground() {
        isAppInForeground.value = true
        isDismissedByUser.value = false
    }

    fun onAppBackground() {
        isAppInForeground.value = false
    }
}

/**
 * Manages the global floating Live Notch pill via WindowManager (TYPE_APPLICATION_OVERLAY)
 * when VANI is in the background, regardless of whether playback is active or paused.
 */
class LiveNotchOverlayController(
    private val context: Context,
    private val playbackController: PlaybackController
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var rootView: LinearLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isExpanded = false
    private var collectJob: Job? = null
    private var latestPlayback = PlaybackUiState()

    fun start() {
        if (collectJob?.isActive == true) return
        LiveNotchOverlayBridge.refreshOverlayPermission(Settings.canDrawOverlays(context))
        collectJob = scope.launch {
            combine(
                LiveNotchOverlayBridge.isAppInForeground,
                LiveNotchOverlayBridge.isLiveNotchEnabled,
                LiveNotchOverlayBridge.isDismissedByUser,
                LiveNotchOverlayBridge.hasOverlayPermission,
                playbackController.observePlaybackState()
            ) { inFg, enabled, dismissed, _, playback ->
                latestPlayback = playback
                val granted = Settings.canDrawOverlays(context)
                LiveNotchOverlayBridge.refreshOverlayPermission(granted)
                LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                    hasOverlayPermission = granted,
                    liveNotchEnabled = enabled,
                    isAppInForeground = inFg,
                    isDismissedByUser = dismissed,
                    hasActiveTrack = playback.currentTrack != null
                )
            }.collect { shouldShow ->
                if (shouldShow) {
                    showOrUpdate()
                } else {
                    hide()
                }
            }
        }
    }

    fun stop() {
        collectJob?.cancel()
        collectJob = null
        hide()
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics
    ).toInt()

    private fun safeTopPx(): Int {
        val gap = dp(4)
        var cutoutInsetTop = 0
        var cutoutBoundingBottom = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cutout = runCatching {
                windowManager.currentWindowMetrics.windowInsets.displayCutout
            }.getOrNull()
            if (cutout != null) {
                cutoutInsetTop = cutout.safeInsetTop
                cutoutBoundingBottom = cutout.boundingRects.maxOfOrNull { it.bottom } ?: 0
            }
        }
        val resId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        val statusBarHeight = if (resId > 0) context.resources.getDimensionPixelSize(resId) else dp(32)
        return LiveNotchPositionCalculator.computeSafeTopY(
            cutoutTopInsetPx = cutoutInsetTop,
            cutoutBoundingBottomPx = cutoutBoundingBottom,
            statusBarHeightPx = statusBarHeight,
            gapPx = gap
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showOrUpdate() {
        if (rootView == null) {
            val initialY = safeTopPx()
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                x = 0
                y = initialY
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            val container = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#F20E0E12"))
                    cornerRadius = dp(24).toFloat()
                    setStroke(dp(1), Color.parseColor("#494454"))
                }
                setPadding(dp(12), dp(8), dp(12), dp(8))
            }

            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            var moved = false

            val gestureDetector = GestureDetector(
                context,
                object : GestureDetector.SimpleOnGestureListener() {
                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                        isExpanded = !isExpanded
                        renderContent(container)
                        return true
                    }

                    override fun onDoubleTap(e: MotionEvent): Boolean {
                        isExpanded = !isExpanded
                        renderContent(container)
                        return true
                    }
                }
            )

            container.setOnTouchListener { _, event ->
                gestureDetector.onTouchEvent(event)
                when (event.actionMasked) {
                    MotionEvent.ACTION_OUTSIDE -> {
                        if (isExpanded) {
                            isExpanded = false
                            renderContent(container)
                        }
                        false
                    }
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        startX = lp.x
                        startY = lp.y
                        moved = false
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                        if (moved) {
                            if (!isExpanded && dy > dp(18) && abs(dy) > abs(dx)) {
                                isExpanded = true
                                renderContent(container)
                                moved = false
                                return@setOnTouchListener true
                            } else if (isExpanded && dy < -dp(18) && abs(dy) > abs(dx)) {
                                isExpanded = false
                                renderContent(container)
                                moved = false
                                return@setOnTouchListener true
                            }
                            val dm = context.resources.displayMetrics
                            val minY = safeTopPx()
                            val maxY = (dm.heightPixels - dp(120)).coerceAtLeast(minY)
                            lp.x = (startX + dx).coerceIn(-dm.widthPixels / 3, dm.widthPixels / 3)
                            lp.y = (startY + dy).coerceIn(minY, maxY)
                            runCatching { windowManager.updateViewLayout(container, lp) }
                        }
                        true
                    }
                    MotionEvent.ACTION_UP -> true
                    else -> false
                }
            }

            renderContent(container)
            runCatching { windowManager.addView(container, lp) }
                .onSuccess {
                    layoutParams = lp
                    rootView = container
                }
        } else {
            rootView?.let { renderContent(it) }
        }
    }

    private fun renderContent(container: LinearLayout) {
        container.removeAllViews()
        val track = latestPlayback.currentTrack
        val isPlaying = latestPlayback.isPlaying

        if (!isExpanded) {
            // Compact Pill
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val pulseDot = View(context).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (isPlaying) Color.parseColor("#5DE6FF") else Color.parseColor("#958EA0"))
                }
            }
            row.addView(pulseDot, LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                marginEnd = dp(8)
            })
            val label = TextView(context).apply {
                text = if (track != null) {
                    "${track.title} · ${track.artist}"
                } else {
                    "Vani · Paused"
                }
                setTextColor(Color.parseColor("#E4E1E7"))
                textSize = 12f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = dp(180)
            }
            row.addView(label)

            val stateTag = TextView(context).apply {
                text = if (isPlaying) " ❚❚" else " ▶"
                setTextColor(Color.parseColor("#D0BCFF"))
                textSize = 11f
            }
            row.addView(stateTag)
            container.addView(row)
        } else {
            // Expanded Pill
            val headerRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val artView = ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                val bmp = track?.artworkUri?.let { uriStr ->
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                            BitmapFactory.decodeStream(it)
                        }
                    }.getOrNull()
                }
                if (bmp != null) {
                    setImageBitmap(bmp)
                } else {
                    setImageResource(R.drawable.art_nocturne_in_violet)
                }
            }
            headerRow.addView(artView, LinearLayout.LayoutParams(dp(40), dp(40)).apply {
                marginEnd = dp(10)
            })

            val infoCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
            }
            val titleTv = TextView(context).apply {
                text = track?.title ?: "No active track"
                setTextColor(Color.parseColor("#E4E1E7"))
                textSize = 14f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = dp(170)
            }
            val artistTv = TextView(context).apply {
                text = track?.artist ?: "Playback paused"
                setTextColor(Color.parseColor("#CBC3D7"))
                textSize = 12f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = dp(170)
            }
            infoCol.addView(titleTv)
            infoCol.addView(artistTv)
            headerRow.addView(infoCol)

            val dismissBtn = ImageButton(context).apply {
                setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
                setColorFilter(Color.parseColor("#958EA0"))
                background = null
                contentDescription = "Dismiss overlay"
                setOnClickListener {
                    isExpanded = false
                    LiveNotchOverlayBridge.isDismissedByUser.value = true
                }
            }
            headerRow.addView(dismissBtn, LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                marginStart = dp(8)
            })
            container.addView(headerRow)

            // Controls Row: Prev | Play/Pause | Next | Collapse
            val controlsRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, 0)
            }
            controlsRow.addView(makeControlBtn("⏮") {
                scope.launch { playbackController.skipPrevious() }
            })
            controlsRow.addView(makeControlBtn(if (isPlaying) "❚❚" else "▶", highlight = true) {
                scope.launch { playbackController.togglePlayPause() }
            })
            controlsRow.addView(makeControlBtn("⏭") {
                scope.launch { playbackController.skipNext() }
            })
            controlsRow.addView(makeControlBtn("⌃") {
                isExpanded = false
                renderContent(container)
            })
            container.addView(controlsRow)
        }
    }

    private fun makeControlBtn(symbol: String, highlight: Boolean = false, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = symbol
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(
                if (highlight) Color.parseColor("#3C0091") else Color.parseColor("#E4E1E7")
            )
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(
                    if (highlight) Color.parseColor("#D0BCFF") else Color.parseColor("#2A292E")
                )
            }
            val size = dp(34)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                marginStart = dp(6)
                marginEnd = dp(6)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun hide() {
        val view = rootView ?: return
        runCatching { windowManager.removeViewImmediate(view) }
        rootView = null
        layoutParams = null
        isExpanded = false
    }
}
