package com.frostready.app.core

import android.os.Handler
import android.os.Looper
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Lightweight background executor for offline SQLite work with safe main-thread callbacks.
 */
class AppExecutors(
    private val ioExecutor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "frostready-io").apply { isDaemon = true }
    },
    private val mainHandler: Handler = Handler(Looper.getMainLooper())
) {
    fun <T> runIo(
        task: () -> T,
        onSuccess: (T) -> Unit,
        onError: (Throwable) -> Unit = {}
    ) {
        ioExecutor.execute {
            try {
                val result = task()
                mainHandler.post { onSuccess(result) }
            } catch (t: Throwable) {
                mainHandler.post { onError(t) }
            }
        }
    }

    fun shutdown() {
        ioExecutor.shutdownNow()
    }
}
