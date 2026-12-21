package com.tsm.storageguard

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var ramText: TextView
    private lateinit var ramBar: ProgressBar
    private lateinit var storageText: TextView
    private lateinit var storageBar: ProgressBar
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0D1117"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 80)
        }

        // Header
        val title = TextView(this).apply {
            text = "TSM STORAGE GUARD"
            textSize = 22f
            setTextColor(Color.parseColor("#00E676"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Samsung M40 Optimizer • MD. MARUF HOSSAIN TANVIR"
            textSize = 12f
            setTextColor(Color.parseColor("#8B949E"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 48)
        }
        root.addView(title)
        root.addView(subtitle)

        // RAM Card
        val ramCard = createCard()
        ramCard.addView(label("RAM STATUS (LIVE)", "#58A6FF"))
        ramText = label("Calculating...", "#FFFFFF", 16f, 12)
        ramCard.addView(ramText)
        ramBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            setPadding(0, 16, 0, 8)
        }
        ramCard.addView(ramBar)
        root.addView(ramCard)

        // Storage Card
        val storageCard = createCard()
        storageCard.addView(label("STORAGE STATUS (128GB)", "#FFA657"))
        storageText = label("Calculating...", "#FFFFFF", 16f, 12)
        storageCard.addView(storageText)
        storageBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            setPadding(0, 16, 0, 8)
        }
        storageCard.addView(storageBar)
        root.addView(storageCard)

        // Status Message
        statusText = label("সিস্টেম প্রস্তুত।", "#8B949E", 13f, 16).apply {
            gravity = Gravity.CENTER
        }
        root.addView(statusText)

        // Buttons
        root.addView(actionButton("REFRESH STATUS", "#1F6FEB") {
            updateStats()
            statusText.text = "স্ট্যাটাস আপডেট হয়েছে!"
        })

        root.addView(actionButton("OPEN STORAGE SETTINGS", "#238636") {
            startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
        })

        root.addView(actionButton("MANAGE APPS & CACHE", "#8957E5") {
            startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))
        })

        root.addView(actionButton("DEVICE CARE / OPTIMIZE", "#DA3633") {
            try {
                val intent = Intent("com.samsung.android.sm.ACTION_DASHBOARD")
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })

        scroll.addView(root)
        setContentView(scroll)
        updateStats()
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        // RAM Info
        val actManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
        val usedRamGb = totalRamGb - availRamGb
        val ramPercent = ((usedRamGb / totalRamGb) * 100).toInt()

        ramText.text = String.format(
            Locale.US,
            "Used: %.2f GB / %.2f GB  (Free: %.2f GB)",
            usedRamGb, totalRamGb, availRamGb
        )
        ramBar.progress = ramPercent

        // Storage Info
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val availBytes = stat.availableBlocksLong * stat.blockSizeLong
        val usedBytes = totalBytes - availBytes
        val totalStorageGb = totalBytes / (1024.0 * 1024.0 * 1024.0)
        val availStorageGb = availBytes / (1024.0 * 1024.0 * 1024.0)
        val usedStorageGb = usedBytes / (1024.0 * 1024.0 * 1024.0)
        val storagePercent = ((usedStorageGb / totalStorageGb) * 100).toInt()

        storageText.text = String.format(
            Locale.US,
            "Used: %.1f GB / %.1f GB  (Free: %.1f GB)",
            usedStorageGb, totalStorageGb, availStorageGb
        )
        storageBar.progress = storagePercent
    }

    private fun createCard(): LinearLayout {
        val bg = GradientDrawable().apply {
            setColor(Color.parseColor("#161B22"))
            cornerRadius = 28f
            setStroke(2, Color.parseColor("#30363D"))
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(36, 32, 36, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 32)
            }
        }
    }

    private fun label(text: String, colorHex: String, size: Float = 13f, topPad: Int = 0): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(Color.parseColor(colorHex))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, topPad, 0, 0)
        }
    }

    private fun actionButton(text: String, colorHex: String, onClick: () -> Unit): Button {
        val bg = GradientDrawable().apply {
            setColor(Color.parseColor(colorHex))
            cornerRadius = 20f
        }
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            background = bg
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 20, 0, 0)
            }
            setOnClickListener { onClick() }
        }
    }
}
