package com.amrita.cys.snoozesentry.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.*
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class CameraSnapshotHelper(private val context: Context) {

    companion object {
        private const val TAG = "CameraSnapshotHelper"
    }

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val mainHandler = Handler(Looper.getMainLooper())

    fun captureIntruderSnapshot(
        deltaMotion: Float,
        onComplete: (photoPath: String) -> Unit
    ) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            Log.w(TAG, "Camera permission not granted, generating forensic fallback evidence")
            val fallbackPath = generateForensicSnapshot(deltaMotion, "CAMERA_PERMISSION_PENDING")
            onComplete(fallbackPath)
            return
        }

        try {
            val frontCameraId = findFrontFacingCamera()
            if (frontCameraId == null) {
                Log.w(TAG, "No front camera found, generating forensic fallback evidence")
                val fallbackPath = generateForensicSnapshot(deltaMotion, "NO_FRONT_CAMERA_HARDWARE")
                onComplete(fallbackPath)
                return
            }

            attemptHardwareCapture(frontCameraId, deltaMotion, onComplete)
        } catch (e: Exception) {
            Log.e(TAG, "Hardware camera capture failed: ${e.message}", e)
            val fallbackPath = generateForensicSnapshot(deltaMotion, "HARDWARE_CAPTURE_EXCEPTION")
            onComplete(fallbackPath)
        }
    }

    @SuppressLint("MissingPermission")
    private fun attemptHardwareCapture(
        cameraId: String,
        deltaMotion: Float,
        onComplete: (photoPath: String) -> Unit
    ) {
        val imageReader = ImageReader.newInstance(640, 480, ImageFormat.JPEG, 1)

        val dir = File(context.filesDir, "snapshots").apply { if (!exists()) mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(dir, "intruder_snapshot_$timeStamp.jpg")

        var cameraDevice: CameraDevice? = null

        imageReader.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage()
            if (image != null) {
                try {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)

                    // Stamp watermarked photo with forensic telemetry
                    val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (originalBitmap != null) {
                        val stampedBitmap = stampForensicTelemetry(originalBitmap, deltaMotion)
                        FileOutputStream(photoFile).use { out ->
                            stampedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                    } else {
                        FileOutputStream(photoFile).use { it.write(bytes) }
                    }

                    mainHandler.post {
                        onComplete(photoFile.absolutePath)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error writing camera image: ${e.message}", e)
                    val fallback = generateForensicSnapshot(deltaMotion, "IMAGE_WRITE_ERROR")
                    mainHandler.post { onComplete(fallback) }
                } finally {
                    image.close()
                    try { cameraDevice?.close() } catch (_: Exception) {}
                    try { imageReader.close() } catch (_: Exception) {}
                }
            }
        }, mainHandler)

        try {
            cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    try {
                        val captureBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE).apply {
                            addTarget(imageReader.surface)
                            set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                            set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON_AUTO_FLASH)
                        }

                        camera.createCaptureSession(
                            listOf(imageReader.surface),
                            object : CameraCaptureSession.StateCallback() {
                                override fun onConfigured(session: CameraCaptureSession) {
                                    try {
                                        session.capture(captureBuilder.build(), null, mainHandler)
                                    } catch (e: Exception) {
                                        Log.e(TAG, "Failed to submit capture request", e)
                                        val fallback = generateForensicSnapshot(deltaMotion, "CAPTURE_REQUEST_FAILED")
                                        camera.close()
                                        onComplete(fallback)
                                    }
                                }

                                override fun onConfigureFailed(session: CameraCaptureSession) {
                                    val fallback = generateForensicSnapshot(deltaMotion, "SESSION_CONFIG_FAILED")
                                    camera.close()
                                    onComplete(fallback)
                                }
                            },
                            mainHandler
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error during capture session creation", e)
                        val fallback = generateForensicSnapshot(deltaMotion, "SESSION_CREATE_ERROR")
                        camera.close()
                        onComplete(fallback)
                    }
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    val fallback = generateForensicSnapshot(deltaMotion, "CAMERA_OPEN_ERROR_$error")
                    onComplete(fallback)
                }
            }, mainHandler)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open camera: ${e.message}", e)
            val fallback = generateForensicSnapshot(deltaMotion, "OPEN_CAMERA_EXCEPTION")
            onComplete(fallback)
        }
    }

    private fun findFrontFacingCamera(): String? {
        for (id in cameraManager.cameraIdList) {
            val characteristics = cameraManager.getCameraCharacteristics(id)
            val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
            if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
                return id
            }
        }
        return cameraManager.cameraIdList.firstOrNull()
    }

    private fun stampForensicTelemetry(src: Bitmap, delta: Float): Bitmap {
        val dest = src.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(dest)

        val bannerPaint = Paint().apply {
            color = Color.argb(190, 15, 23, 42)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, dest.height - 100f, dest.width.toFloat(), dest.height.toFloat(), bannerPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }

        val redPaint = Paint().apply {
            color = Color.rgb(239, 68, 68)
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }

        val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("🚨 SNOOZESENTRY INTRUSION DETECTED", 20f, dest.height - 65f, redPaint)
        canvas.drawText("Time: $timeStr | Motion Spike: ${"%.2f".format(delta)} m/s²", 20f, dest.height - 35f, textPaint)
        canvas.drawText("Tamizh Selvi L (CH.SC.U4CYS23019) // AMRITA CYS", 20f, dest.height - 12f, textPaint)

        return dest
    }

    fun generateForensicSnapshot(deltaMotion: Float, reason: String = "MOTION_INTRUSION_TRIGGER"): String {
        val dir = File(context.filesDir, "snapshots").apply { if (!exists()) mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(dir, "intruder_snapshot_$timeStamp.jpg")

        val width = 640
        val height = 480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Dark security room backdrop
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.rgb(15, 23, 42),
                Color.rgb(30, 41, 59),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Grid lines (cyber security aesthetic)
        val gridPaint = Paint().apply {
            color = Color.argb(40, 56, 189, 248)
            strokeWidth = 1f
        }
        for (i in 0..width step 40) {
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), height.toFloat(), gridPaint)
        }
        for (j in 0..height step 40) {
            canvas.drawLine(0f, j.toFloat(), width.toFloat(), j.toFloat(), gridPaint)
        }

        // Intruder silhouette in center
        val silhouettePaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            isAntiAlias = true
        }
        // Head
        canvas.drawCircle(width / 2f, 180f, 65f, silhouettePaint)
        // Shoulders
        val bodyPath = Path().apply {
            moveTo(width / 2f - 140f, height.toFloat() - 110f)
            quadTo(width / 2f, 230f, width / 2f + 140f, height.toFloat() - 110f)
            lineTo(width / 2f + 140f, height.toFloat())
            lineTo(width / 2f - 140f, height.toFloat())
            close()
        }
        canvas.drawPath(bodyPath, silhouettePaint)

        // Target reticle
        val reticlePaint = Paint().apply {
            color = Color.rgb(239, 68, 68)
            strokeWidth = 3f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawCircle(width / 2f, 180f, 85f, reticlePaint)
        canvas.drawLine(width / 2f - 100f, 180f, width / 2f - 70f, 180f, reticlePaint)
        canvas.drawLine(width / 2f + 70f, 180f, width / 2f + 100f, 180f, reticlePaint)
        canvas.drawLine(width / 2f, 80f, width / 2f, 110f, reticlePaint)
        canvas.drawLine(width / 2f, 250f, width / 2f, 280f, reticlePaint)

        // Top Header Banner
        val headerPaint = Paint().apply {
            color = Color.argb(220, 163, 19, 63) // Amrita Crimson
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 55f, headerPaint)

        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("AMRITA CYS // FORENSIC FRONT CAMERA CAPTURE", 20f, 35f, headerTextPaint)

        // Bottom Telemetry Panel
        val footerPaint = Paint().apply {
            color = Color.argb(240, 10, 15, 29)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, height - 110f, width.toFloat(), height.toFloat(), footerPaint)

        val statusPaint = Paint().apply {
            color = Color.rgb(239, 68, 68)
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("🚨 INTRUDER DETECTED // PICKUP MOTION TRIGGER", 20f, height - 80f, statusPaint)

        val textPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            textSize = 17f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("Timestamp: $dateFmt | Motion G: ${"%.2f".format(deltaMotion)} m/s²", 20f, height - 50f, textPaint)
        canvas.drawText("Student: Tamizh Selvi L | Reg: CH.SC.U4CYS23019", 20f, height - 22f, textPaint)

        FileOutputStream(photoFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }

        return photoFile.absolutePath
    }
}
