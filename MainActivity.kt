package com.example.ziggle

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {
    private val pickImage = 1001
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
        }
        status = TextView(this).apply {
            text = "Choose a photo, then set Ziggle as your live wallpaper.\n\nEffects: 3D Gyroscope + Wobble"
            textSize = 18f
        }
        val choose = Button(this).apply {
            text = "Choose wallpaper photo"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "image/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(intent, pickImage)
            }
        }
        val set = Button(this).apply {
            text = "Preview / Set Live Wallpaper"
            setOnClickListener { openWallpaperPicker() }
        }
        layout.addView(status)
        layout.addView(choose)
        layout.addView(set)
        setContentView(layout)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickImage && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.openInputStream(uri).use { input ->
                    if (input == null) throw IllegalStateException("Cannot open image")
                    File(filesDir, "wallpaper.jpg").outputStream().use { output -> input.copyTo(output) }
                }
                val bitmap = BitmapFactory.decodeFile(File(filesDir, "wallpaper.jpg").absolutePath)
                status.text = if (bitmap != null) "Photo saved. Tap Preview / Set Live Wallpaper." else "Could not read that image."
                bitmap?.recycle()
            } catch (e: Exception) {
                Toast.makeText(this, "Could not import image: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openWallpaperPicker() {
        val image = File(filesDir, "wallpaper.jpg")
        if (!image.exists()) {
            Toast.makeText(this, "Choose a photo first", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, ZiggleWallpaperService::class.java))
        }
        startActivity(intent)
    }
}
