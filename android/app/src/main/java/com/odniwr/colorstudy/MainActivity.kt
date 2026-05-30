package com.odniwr.colorstudy

import android.app.WallpaperManager
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var preview: ImageView
    private lateinit var titleView: TextView
    private lateinit var btnSetNow: Button
    private lateinit var btnShuffle: Button
    private lateinit var intervalBar: SeekBar
    private lateinit var intervalLabel: TextView
    private lateinit var btnSchedule: Button

    private var currentStudy: ColorStudy? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        preview = findViewById(R.id.preview)
        titleView = findViewById(R.id.title_view)
        btnSetNow = findViewById(R.id.btn_set_now)
        btnShuffle = findViewById(R.id.btn_shuffle)
        intervalBar = findViewById(R.id.interval_bar)
        intervalLabel = findViewById(R.id.interval_label)
        btnSchedule = findViewById(R.id.btn_schedule)

        showStudy(ColorStudyRepo.random(this))

        btnShuffle.setOnClickListener {
            showStudy(ColorStudyRepo.random(this))
        }

        btnSetNow.setOnClickListener {
            val study = currentStudy ?: return@setOnClickListener
            val wm = WallpaperManager.getInstance(this)
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            val bitmap = WallpaperRenderer.render(study, metrics.widthPixels, metrics.heightPixels)
            wm.setBitmap(bitmap)
        }

        val intervals = listOf(1L, 6L, 12L, 24L, 48L, 168L)
        val labels = listOf("1h", "6h", "12h", "Daily", "2 days", "Weekly")
        intervalBar.max = intervals.size - 1
        intervalBar.progress = 3
        intervalLabel.text = "Change wallpaper: ${labels[3]}"

        intervalBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                intervalLabel.text = "Change wallpaper: ${labels[progress]}"
            }
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onStopTrackingTouch(bar: SeekBar) {}
        })

        btnSchedule.setOnClickListener {
            val hours = intervals[intervalBar.progress]
            WallpaperWorker.schedule(this, hours)
            btnSchedule.text = "Scheduled (${labels[intervalBar.progress]})"
        }
    }

    private fun showStudy(study: ColorStudy) {
        currentStudy = study
        val size = resources.displayMetrics.widthPixels
        val bitmap = WallpaperRenderer.render(study, size, size)
        preview.setImageBitmap(bitmap)
        titleView.text = study.title
    }
}
