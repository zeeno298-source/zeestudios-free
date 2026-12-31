package com.zeestudios.studio

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.View
import android.widget.*
import org.json.JSONArray

fun youtubeId(input: String): String? {
    return try {
        val u = Uri.parse(input.trim())
        if (u.scheme != "https" || u.userInfo != null) return null
        val parts = u.pathSegments
        val id = when (u.host?.lowercase()) {
            "youtu.be" -> parts.firstOrNull()
            "youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com" ->
                if (u.path == "/watch") u.getQueryParameter("v")
                else if (parts.size >= 2 && parts[0] in listOf("shorts","embed","live")) parts[1] else null
            else -> null
        }
        id?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{11}")) }
    } catch (_: Exception) { null }
}

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private val ids = mutableListOf<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val a = JSONArray(getPreferences(MODE_PRIVATE).getString("ids", "[]"))
            for (i in 0 until a.length()) {
                val id = a.getString(i)
                if (id.matches(Regex("[A-Za-z0-9_-]{11}")) && id !in ids) ids.add(id)
            }
        } catch (_: Exception) {}
        render()
    }
    private fun persist() {
        getPreferences(MODE_PRIVATE).edit().putString("ids", JSONArray(ids).toString()).apply()
    }
    private fun render() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setPadding(32,48,32,32)
            setBackgroundColor(Color.rgb(12,19,32))
        }
        scroll.addView(root); setContentView(scroll)
        fun label(text: String, size: Float) {
            root.addView(TextView(this).apply { this.text = text; textSize = size; setTextColor(Color.WHITE); setPadding(0,12,0,12) })
        }
        val cover = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "London after dark"
            try { assets.open("arcade/assets/tower-bridge.webp").use { setImageBitmap(android.graphics.BitmapFactory.decodeStream(it)) } } catch (_: Exception) {}
        }
        root.addView(cover, LinearLayout.LayoutParams(-1, (180 * resources.displayMetrics.density).toInt()))
        label("ZEESTUDIOS", 14f)
        label("Your screen. Your downtime.", 32f)
        label("Save YouTube links for parked viewing.", 16f)
        root.addView(Button(this).apply {
            text = "Zee Arcade · 3 games"
            setOnClickListener { startActivity(Intent(this@MainActivity, ArcadeActivity::class.java)) }
        })
        val input = EditText(this).apply { hint = "Paste HTTPS YouTube link"; setSingleLine() }
        root.addView(input)
        root.addView(Button(this).apply {
            text = "Save video"
            setOnClickListener {
                val id = youtubeId(input.text.toString())
                if (id == null) input.error = "Enter a valid YouTube link"
                else { ids.remove(id); ids.add(0,id); persist(); render() }
            }
        })
        root.addView(Button(this).apply {
            text = "Live video player"
            setOnClickListener { startActivity(Intent(this@MainActivity, StudioActivity::class.java)) }
        })
        root.addView(Button(this).apply {
            text = "ZeeStudios Browser"
            setOnClickListener { startActivity(Intent(this@MainActivity, BrowserActivity::class.java)) }
        })
        for ((title, link) in listOf("YouTube Music" to "https://music.youtube.com")) {
            root.addView(Button(this).apply {
                text = title
                setOnClickListener {
                    try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
                    catch (_: Exception) { Toast.makeText(this@MainActivity, "No compatible app available", Toast.LENGTH_SHORT).show() }
                }
            })
        }
        label("Saved library", 23f)
        if (ids.isEmpty()) label("Your library is empty.", 16f)
        ids.forEach { id ->
            root.addView(Button(this).apply {
                text = "Play YouTube · $id"
                setOnClickListener {
                    try { startActivity(Intent(this@MainActivity, BrowserActivity::class.java).putExtra("youtubeId", id)) }
                    catch (_: Exception) { Toast.makeText(this@MainActivity, "No browser available", Toast.LENGTH_SHORT).show() }
                }
            })
            root.addView(Button(this).apply {
                text = "Remove"
                setOnClickListener { ids.remove(id); persist(); render() }
            })
        }
        root.addView(Button(this).apply {
            text = "Privacy information"
            setOnClickListener {
                android.app.AlertDialog.Builder(this@MainActivity)
                    .setTitle("Privacy information")
                    .setMessage("Saved video IDs stay on this device. YouTube, websites and stream providers receive network information when you connect. Their privacy policies apply. This build has no ZeeStudios account or payment collection.")
                    .setPositiveButton("Close", null).show()
            }
        })
        label("Android Auto · parked video requires a compatible host.", 14f)
    }
}
