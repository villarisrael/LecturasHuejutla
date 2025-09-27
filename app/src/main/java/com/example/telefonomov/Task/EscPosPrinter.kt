package com.example.telefonomov.Task

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import java.io.OutputStream

class EscPosPrinter() {

    fun printImage(bitmap: Bitmap) : ByteArray{
        val width = 200
        val height = 100
        val bytes = bitmapToEscPos(width, height, bitmap)
        return bytes
    }

    private fun bitmapToEscPos(width: Int, height: Int, bitmap: Bitmap): ByteArray {
        val command = mutableListOf<Byte>()



        command.add(0x1D)
        command.add(0x76)
        command.add(0x30)
        command.add(0x01) // Justificado al centro

        command.add((width / 8).toByte())
        command.add(height.toByte())

        for (y in 0 until height) {
            for (x in 0 until width step 8) {
                var byte = 0
                for (bit in 0 until 8) {
                    val pixelX = x + bit
                    if (pixelX < width) {
                        val pixel = bitmap.getPixel(pixelX, y)
                        if (Color.red(pixel) < 128) {
                            byte = byte or (1 shl (7 - bit))
                        }
                    }
                }
                command.add(byte.toByte())
            }
        }

        return command.toByteArray()
    }
}
