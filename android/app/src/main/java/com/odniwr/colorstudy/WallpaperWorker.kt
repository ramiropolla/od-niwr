package com.odniwr.colorstudy

import android.app.WallpaperManager
import android.content.Context
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class WallpaperWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val study = ColorStudyRepo.random(context)
        val wm = WallpaperManager.getInstance(context)
        val metrics = DisplayMetrics()
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(metrics)
        val bitmap = WallpaperRenderer.render(study, metrics.widthPixels, metrics.heightPixels)
        wm.setBitmap(bitmap)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "od_niwr_wallpaper"

        fun schedule(context: Context, intervalHours: Long) {
            val request = PeriodicWorkRequestBuilder<WallpaperWorker>(
                intervalHours, TimeUnit.HOURS
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
