
package com.meema.os

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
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

class MainActivity : Activity() {

    private val bg = Color.rgb(16, 27, 34)
    private val panel = Color.rgb(32, 49, 58)
    private val turquoise = Color.rgb(56, 217, 208)
    private val white = Color.rgb(244, 248, 250)
    private val muted = Color.rgb(170, 187, 194)

    private lateinit var root: LinearLayout
    private var drawerOpen = false
    private var startY = 0f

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

    private fun text(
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

    private fun baseScreen(): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(20, 35, 20, 20)
        }
        return root
    }

    private fun showHome() {
        drawerOpen = false
        baseScreen()

        root.addView(
            text("MEEMA OS", 25f, turquoise, true),
            LinearLayout.LayoutParams(-1, 55)
        )

        root.addView(
            text("Your world. Your experience.", 14f, muted),
            LinearLayout.LayoutParams(-1, 35)
        )

        root.addView(
            text("Welcome Home", 29f, white, true),
            LinearLayout.LayoutParams(-1, 130)
        )

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, 28f)
            setPadding(15, 20, 15, 20)
        }

        card.addView(text("MEEMA SPACE", 18f, turquoise, true))
        card.addView(
            text("Swipe up to explore your apps", 14f, white),
            LinearLayout.LayoutParams(-1, 45)
        )

        root.addView(card, LinearLayout.LayoutParams(-1, 130))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val shortcuts = listOf("Phone", "Chat", "Camera", "Settings")

        shortcuts.forEach { appName ->

            val item = TextView(this).apply {
                text = appName
                textSize = 12f
                setTextColor(white)
                gravity = Gravity.CENTER
                background = rounded(panel, 18f)
                setPadding(8, 18, 8, 18)

                setOnClickListener {
                    openAppByName(appName)
                }
            }

            val params = LinearLayout.LayoutParams(0, 75, 1f)
            params.setMargins(4, 15, 4, 5)
            bottom.addView(item, params)
        }

        root.addView(bottom)

        root.addView(
            text("↑  SWIPE UP FOR ALL APPS  ↑", 14f, turquoise, true),
            LinearLayout.LayoutParams(-1, 100)
        )

        root.setOnTouchListener { _, event ->
            handleSwipe(event)
            true
        }

        setContentView(root)
    }

    private fun showDrawer() {
        drawerOpen = true
        baseScreen()

        root.addView(
            text("MEEMA APPS", 25f, turquoise, true),
            LinearLayout.LayoutParams(-1, 65)
        )

        root.addView(
            text("Your installed applications", 14f, muted),
            LinearLayout.LayoutParams(-1, 35)
        )

        val scroll = ScrollView(this)

        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }

        val apps = getInstalledApps()

        if (apps.isEmpty()) {
            root.addView(text("No apps found", 16f, white))
        }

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

            val label = text(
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
            text("↓  SWIPE DOWN TO GO HOME  ↓", 13f, turquoise, true),
            LinearLayout.LayoutParams(-1, 60)
        )

        root.setOnTouchListener { _, event ->
            handleSwipe(event)
            true
        }

        setContentView(root)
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

    private fun openAppByName(name: String) {
        val app = getInstalledApps().firstOrNull {
            it.loadLabel(packageManager).toString()
                .equals(name, ignoreCase = true)
        }

        if (app != null) {
            launchApp(app)
        } else {
            showDrawer()
        }
    }

    private fun handleSwipe(event: MotionEvent) {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startY = event.y
            }

            MotionEvent.ACTION_UP -> {
                val difference = event.y - startY

                if (difference < -100 && !drawerOpen) {
                    showDrawer()
                } else if (difference > 100 && drawerOpen) {
                    showHome()
                }
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (drawerOpen) {
            showHome()
        } else {
            super.onBackPressed()
        }
    }
}
