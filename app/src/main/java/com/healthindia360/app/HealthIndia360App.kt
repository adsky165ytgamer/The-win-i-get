package com.healthindia360.app

import android.app.Application
import android.content.ComponentCallbacks2
import com.projectdown.stack.adaptive.DeviceProfileEngine
import com.projectdown.stack.adaptive.PreflightSystemScanner
import com.projectdown.stack.ai.DownAiPipeline
import com.projectdown.stack.ai.DownSharedAiPool
import com.projectdown.stack.optimizer.DownOptimizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point.
 *
 * Deliberately lean: the heavy Chaquopy Python interpreter startup is NOT done
 * here on the main thread. It is delegated to [PythonInitializer] via Jetpack
 * App Startup, which launches it on a background coroutine so the process reaches
 * its first Compose frame (and the splash screen handoff) as fast as possible.
 *
 * The optional AI pool ([downSharedAiPool] / [downAiPipeline]) is instantiated
 * lazily on first Insights inference off the main thread. No `.task` model or
 * MediaPipe/JNI engine is touched during application startup.
 */
class HealthIndia360App : Application() {

    lateinit var downOptimizer: DownOptimizer
        private set

    @Volatile
    private var aiPoolInitialized = false

    val downSharedAiPool: DownSharedAiPool by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        DownSharedAiPool(applicationContext, downOptimizer).also {
            aiPoolInitialized = true
        }
    }

    val downAiPipeline: DownAiPipeline by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        DownAiPipeline(downSharedAiPool)
    }

    fun evictIdleAiAssets() {
        if (aiPoolInitialized) {
            downSharedAiPool.evictUnused()
        }
    }

    override fun onCreate() {
        super.onCreate()
        downOptimizer = DownOptimizer(this)
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            runCatching {
                val report = PreflightSystemScanner(applicationContext).scan()
                DeviceProfileEngine().classifyAndTune(report, downOptimizer)
                downOptimizer.pressureMonitor.reportThermalStatus(report.telemetry.thermalStatus)
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::downOptimizer.isInitialized) {
            downOptimizer.pressureMonitor.reportMemoryTrim(level)
        }
        if (aiPoolInitialized && level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            downSharedAiPool.evictUnused()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (::downOptimizer.isInitialized) {
            @Suppress("DEPRECATION")
            downOptimizer.pressureMonitor.reportMemoryTrim(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        }
        if (aiPoolInitialized) {
            downSharedAiPool.evictUnused()
        }
    }
}
