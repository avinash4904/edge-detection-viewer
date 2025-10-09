package com.example.edgedetector

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.TextureView
import java.nio.ByteBuffer

class CameraManager(
    private val context: Context,
    private val glRenderer: GLRenderer,
    private val fpsCounter: MainActivity.FPSCounter
) {

    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var imageReader: ImageReader? = null
    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null

    private val nativeProcessor = NativeProcessor()
    private var processingMode = 1 // 1 = Canny edge detection

    private var inputMatAddr: Long = 0
    private var outputMatAddr: Long = 0

    companion object {
        private const val TAG = "CameraManager"
        private const val IMAGE_WIDTH = 640
        private const val IMAGE_HEIGHT = 480
    }

    fun startCamera(textureView: TextureView) {
        startBackgroundThread()

        val manager = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
        val cameraId = manager.cameraIdList[0]

        // Initialize native Mat objects
        inputMatAddr = nativeProcessor.createMat(IMAGE_WIDTH, IMAGE_HEIGHT)
        outputMatAddr = nativeProcessor.createMat(IMAGE_WIDTH, IMAGE_HEIGHT)

        // Setup ImageReader
        imageReader = ImageReader.newInstance(
            IMAGE_WIDTH,
            IMAGE_HEIGHT,
            ImageFormat.YUV_420_888,
            2
        )

        imageReader?.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage()
            if (image != null) {
                processImage(image)
                image.close()
            }
        }, backgroundHandler)

        try {
            manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    createCaptureSession()
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    cameraDevice = null
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    Log.e(TAG, "Camera error: $error")
                    camera.close()
                    cameraDevice = null
                }
            }, backgroundHandler)
        } catch (e: SecurityException) {
            Log.e(TAG, "Camera permission not granted", e)
        }
    }

    private fun createCaptureSession() {
        val camera = cameraDevice ?: return
        val surface = imageReader?.surface ?: return

        try {
            camera.createCaptureSession(
                listOf(surface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        startRepeatingRequest()
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        Log.e(TAG, "Failed to configure capture session")
                    }
                },
                backgroundHandler
            )
        } catch (e: CameraAccessException) {
            Log.e(TAG, "Failed to create capture session", e)
        }
    }

    private fun startRepeatingRequest() {
        val camera = cameraDevice ?: return
        val session = captureSession ?: return
        val surface = imageReader?.surface ?: return

        try {
            val requestBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            requestBuilder.addTarget(surface)

            // Set auto-focus and auto-exposure
            requestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
            requestBuilder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)

            session.setRepeatingRequest(requestBuilder.build(), null, backgroundHandler)
        } catch (e: CameraAccessException) {
            Log.e(TAG, "Failed to start repeating request", e)
        }
    }

    private fun processImage(image: Image) {
        try {
            // Convert YUV to RGBA
            val rgbaData = yuv420ToRGBA(image)

            // Set input data
            nativeProcessor.setMatData(inputMatAddr, rgbaData, IMAGE_WIDTH, IMAGE_HEIGHT)

            // Process frame
            val processingTime = nativeProcessor.processFrame(inputMatAddr, outputMatAddr, processingMode)

            // Get output data
            val outputData = ByteArray(IMAGE_WIDTH * IMAGE_HEIGHT * 4)
            nativeProcessor.getMatData(outputMatAddr, outputData)

            // Render with OpenGL
            glRenderer.renderFrame(outputData, IMAGE_WIDTH, IMAGE_HEIGHT)

            // Log processing time occasionally
            if (processingTime > 0 && Math.random() < 0.1) {
                Log.d(TAG, "Processing time: ${processingTime}ms")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error processing image", e)
        }
    }

    private fun yuv420ToRGBA(image: Image): ByteArray {
        val width = image.width
        val height = image.height
        val rgbaData = ByteArray(width * height * 4)

        val yPlane = image.planes[0]
        val uPlane = image.planes[1]
        val vPlane = image.planes[2]

        val yBuffer = yPlane.buffer
        val uBuffer = uPlane.buffer
        val vBuffer = vPlane.buffer

        val yRowStride = yPlane.rowStride
        val uvRowStride = uPlane.rowStride
        val uvPixelStride = uPlane.pixelStride

        var rgbaIndex = 0

        for (y in 0 until height) {
            for (x in 0 until width) {
                val yIndex = y * yRowStride + x
                val uvIndex = (y / 2) * uvRowStride + (x / 2) * uvPixelStride

                val yValue = (yBuffer.get(yIndex).toInt() and 0xFF) - 16
                val uValue = (uBuffer.get(uvIndex).toInt() and 0xFF) - 128
                val vValue = (vBuffer.get(uvIndex).toInt() and 0xFF) - 128

                // YUV to RGB conversion
                var r = (1.164f * yValue + 1.596f * vValue).toInt()
                var g = (1.164f * yValue - 0.392f * uValue - 0.813f * vValue).toInt()
                var b = (1.164f * yValue + 2.017f * uValue).toInt()

                // Clamp values
                r = r.coerceIn(0, 255)
                g = g.coerceIn(0, 255)
                b = b.coerceIn(0, 255)

                rgbaData[rgbaIndex++] = r.toByte()
                rgbaData[rgbaIndex++] = g.toByte()
                rgbaData[rgbaIndex++] = b.toByte()
                rgbaData[rgbaIndex++] = 255.toByte() // Alpha
            }
        }

        return rgbaData
    }

    fun setProcessingMode(enableProcessing: Boolean) {
        processingMode = if (enableProcessing) 1 else 0
    }

    fun stopCamera() {
        captureSession?.close()
        captureSession = null

        cameraDevice?.close()
        cameraDevice = null

        imageReader?.close()
        imageReader = null

        if (inputMatAddr != 0L) {
            nativeProcessor.releaseMat(inputMatAddr)
            inputMatAddr = 0
        }

        if (outputMatAddr != 0L) {
            nativeProcessor.releaseMat(outputMatAddr)
            outputMatAddr = 0
        }

        stopBackgroundThread()
    }

    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground")
        backgroundThread?.start()
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        try {
            backgroundThread?.join()
            backgroundThread = null
            backgroundHandler = null
        } catch (e: InterruptedException) {
            Log.e(TAG, "Error stopping background thread", e)
        }
    }
}