package de.konradvoelkel.android.autokorrektur

import android.app.Application
import android.content.Context
import android.system.Os
import de.konradvoelkel.android.autokorrektur.telemetry.Telemetry
import de.konradvoelkel.android.autokorrektur.utils.AppLogger
import org.opencv.android.OpenCVLoader

/**
 * Custom Application class to handle global initialization.
 */
class AutoKorrekturApplication : Application() {

    /** The earliest point app code runs: before content providers and before any OrtEnvironment. */
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // ONNX Runtime's documented switch; it has to be in the environment before initialisation.
        Os.setenv("ORT_DISABLE_TELEMETRY", "1", true)
    }

    override fun onCreate() {
        super.onCreate()

        // Initialize the logger with application context
        AppLogger.initialize(this)

        // Opt-in on-device diagnostics (no-op until the user enables it in the Diagnostics dialog)
        Telemetry.initialize(this)

        // Initialize OpenCV native binaries for the entire process lifetime
        if (!OpenCVLoader.initLocal()) {
            AppLogger.error("OpenCV initialization failed via initLocal()")
        } else {
            AppLogger.info("OpenCV initialized successfully.")
        }

        AppLogger.info("AutoKorrekturApplication created and logger initialized.")
    }
}

