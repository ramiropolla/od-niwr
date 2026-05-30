package com.odniwr.colorstudy

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

object WallpaperRenderer {

    fun render(study: ColorStudy, width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()

        canvas.drawColor(Color.BLACK)

        val size = minOf(width, height).toFloat()
        val offsetX = (width - size) / 2f
        val offsetY = (height - size) / 2f
        val rows = study.colors.size
        val cols = study.colors[0].size
        val cellW = size / cols
        val cellH = size / rows

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                paint.color = study.colors[row][col]
                canvas.drawRect(
                    offsetX + col * cellW,
                    offsetY + row * cellH,
                    offsetX + (col + 1) * cellW,
                    offsetY + (row + 1) * cellH,
                    paint
                )
            }
        }

        return bitmap
    }
}
