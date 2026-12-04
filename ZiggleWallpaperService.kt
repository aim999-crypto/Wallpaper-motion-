package com.example.ziggle

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.sin

class ZiggleWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = ZiggleEngine()

    inner class ZiggleEngine : Engine(), SensorEventListener {
        private val sensors = getSystemService(SENSOR_SERVICE) as SensorManager
        private val gyro = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        private var offsetX = 0f
        private var offsetY = 0f
        private var wobble = 0f
        private var bitmap: Bitmap? = null
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private var visible = false
        private var startTime = System.currentTimeMillis()

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            if (visible) {
                bitmap?.recycle()
                bitmap = BitmapFactory.decodeFile(java.io.File(filesDir, "wallpaper.jpg").absolutePath)
                gyro?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
                drawFrame()
            } else {
                sensors.unregisterListener(this)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            sensors.unregisterListener(this)
            super.onSurfaceDestroyed(holder)
        }

        override fun onSensorChanged(event: SensorEvent) {
            // Clamp sensor response for a calm, comfortable parallax effect.
            offsetX = (offsetX * 0.82f + event.values[1] * 7f * 0.18f).coerceIn(-28f, 28f)
            offsetY = (offsetY * 0.82f - event.values[0] * 7f * 0.18f).coerceIn(-28f, 28f)
            wobble = (wobble + event.values[1] * 0.025f).coerceIn(-0.18f, 0.18f)
            drawFrame()
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private fun drawFrame() {
            if (!visible) return
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val w = canvas.width.toFloat()
                    val h = canvas.height.toFloat()
                    canvas.drawColor(android.graphics.Color.BLACK)
                    val bmp = bitmap
                    if (bmp != null && !bmp.isRecycled) {
                        val scale = maxOf(w / bmp.width, h / bmp.height) * 1.12f
                        val dw = bmp.width * scale
                        val dh = bmp.height * scale
                        val left = (w - dw) / 2f + offsetX
                        val top = (h - dh) / 2f + offsetY
                        val dest = RectF(left, top, left + dw, top + dh)
                        canvas.save()
                        canvas.rotate((wobble * 18f), w / 2f, h / 2f)
                        canvas.drawBitmap(bmp, null, dest, paint)
                        canvas.restore()
                    } else {
                        paint.color = android.graphics.Color.WHITE
                        paint.textSize = 42f
                        canvas.drawText("Choose a photo in Ziggle", 35f, h / 2f, paint)
                        paint.color = android.graphics.Color.WHITE
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas)
            }
        }

        override fun onDestroy() {
            sensors.unregisterListener(this)
            bitmap?.recycle()
            bitmap = null
            super.onDestroy()
        }
    }
}
