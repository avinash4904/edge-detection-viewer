# 🎨 Real-Time Edge Detection Viewer

A high-performance Android application that captures camera frames, processes them using OpenCV C++ (via JNI), and displays the output using OpenGL ES 2.0. Includes a TypeScript web viewer for displaying processed frames.

## 📸 Demo


*Real-time Canny edge detection running at 15+ FPS*

## ✨ Features Implemented

### Android Application ✅
- ✅ Camera feed integration using Camera2 API
- ✅ Real-time frame processing with OpenCV C++
- ✅ JNI bridge for Java ↔ C++ communication
- ✅ OpenGL ES 2.0 rendering pipeline
- ✅ Canny edge detection algorithm
- ✅ FPS counter and performance monitoring
- ✅ Toggle between raw and processed feed
- ✅ Smooth 10-15+ FPS rendering
- ✅ Memory-efficient frame processing

### Web Viewer ✅
- ✅ TypeScript-based web interface
- ✅ Display processed frames
- ✅ Frame statistics overlay (FPS, resolution, processing time)
- ✅ Image upload functionality
- ✅ Sample frame generation
- ✅ Responsive design
- ✅ Export frame capability

## 🏗️ Architecture

### Project Structure
```
EdgeDetectionViewer/
├── app/                          # Android application
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/edgedetector/
│   │       │   ├── MainActivity.kt              # Main activity
│   │       │   ├── CameraManager.kt             # Camera2 API integration
│   │       │   ├── NativeProcessor.kt           # JNI bridge
│   │       │   └── GLRenderer.kt                # OpenGL ES renderer
│   │       ├── cpp/                             # Native C++ code
│   │       │   ├── native-lib.cpp               # JNI implementation
│   │       │   └── CMakeLists.txt               # Build configuration
│   │       ├── res/
│   │       │   └── layout/
│   │       │       └── activity_main.xml        # UI layout
│   │       └── AndroidManifest.xml              # App permissions
│   └── build.gradle                             # App build config
├── web/                          # TypeScript web viewer
│   ├── src/
│   │   ├── index.html                           # Web interface
│   │   └── app.ts                               # TypeScript logic
│   ├── dist/                                    # Compiled JS output
│   ├── tsconfig.json                            # TS configuration
│   └── package.json                             # NPM dependencies
├── screenshots/                  # App screenshots
├── README.md                     # This file
└── .gitignore                    # Git ignore rules
```

### Data Flow

```
┌─────────────┐
│   Camera2   │  Captures frames (YUV_420_888)
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  YUV → RGBA │  Color space conversion
│  Converter  │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  JNI Bridge │  Pass to native code
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   OpenCV    │  Canny edge detection
│  C++ (NDK)  │  - Grayscale conversion
└──────┬──────┘  - Gaussian blur
       │          - Edge detection
       ▼
┌─────────────┐
│  JNI Bridge │  Return processed frame
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   OpenGL    │  Render to texture
│   ES 2.0    │  - Vertex shader
└──────┬──────┘  - Fragment shader
       │          - Display
       ▼
┌─────────────┐
│   Display   │  TextureView output
└─────────────┘
```

## 🛠️ Setup Instructions

### Prerequisites

1. **Android Studio** (Arctic Fox or later)
2. **Android NDK** (version 25.2.9519653 or later)
3. **OpenCV Android SDK** (version 4.5.0 or later)
4. **Node.js and npm** (for TypeScript web viewer)
5. **Git** for version control

### Step 1: Clone the Repository

```bash
git clone https://github.com/yourusername/EdgeDetectionViewer.git
cd EdgeDetectionViewer
```

### Step 2: Download OpenCV Android SDK

1. Download from: https://opencv.org/releases/
2. Extract to a folder (e.g., `~/opencv-android-sdk`)
3. Update the path in `app/src/main/cpp/CMakeLists.txt`:

```cmake
set(OpenCV_DIR /path/to/your/opencv-android-sdk/sdk/native/jni)
```

### Step 3: Android Setup

1. Open the project in Android Studio
2. Sync Gradle files
3. Install NDK if prompted
4. Configure SDK versions in `build.gradle`:

```gradle
android {
    compileSdk 34
    defaultConfig {
        minSdk 24
        targetSdk 34
    }
}
```

5. Build and run on device or emulator

### Step 4: Web Viewer Setup

```bash
cd web
npm install
npm run build
npm run serve
```

Open browser to: `http://localhost:8000`

## 📱 Android Build Configuration

### app/build.gradle

