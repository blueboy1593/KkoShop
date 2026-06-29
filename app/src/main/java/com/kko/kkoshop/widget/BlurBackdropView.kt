package com.kko.kkoshop.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View

/**
 * A blurred gradient backdrop that picks its blur implementation by API level:
 *
 *  - API 31+  : [RenderEffect] applied via [setRenderEffect]. Runs on the GPU
 *               RenderThread, off the main thread.
 *  - API < 31 : [RenderScriptBlur] on a down-scaled bitmap, drawn directly.
 *
 * The view is meant to sit *behind* the home banner ViewPager2. As the pager scrolls,
 * the host calls [setBannerColors] with the interpolated colors of the current/next
 * page, producing a blur cross-fade — the exact effect that motivated choosing
 * ViewPager2 (its onPageScrolled offset) over a RecyclerView + SnapHelper.
 *
 * Frame throttling mirrors the "dynamic throttle" tactic: the legacy path stays at a
 * cheap ~10fps until [setHighQuality] is flipped on after the first frame / TTI.
 */
class BlurBackdropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    /** Human-readable backend, surfaced in the UI so you can see which path ran. */
    val backendName: String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "RenderEffect (API 31+)"
        else "RenderScript (API < 31)"

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val drawRect = RectF()

    private var colorStart = 0xFF2E7CF6.toInt()
    private var colorEnd = 0xFF1B4FD0.toInt()
    private var blurRadius = 22f
    private var renderEffectApplied = false

    // Legacy (<31) state.
    private val legacyBlur by lazy { RenderScriptBlur(context.applicationContext) }
    private var legacyBitmap: Bitmap? = null
    private var lastLegacyRenderMs = 0L
    private var highQuality = false

    fun setBannerColors(start: Int, end: Int) {
        colorStart = start
        colorEnd = end
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            invalidate() // RenderEffect re-blurs the freshly drawn gradient on the GPU.
        } else {
            renderLegacyThrottled()
        }
    }

    /** After the first frame / TTI the host bumps quality from ~10fps to ~60fps. */
    fun setHighQuality(enabled: Boolean) {
        highQuality = enabled
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        applyRenderEffectIfNeeded()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        drawRect.set(0f, 0f, w.toFloat(), h.toFloat())
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            renderLegacyThrottled(force = true)
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Draw a sharp gradient; setRenderEffect blurs the view's output downstream.
            paint.shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                colorStart, colorEnd, Shader.TileMode.CLAMP,
            )
            canvas.drawRect(drawRect, paint)
            paint.shader = null
        } else {
            legacyBitmap?.let { canvas.drawBitmap(it, null, drawRect, paint) }
        }
    }

    private fun applyRenderEffectIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !renderEffectApplied) {
            setRenderEffect(
                RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP),
            )
            renderEffectApplied = true
        }
    }

    private fun renderLegacyThrottled(force: Boolean = false) {
        if (width == 0 || height == 0) return
        val now = SystemClock.elapsedRealtime()
        val intervalMs = if (highQuality) 16L else 100L // 60fps vs ~10fps
        if (!force && now - lastLegacyRenderMs < intervalMs) return
        lastLegacyRenderMs = now

        // Blur a heavily down-scaled gradient — cheap, and detail is lost to blur anyway.
        val scale = 8
        val w = (width / scale).coerceAtLeast(1)
        val h = (height / scale).coerceAtLeast(1)
        val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(src)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            colorStart, colorEnd, Shader.TileMode.CLAMP,
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

        legacyBitmap = legacyBlur.blur(src, blurRadius)
        src.recycle()
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            legacyBlur.destroy()
        }
    }
}
