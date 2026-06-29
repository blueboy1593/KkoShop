package com.kko.kkoshop.widget

import android.content.Context
import android.graphics.Bitmap
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur

/**
 * Legacy blur path for API < 31 (or devices without hardware acceleration).
 *
 * RenderScript manipulates pixel data directly and — unlike RenderEffect — does not
 * guarantee hardware acceleration. The framework RenderScript APIs are deprecated but
 * still present in android.jar, which is why this whole file is @Suppress("DEPRECATION").
 * ScriptIntrinsicBlur caps the radius at 25.
 */
@Suppress("DEPRECATION")
class RenderScriptBlur(context: Context) {

    private val rs = RenderScript.create(context)
    private val intrinsic = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))

    fun blur(source: Bitmap, radius: Float): Bitmap {
        val output = Bitmap.createBitmap(
            source.width,
            source.height,
            source.config ?: Bitmap.Config.ARGB_8888,
        )
        val input = Allocation.createFromBitmap(rs, source)
        val out = Allocation.createFromBitmap(rs, output)
        intrinsic.setRadius(radius.coerceIn(1f, 25f))
        intrinsic.setInput(input)
        intrinsic.forEach(out)
        out.copyTo(output)
        input.destroy()
        out.destroy()
        return output
    }

    fun destroy() {
        intrinsic.destroy()
        rs.destroy()
    }
}
