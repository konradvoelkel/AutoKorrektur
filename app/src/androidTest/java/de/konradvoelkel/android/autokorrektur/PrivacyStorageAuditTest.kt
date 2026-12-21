package de.konradvoelkel.android.autokorrektur

import android.content.Context
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import de.konradvoelkel.android.autokorrektur.pipeline.StaticImagePipeline
import de.konradvoelkel.android.autokorrektur.shared.AndroidInstrumentedBaseTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * What the dependencies leave behind on disk. "No INTERNET permission" keeps data on the device but
 * says nothing about what a library writes there: onnxruntime-android 1.29.0 put a telemetry log in
 * the cache directory as soon as the runtime was created. Runs the real pipeline and checks the
 * app's storage twice: what is new afterwards, and -- because a provider or a process-wide
 * singleton may have written before the first line of this test -- what must not be there at all.
 *
 * Run it alone on a fresh install before trusting a green result for a new runtime version.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class PrivacyStorageAuditTest : AndroidInstrumentedBaseTest() {

    @Test
    fun pipelineRunLeavesOnlyKnownFiles() = runBlocking {
        val input = cacheAsset("sample_street_with_car.jpg")
        val roots = watchedRoots(appContext)
        val before = filesIn(roots)

        val pipeline = StaticImagePipeline.create(appContext)
        val result = pipeline.processImage(
            uri = Uri.fromFile(input),
            downscaleMp = 1.0f,
            maskUpscale = 1.1f,
            scoreThreshold = 0.35f,
        )
        // Without a detection MI-GAN is skipped, and ONNX Runtime would not have done anything.
        assertTrue("no vehicle found, the audit would prove nothing: $result", result.detectionCount > 0)

        val unknown = (filesIn(roots) - before).filterNot(::isExpected)
        assertTrue("unexpected new files after a pipeline run: $unknown", unknown.isEmpty())
        assertNoForeignStore(roots)
    }

    @Test
    fun onnxRuntimeTelemetryIsSwitchedOffInTheAppProcess() {
        assertEquals("1", android.system.Os.getenv("ORT_DISABLE_TELEMETRY"))
    }

    /** The counter-check: a detector that has never found anything is not known to work. */
    @Test
    fun auditSeesAPlantedDatabaseAndTelemetryLog() {
        val roots = watchedRoots(appContext)
        val db = File(appContext.dataDir, "databases").apply { mkdirs() }.resolve("audit_probe.db")
        val log = appContext.cacheDir.resolve("mat-debug-0.log")
        try {
            db.writeBytes(SQLITE_HEADER + ByteArray(84))
            log.writeText("probe")
            assertEquals(setOf(db.path, log.path), foreignStores(roots))
        } finally {
            db.delete()
            log.delete()
        }
    }

    private fun assertNoForeignStore(roots: List<File>) {
        val found = foreignStores(roots)
        assertTrue("a library keeps its own store in the app's storage: $found", found.isEmpty())
    }

    /** SQLite databases (the app keeps none) and onnxruntime's telemetry log, wherever they are. */
    private fun foreignStores(roots: List<File>): Set<String> = filesIn(roots)
        .filter { File(it).name.startsWith("mat-debug") || hasSqliteHeader(File(it)) }
        .filterNot(::isWorkManagerStore)
        .toSet()

    private fun hasSqliteHeader(file: File): Boolean = file.canRead() && file.inputStream().use { input ->
        val head = ByteArray(SQLITE_HEADER.size)
        input.read(head) == head.size && head.contentEquals(SQLITE_HEADER)
    }

    /**
     * androidx.work's own job database. androidx.startup creates it at process start in every
     * flavor, including `core`, which has no batch processing and schedules nothing.
     */
    private fun isWorkManagerStore(path: String): Boolean =
        File(path).parentFile == appContext.noBackupFilesDir && File(path).name.startsWith("androidx.work.workdb")

    /** The app's own log, the model copy MI-GAN needs as a file, and the baseline-profile marker. */
    private fun isExpected(path: String): Boolean =
        isWorkManagerStore(path) ||
            path.endsWith("/logs/autokorrektur_debug.log") ||
            path == appContext.cacheDir.resolve("mi-gan-512.onnx").path ||
            path == appContext.filesDir.resolve("profileInstalled").path

    private fun watchedRoots(context: Context): List<File> = listOfNotNull(
        context.dataDir,
        context.createDeviceProtectedStorageContext().dataDir,
        context.getExternalFilesDir(null)?.parentFile,
        context.obbDir,
    )

    private fun filesIn(roots: List<File>): Set<String> = roots
        .flatMap { root -> root.walkTopDown().filter { it.isFile }.map { it.path }.toList() }
        .toSet()

    private companion object {
        val SQLITE_HEADER: ByteArray = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    }
}
