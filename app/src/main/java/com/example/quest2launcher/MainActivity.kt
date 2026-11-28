package com.example.quest2launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        setContentView(Intro(this) { showHome() })
        chime()
    }

    private fun chime() {
        thread {
            try {
                val sampleRate = 22050
                val count = sampleRate * 2 / 3
                val data = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val frequency = if (t < 0.28) 523.25 else 659.25
                    val envelope = min(1.0, (count - i).toDouble() / 3000)
                    data[i] = (sin(2 * PI * frequency * t) * 2600 * envelope).toInt().toShort()
                }
                val track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    count * 2,
                    AudioTrack.MODE_STATIC
                )
                track.write(data, 0, count)
                track.play()
                Thread.sleep(900)
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(38, 20, 38, 24)
            setBackgroundColor(Color.rgb(13, 14, 17))
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "Library"
            textSize = 25f
            setTextColor(Color.WHITE)
            setTypeface(null, 1)
        }
        top.addView(title, LinearLayout.LayoutParams(0, 60, 1f))
        val status = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.LTGRAY)
        }
        top.addView(status)
        val settings = TextView(this).apply {
            text = "  ⚙  "
            textSize = 24f
            setTextColor(Color.WHITE)
            setOnClickListener { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        }
        top.addView(settings)
        root.addView(top)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val pm = packageManager
        val apps = try {
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                PackageManager.MATCH_ALL
            ).map { it.activityInfo.packageName }
                .distinct()
                .filter { it != packageName }
                .sortedBy { pm.getApplicationLabel(pm.getApplicationInfo(it, 0)).toString().lowercase() }
        } catch (_: Exception) {
            emptyList()
        }

        for (pkg in apps) {
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                val tile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(12, 12, 12, 12)
                    background = roundedBackground(0xff25282f.toInt(), 22f)
                }
                val icon = ImageView(this).apply {
                    setImageDrawable(pm.getApplicationIcon(appInfo))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                tile.addView(icon, LinearLayout.LayoutParams(76, 76))
                val name = TextView(this).apply {
                    text = pm.getApplicationLabel(appInfo)
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    maxLines = 2
                }
                tile.addView(name, LinearLayout.LayoutParams(-1, 48))
                tile.setOnClickListener {
                    try {
                        startActivity(pm.getLaunchIntentForPackage(pkg))
                    } catch (_: Exception) {
                    }
                }
                grid.addView(tile, GridLayout.LayoutParams().apply {
                    width = 0
                    height = 145
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 12, 8, 12)
                })
            } catch (_: Exception) {
            }
        }

        if (apps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No launchable apps found"
                textSize = 20f
                setTextColor(Color.LTGRAY)
                setPadding(18, 30, 18, 18)
            }
            grid.addView(empty)
        }
        status.text = "   ${java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date())}   ▰ "
        setContentView(root)
    }

    private fun roundedBackground(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
    }
}

private class Intro(context: android.content.Context, private val done: () -> Unit) : View(context) {
    private val start = System.currentTimeMillis()
    private val paint = Paint(3)

    init {
        setBackgroundColor(Color.BLACK)
        postInvalidateOnAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val elapsed = (System.currentTimeMillis() - start) / 1000f
        val centerX = width / 2f
        val centerY = height / 2f
        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        val pulse = 1f + 0.04f * sin(elapsed * 3)
        canvas.drawCircle(centerX, centerY, 48 * pulse, paint)
        paint.style = Paint.Style.FILL
        for (i in 0..2) {
            val angle = elapsed * 1.6f + i * 2.1f
            canvas.drawCircle(centerX + cos(angle) * 68, centerY + sin(angle) * 22, 5f, paint)
        }
        if (elapsed < 2.7f) {
            postInvalidateOnAnimation()
        } else if (elapsed < 3.35f) {
            alpha = 1f - (elapsed - 2.7f) / 0.65f
            postInvalidateOnAnimation()
        } else {
            done()
        }
    }
}