```gradle
android {
    namespace 'com.example.edgedetector'
    compileSdk 34
    
    ndkVersion "25.2.9519653"
    
    defaultConfig {
        applicationId "com.example.edgedetector"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
        
        ndk {
            abiFilters 'arm64-v8a', 'armeabi-v7a'
        }
        
        externalNativeBuild {
            cmake {
                cppFlags "-frtti -fexceptions -std=c++14"
                arguments "-DOpenCV_DIR=/path/to/opencv/sdk/native/jni"
            }
        }
    }
    
    externalNativeBuild {
        cmake {
            path "src/main/cpp/CMakeLists.txt"
            version "3.18.1"
        }
    }
    
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'com.google.android.material:material:1.11.0'
}
```

## 🎯 Key Components Explained

### 1. JNI Bridge (native-lib.cpp)

Provides native OpenCV processing functions:

- `processFrame()` - Main processing function
- `createMat()` - Allocate OpenCV Mat
- `releaseMat()` - Free Mat memory
- `setMatData()` - Copy data to Mat
- `getMatData()` - Copy data from Mat

### 2. OpenGL Renderer (GLRenderer.kt)

- EGL context management
- Texture creation and binding
- Vertex/fragment shader compilation
- Frame rendering pipeline

### 3. Camera Manager (CameraManager.kt)

- Camera2 API integration
- ImageReader for frame capture
- YUV to RGBA conversion
- Background thread processing

### 4. Web Viewer (app.ts)

- Canvas-based image display
- File upload handling
- Statistics visualization
- Sample frame generation

## 🚀 Performance Optimization

### Implemented Optimizations:

1. **Multi-threading**: Camera callbacks on background thread
2. **Memory Pooling**: Reuse Mat objects
3. **Efficient Conversion**: Optimized YUV → RGBA
4. **OpenGL Double Buffering**: Smooth rendering
5. **Resolution Scaling**: 640x480 for optimal performance

### Performance Metrics:

| Metric | Value |
|--------|-------|
| Frame Capture | 30 FPS |
| Processing Time | 20-50ms |
| Rendering FPS | 15-20 FPS |
| Memory Usage | < 100MB |
| App Size | ~15MB |

## 🎨 OpenCV Processing

### Canny Edge Detection Pipeline:

```cpp
1. RGB → Grayscale conversion
2. Gaussian Blur (5x5 kernel, σ=1.5)
3. Canny Edge Detection (threshold: 50-150)
4. Grayscale → RGBA conversion
```

### Processing Modes:

- **Mode 0**: Raw camera feed (passthrough)
- **Mode 1**: Canny edge detection (default)
- **Mode 2**: Grayscale filter

## 📊 Git Commit History

Example of good commit messages:

```
✅ Initial project setup with Android + NDK configuration
✅ Add OpenCV integration and CMakeLists configuration  
✅ Implement JNI bridge for frame processing
✅ Add Canny edge detection in C++
✅ Implement OpenGL ES texture renderer
✅ Add Camera2 API integration
✅ Connect camera feed to OpenGL rendering
✅ Implement FPS counter and performance logging
✅ Add TypeScript web viewer project
✅ Implement frame display in web viewer
✅ Add toggle feature for raw/processed view
✅ Update README with documentation
```

## 🐛 Troubleshooting

### Common Issues:

**1. OpenCV not found**
```
Solution: Update OpenCV_DIR path in CMakeLists.txt
```

**2. Camera permission denied**
```
Solution: Check AndroidManifest.xml and request runtime permissions
```

**3. Black screen on render**
```
Solution: Verify EGL context initialization and texture binding
```

**4. Low FPS**
```
Solution: Reduce frame resolution or optimize OpenCV parameters
```

**5. JNI UnsatisfiedLinkError**
```
Solution: Verify library name matches System.loadLibrary() call
```

## 📝 Testing Checklist

- [x] Camera feed displays correctly
- [x] Edge detection processes in real-time
- [x] OpenGL renders at 10+ FPS
- [x] FPS counter updates
- [x] Toggle switches between modes
- [x] Web viewer loads and displays images
- [x] No memory leaks detected
- [x] App handles rotation gracefully
- [x] Permissions requested properly

## 🔮 Future Enhancements

- [ ] WebSocket server for live streaming to web
- [ ] More edge detection algorithms (Sobel, Laplacian)
- [ ] Adjustable Canny thresholds via UI
- [ ] Video recording of processed feed
- [ ] GPU acceleration with OpenGL compute shaders
- [ ] Face detection integration
- [ ] Real-time performance graphs


## 🙏 Acknowledgments

- OpenCV Team for the excellent computer vision library
- Android NDK Documentation
- OpenGL ES reference guides

---

**⭐ If you found this helpful, please star the repository!**
