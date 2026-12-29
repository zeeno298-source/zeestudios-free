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
    private val ids = mutableListOf<String>()
    private val background = Color.rgb(8, 13, 27)
    private val panel = Color.rgb(20, 30, 49)
    private val cyan = Color.rgb(112, 231, 246)
    private val muted = Color.rgb(171, 187, 209)
    private lateinit var root: LinearLayout

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + .5f).toInt()
    private fun shape(color: Int, radius: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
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
    private fun label(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean = false) {
        parent.addView(TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        })
    }
    private fun action(parent: LinearLayout, title: String, description: String, click: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panel, 16)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            isFocusable = true
            setOnClickListener { click() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        parent.addView(card, lp)
        label(card, title, 19f, cyan, true)
        label(card, description, 14f, muted)
    }
    private fun launch(type: Class<*>) { startActivity(Intent(this, type)) }
    private fun render() {
        val scroll = ScrollView(this).apply { setBackgroundColor(this@MainActivity.background); isFillViewport = true }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setPadding(dp(20), dp(20), dp(20), dp(28))
        }
        scroll.addView(root)
        setContentView(scroll)
        val header = LinearLayout(this).apply {
            gravity = android.view.Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        root.addView(header)
        header.addView(ImageView(this).apply {
            setImageResource(R.drawable.zeestudios_icon)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = shape(panel, 16); clipToOutline = true
            contentDescription = "ZeeStudios logo"
        }, LinearLayout.LayoutParams(dp(72), dp(72)))
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
        }
        header.addView(heading)
        label(heading, "ZeeStudios", 28f, Color.WHITE, true)
        label(heading, "MEDIA  /  ARCADE", 12f, cyan, true)
        val cover = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Tower Bridge at night"
            background = shape(panel, 18); clipToOutline = true
            try { assets.open("arcade/assets/tower-bridge.webp").use { setImageBitmap(android.graphics.BitmapFactory.decodeStream(it)) } } catch (_: Exception) {}
        }
        root.addView(cover, LinearLayout.LayoutParams(-1, dp(150)).apply { topMargin = dp(18); bottomMargin = dp(12) })
        label(root, "Your screen. Your downtime.", 25f, Color.WHITE, true)
        label(root, "Enjoy media and games when safely parked.", 15f, muted)
        label(root, "Explore", 21f, Color.WHITE, true)
        action(root, "Zee Arcade", "Three offline games") { launch(ArcadeActivity::class.java) }
        action(root, "Parked cinema", "Play the demo or an authorised HTTPS stream") { launch(StudioActivity::class.java) }
        action(root, "Web browser", "Open a secure website") { launch(BrowserActivity::class.java) }
        label(root, "Save a YouTube video", 21f, Color.WHITE, true)
        val input = EditText(this).apply {
            hint = "Paste HTTPS YouTube link"
            setTextColor(Color.WHITE); setHintTextColor(muted)
            setSingleLine()
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            setBackground(shape(panel, 12)); setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(input)
        root.addView(Button(this).apply {
            text = "Save video"; isAllCaps = false
            setOnClickListener {
                val id = youtubeId(input.text.toString())
                if (id == null) input.error = "Enter a valid HTTPS YouTube link"
                else { ids.remove(id); ids.add(0,id); persist(); render() }
            }
        })
        label(root, "Saved library", 21f, Color.WHITE, true)
        if (ids.isEmpty()) label(root, "Your library is empty.", 15f, muted)
        ids.toList().forEach { id ->
            action(root, "Play YouTube", id) {
                startActivity(Intent(this, BrowserActivity::class.java).putExtra("youtubeId", id))
            }
            root.addView(Button(this).apply {
                text = "Remove video"; isAllCaps = false
                setOnClickListener { ids.remove(id); persist(); render() }
            })
        }
        action(root, "YouTube Music", "Open the official service") {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com"))) }
            catch (_: Exception) { Toast.makeText(this, "No compatible app available", Toast.LENGTH_SHORT).show() }
        }
        action(root, "Privacy", "How your information is used") {
            android.app.AlertDialog.Builder(this)
                .setTitle("Privacy information")
                .setMessage("Saved video IDs stay on this device. YouTube, websites and stream providers receive network information when you connect. Their privacy policies apply. This build has no ZeeStudios account or payment collection.")
                .setPositiveButton("Close", null)
                .setNeutralButton("View privacy policy") { _, _ ->
                    val url = Uri.parse("https://zeeno298-source.github.io/zeestudios-free/privacy-policy.html")
                    try { startActivity(Intent(Intent.ACTION_VIEW, url)) }
                    catch (_: Exception) { Toast.makeText(this, "No browser available", Toast.LENGTH_SHORT).show() }
                }.show()
        }
        label(root, "ZeeStudios  /  Android test", 12f, muted)
    }
}
