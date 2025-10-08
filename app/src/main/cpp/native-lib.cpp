#include <jni.h>
#include <string>
#include <android/log.h>
#include <opencv2/opencv.hpp>
#include <opencv2/imgproc.hpp>

#define LOG_TAG "NativeProcessor"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

using namespace cv;

// Processing modes
enum ProcessingMode {
    MODE_RAW = 0,
    MODE_CANNY = 1,
    MODE_GRAYSCALE = 2
};

/**
 * Apply Canny edge detection to the input frame
 */
void applyCanny(Mat& input, Mat& output) {
    Mat gray, blurred;

    // Convert to grayscale
    cvtColor(input, gray, COLOR_RGBA2GRAY);

    // Apply Gaussian blur to reduce noise
    GaussianBlur(gray, blurred, Size(5, 5), 1.5);

    // Apply Canny edge detection
    Canny(blurred, output, 50, 150);

    // Convert back to RGBA for display
    cvtColor(output, output, COLOR_GRAY2RGBA);
}

/**
 * Apply grayscale filter
 */
void applyGrayscale(Mat& input, Mat& output) {
    Mat gray;
    cvtColor(input, gray, COLOR_RGBA2GRAY);
    cvtColor(gray, output, COLOR_GRAY2RGBA);
}

extern "C" {

/**
 * Process a single frame with the specified mode
 *
 * @param inputAddr Address of input Mat (CV_8UC4)
 * @param outputAddr Address of output Mat (CV_8UC4)
 * @param mode Processing mode (0=raw, 1=canny, 2=grayscale)
 * @return Processing time in milliseconds
 */
JNIEXPORT jlong JNICALL
Java_com_example_edgedetector_NativeProcessor_processFrame(
        JNIEnv* env,
        jobject thiz,
        jlong inputAddr,
        jlong outputAddr,
        jint mode) {

    auto startTime = std::chrono::high_resolution_clock::now();

    try {
        // Get Mat objects from addresses
        Mat& inputMat = *(Mat*)inputAddr;
        Mat& outputMat = *(Mat*)outputAddr;

        // Validate input
        if (inputMat.empty()) {
            LOGE("Input mat is empty");
            return -1;
        }

        // Process based on mode
        switch (mode) {
            case MODE_RAW:
                inputMat.copyTo(outputMat);
                break;

            case MODE_CANNY:
                applyCanny(inputMat, outputMat);
                break;

            case MODE_GRAYSCALE:
                applyGrayscale(inputMat, outputMat);
                break;

            default:
                LOGE("Unknown processing mode: %d", mode);
                inputMat.copyTo(outputMat);
                break;
        }

        auto endTime = std::chrono::high_resolution_clock::now();
        auto duration = std::chrono::duration_cast<std::chrono::milliseconds>(
                endTime - startTime).count();

        return duration;

    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception: %s", e.what());
        return -1;
    } catch (const std::exception& e) {
        LOGE("Standard exception: %s", e.what());
        return -1;
    }
}

/**
 * Create a new Mat object with specified dimensions
 *
 * @param width Frame width
 * @param height Frame height
 * @return Address of the created Mat
 */
JNIEXPORT jlong JNICALL
Java_com_example_edgedetector_NativeProcessor_createMat(
        JNIEnv* env,
        jobject thiz,
        jint width,
        jint height) {

    try {
        Mat* mat = new Mat(height, width, CV_8UC4);
        return (jlong)mat;
    } catch (const std::exception& e) {
        LOGE("Failed to create Mat: %s", e.what());
        return 0;
    }
}

/**
 * Release a Mat object
 *
 * @param matAddr Address of the Mat to release
 */
JNIEXPORT void JNICALL
Java_com_example_edgedetector_NativeProcessor_releaseMat(
        JNIEnv* env,
        jobject thiz,
        jlong matAddr) {

    try {
        Mat* mat = (Mat*)matAddr;
        if (mat != nullptr) {
            delete mat;
        }
    } catch (const std::exception& e) {
        LOGE("Failed to release Mat: %s", e.what());
    }
}

/**
 * Copy byte array data into Mat
 *
 * @param matAddr Address of target Mat
 * @param data Byte array containing image data
 * @param width Image width
 * @param height Image height
 */
JNIEXPORT void JNICALL
Java_com_example_edgedetector_NativeProcessor_setMatData(
        JNIEnv* env,
        jobject thiz,
        jlong matAddr,
        jbyteArray data,
        jint width,
        jint height) {

    try {
        Mat* mat = (Mat*)matAddr;
        if (mat == nullptr) {
            LOGE("Mat pointer is null");
            return;
        }

        // Get byte array
        jbyte* bytes = env->GetByteArrayElements(data, nullptr);
        if (bytes == nullptr) {
            LOGE("Failed to get byte array");
            return;
        }

        // Copy data to Mat
        memcpy(mat->data, bytes, width * height * 4);

        // Release byte array
        env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);

    } catch (const std::exception& e) {
        LOGE("Failed to set Mat data: %s", e.what());
    }
}

/**
 * Copy Mat data into byte array
 *
 * @param matAddr Address of source Mat
 * @param data Byte array to fill
 */
JNIEXPORT void JNICALL
Java_com_example_edgedetector_NativeProcessor_getMatData(
        JNIEnv* env,
        jobject thiz,
        jlong matAddr,
        jbyteArray data) {

    try {
        Mat* mat = (Mat*)matAddr;
        if (mat == nullptr || mat->empty()) {
            LOGE("Mat is null or empty");
            return;
        }

        // Get byte array
        jbyte* bytes = env->GetByteArrayElements(data, nullptr);
        if (bytes == nullptr) {
            LOGE("Failed to get byte array");
            return;
        }

        // Copy Mat data to byte array
        memcpy(bytes, mat->data, mat->total() * mat->elemSize());

        // Release byte array
        env->ReleaseByteArrayElements(data, bytes, 0);

    } catch (const std::exception& e) {
        LOGE("Failed to get Mat data: %s", e.what());
    }
}

} // extern "C"