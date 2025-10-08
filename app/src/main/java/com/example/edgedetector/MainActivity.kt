//package com.example.edgedetector
//
//import androidx.appcompat.app.AppCompatActivity
//import android.os.Bundle
//import android.widget.TextView
//import com.example.edgedetector.databinding.ActivityMainBinding
//
//class MainActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityMainBinding
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityMainBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // Example of a call to a native method
//        binding.sampleText.text = stringFromJNI()
//    }
//
//    /**
//     * A native method that is implemented by the 'edgedetectionviewer' native library,
//     * which is packaged with this application.
//     */
//    external fun stringFromJNI(): String
//
//    companion object {
//        // Used to load the 'edgedetectionviewer' library on application startup.
//        init {
//            System.loadLibrary("edgedetectionviewer")
//        }
//    }
//}
package com.example.edgedetector

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.view.TextureView
import android.widget.Button
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var textureView: TextureView
    private lateinit var fpsTextView: TextView
    private lateinit var toggleButton: Button
    private lateinit var cameraManager: CameraManager
    private lateinit var glRenderer: GLRenderer

    private var isProcessingEnabled = true
    private var fpsCounter = FPSCounter()

    companion object {
        private const val REQUEST_CAMERA_PERMISSION = 200

        init {
            System.loadLibrary("edgedetector")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textureView = findViewById(R.id.textureView)
        fpsTextView = findViewById(R.id.fpsTextView)
        toggleButton = findViewById(R.id.toggleButton)

        // Initialize components
        glRenderer = GLRenderer(this)
        cameraManager = CameraManager(this, glRenderer, fpsCounter)

        // Setup button listener
        toggleButton.setOnClickListener {
            isProcessingEnabled = !isProcessingEnabled
            cameraManager.setProcessingMode(isProcessingEnabled)
            toggleButton.text = if (isProcessingEnabled) "Show Raw Feed" else "Show Edge Detection"
        }

        // Setup TextureView
        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                glRenderer.initialize(surface, width, height)
                checkCameraPermissionAndStart()
            }

            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                glRenderer.updateSize(width, height)
            }

            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                cameraManager.stopCamera()
                return true
            }

            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                // Update FPS counter
                fpsCounter.update()
                updateFPSDisplay()
            }
        }
    }

    private fun checkCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        } else {
            startCamera()
        }
    }

    private fun startCamera() {
        try {
            cameraManager.startCamera(textureView)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to start camera: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun updateFPSDisplay() {
        runOnUiThread {
            fpsTextView.text = "FPS: ${fpsCounter.getFPS()}"
        }
    }

    override fun onPause() {
        super.onPause()
        cameraManager.stopCamera()
    }

    override fun onResume() {
        super.onResume()
        if (textureView.isAvailable) {
            startCamera()
        }
    }

    // FPS Counter class
    inner class FPSCounter {
        private var frameCount = 0
        private var lastTime = System.currentTimeMillis()
        private var fps = 0

        fun update() {
            frameCount++
            val currentTime = System.currentTimeMillis()
            val elapsed = currentTime - lastTime

            if (elapsed >= 1000) {
                fps = (frameCount * 1000 / elapsed).toInt()
                frameCount = 0
                lastTime = currentTime
            }
        }

        fun getFPS(): Int = fps
    }
}