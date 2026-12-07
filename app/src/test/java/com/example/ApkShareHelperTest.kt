package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.ApkShareHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ApkShareHelperTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun `getAppVersion returns a non-empty version name`() {
        val version = ApkShareHelper.getAppVersion(context)
        assertNotNull(version)
        assertTrue(version.isNotBlank())
    }

    @Test
    fun `prepareApkForShare and copyApkToOutputStream operate successfully when APK file exists`() = runBlocking {
        // Create a dummy APK file simulating applicationInfo.sourceDir
        val tempApk = File(context.cacheDir, "test_base.apk")
        val sampleBytes = "Simulated APK binary content for Pregue a Palavra".toByteArray()
        FileOutputStream(tempApk).use { it.write(sampleBytes) }

        // Set sourceDir to our simulated file
        context.applicationInfo.sourceDir = tempApk.absolutePath

        // Verify size formatting
        val formattedSize = ApkShareHelper.getApkSizeFormatted(context)
        assertTrue(formattedSize.contains("B"))

        // Test preparing APK for share
        var progressReported = 0f
        val prepareResult = ApkShareHelper.prepareApkForShare(context) { progress ->
            progressReported = progress
        }
        assertTrue(prepareResult.isSuccess)
        val preparedFile = prepareResult.getOrNull()
        assertNotNull(preparedFile)
        assertTrue(preparedFile!!.exists())
        assertEquals(sampleBytes.size.toLong(), preparedFile.length())
        assertTrue(progressReported > 0f)

        // Test copying to arbitrary OutputStream
        val outputStream = ByteArrayOutputStream()
        val copyResult = ApkShareHelper.copyApkToOutputStream(context, outputStream)
        assertTrue(copyResult.isSuccess)
        assertEquals(sampleBytes.size, outputStream.toByteArray().size)
    }
}
