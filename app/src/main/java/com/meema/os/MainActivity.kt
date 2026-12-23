
package com.meema.os

import android.app.Activity
import android.app.WallpaperManager
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.provider.Settings
import android.net.Uri

class MainActivity : Activity() {

    private val bg = Color.rgb(16, 27, 34)
    private val panel = Color.rgb(32, 49, 58)
    private val turquoise = Color.rgb(56, 217, 208)
    private val white = Color.rgb(244, 248, 250)
    private val muted = Color.rgb(170, 187, 194)

    private var currentScreen = "home"
    private var downY = 0f
    private var downX = 0f

    private lateinit var root: LinearLayout

    companion object {
        private const val PICK_WALLPAPER = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun button(
        value: String,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
            background = rounded(panel, 22f)
            setPadding(12, 18, 12, 18)
            setOnClickListener { action() }
        }
    }

    private fun baseScreen(title: String): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(18, 28, 18, 15)
        }

        root.addView(
            makeText(title, 25f, turquoise, true),
            LinearLayout.LayoutParams(-1, 60)
        )

        return root
    }

    private fun addSpace(height: Int) {
        root.addView(
            makeText("", 1f, white),
            LinearLayout.LayoutParams(-1, height)
        )
    }

    private fun showHome() {
        currentScreen = "home"
        baseScreen("MEEMA OS")

        root.addView(
            makeText("Your world. Your experience.", 14f, muted),
            LinearLayout.LayoutParams(-1, 35)
        )

        addSpace(35)

        root.addView(
            makeText("Welcome Home", 29f, white, true),
            LinearLayout.LayoutParams(-1, 90)
        )

        val clock = makeText(
            java.text.SimpleDateFormat(
                "HH:mm",
                java.util.Locale.getDefault()
            ).format(java.util.Date()),
            42f,
            turquoise,
            true
        )

        root.addView(clock, LinearLayout.LayoutParams(-1, 75))

        root.addView(
            makeText(
                java.text.SimpleDateFormat(
                    "EEEE, dd MMMM",
                    java.util.Locale.getDefault()
                ).format(java.util.Date()),
                15f,
                muted
            ),
            LinearLayout.LayoutParams(-1, 35)
        )

        addSpace(25)

        val space = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, 28f)
            setPadding(15, 20, 15, 20)
        }

        space.addView(makeText("MEEMA SPACE", 20f, turquoise, true))
        space.addView(
            makeText("Everything starts here.", 14f, white),
            LinearLayout.LayoutParams(-1, 45)
        )

        root.addView(space, LinearLayout.LayoutParams(-1, 125))

        addSpace(20)

        root.addView(
            button("🎨  Change Wallpaper") {
                chooseWallpaper()
            },
            LinearLayout.LayoutParams(-1, 58)
        )

        addSpace(15)

        root.addView(
            button("▦  Open All Applications") {
                showDrawer()
            },
            LinearLayout.LayoutParams(-1, 58)
        )

        addSpace(15)

        root.addView(
            button("⚙  MEEMA Settings") {
                showSettings()
            },
            LinearLayout.LayoutParams(-1, 58)
        )

        root.addView(
            makeText(
                "↑ SWIPE UP: APPS     ↓ SWIPE DOWN: CONTROLS",
                12f,
                turquoise,
                true
            ),
            LinearLayout.LayoutParams(-1, 80)
        )

        setContentView(root)
    }

    private fun showDrawer() {
        currentScreen = "drawer"
        baseScreen("MEEMA APPS")

        root.addView(
            makeText("Your installed applications", 14f, muted),
            LinearLayout.LayoutParams(-1, 40)
        )

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }

        val apps = getInstalledApps()

        apps.forEach { app ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(4, 12, 4, 12)
                setOnClickListener {
                    launchApp(app)
                }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            item.addView(icon, LinearLayout.LayoutParams(55, 55))

            val label = makeText(
                app.loadLabel(packageManager).toString(),
                11f,
                white
            )
            label.maxLines = 2

            item.addView(
                label,
                LinearLayout.LayoutParams(-1, 42)
            )

            grid.addView(
                item,
                GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED,
                        1f
                    )
                }
            )
        }

        scroll.addView(grid)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        root.addView(
            button("← Back to Home") {
                showHome()
            },
            LinearLayout.LayoutParams(-1, 55)
        )

        setContentView(root)
    }

    private fun showControlCentre() {
        currentScreen = "controls"
        baseScreen("MEEMA CONTROL CENTRE")

        root.addView(
            makeText("Quick settings and shortcuts", 14f, muted),
            LinearLayout.LayoutParams(-1, 45)
        )

        addSpace(15)

        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = true
        }

        val controls = listOf(
            "📶  Wi-Fi" to {
                openSettings(Settings.ACTION_WIFI_SETTINGS)
            },
            "ᛒ  Bluetooth" to {
                openSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
            },
            "🔆  Display" to {
                openSettings(Settings.ACTION_DISPLAY_SETTINGS)
            },
            "🔊  Sound" to {
                openSettings(Settings.ACTION_SOUND_SETTINGS)
            },
            "🔋  Battery" to {
                openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            },
            "⚙  System Settings" to {
                openSettings(Settings.ACTION_SETTINGS)
            }
        )

        controls.forEach { entry ->
            val tile = button(entry.first) {
                entry.second()
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 105
                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED,
                    1f
                )
                setMargins(5, 5, 5, 5)
            }

            grid.addView(tile, params)
        }

        root.addView(grid)

        addSpace(20)

        root.addView(
            button("🎨  Wallpaper") {
                chooseWallpaper()
            },
            LinearLayout.LayoutParams(-1, 58)
        )

        addSpace(15)

        root.addView(
            button("← Back to MEEMA Home") {
                showHome()
            },
            LinearLayout.LayoutParams(-1, 58)
        )

        setContentView(root)
    }

    private fun showSettings() {
        currentScreen = "settings"
        baseScreen("MEEMA SETTINGS")

        val options = listOf(
            "🎨 Appearance and Wallpaper" to {
                chooseWallpaper()
            },
            "📶 Connections" to {
                openSettings(Settings.ACTION_WIFI_SETTINGS)
            },
            "🔊 Sound and Display" to {
                openSettings(Settings.ACTION_DISPLAY_SETTINGS)
            },
            "🔒 Privacy and Security" to {
                openSettings(Settings.ACTION_SECURITY_SETTINGS)
            },
            "📱 Applications" to {
                openSettings(Settings.ACTION_APPLICATION_SETTINGS)
            },
            "⚙ Android System Settings" to {
                openSettings(Settings.ACTION_SETTINGS)
            }
        )

        options.forEach { option ->
            root.addView(
                button(option.first) {
                    option.second()
                },
                LinearLayout.LayoutParams(-1, 60).apply {
                    setMargins(0, 6, 0, 6)
                }
            )
        }

        root.addView(
            button("← Back Home") {
                showHome()
            },
            LinearLayout.LayoutParams(-1, 55)
        )

        setContentView(root)
    }

    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun getInstalledApps(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }
    }

    private fun launchApp(app: ResolveInfo) {
        val intent = packageManager.getLaunchIntentForPackage(
            app.activityInfo.packageName
        )

        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(
                this,
                "Cannot open this app",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun chooseWallpaper() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        startActivityForResult(intent, PICK_WALLPAPER)
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_WALLPAPER &&
            resultCode == RESULT_OK &&
            data?.data != null
        ) {
            try {
                val uri: Uri = data.data!!
                val stream = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(stream)
                stream?.close()

                if (bitmap != null) {
                    WallpaperManager.getInstance(this)
                        .setBitmap(bitmap)

                    Toast.makeText(
                        this,
                        "Wallpaper updated",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        "Could not load this picture",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Wallpaper could not be changed",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            downY = event.rawY
            downX = event.rawX
        }

        val result = super.dispatchTouchEvent(event)

        if (event.action == MotionEvent.ACTION_UP) {
            val dy = event.rawY - downY
            val dx = event.rawX - downX

            if (kotlin.math.abs(dy) > 130 &&
                kotlin.math.abs(dy) > kotlin.math.abs(dx) * 1.3f
            ) {
                if (dy < 0 && currentScreen == "home") {
                    showDrawer()
                } else if (dy > 0 && currentScreen == "home") {
                    showControlCentre()
                }
            }
        }

        return result
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        when (currentScreen) {
            "drawer", "controls", "settings" -> showHome()
            else -> {
                // Keep the launcher on its home screen.
            }
        }
    }
}
