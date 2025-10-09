package com.example.edgedetector

/**
 * JNI Bridge class for native OpenCV processing
 */
class NativeProcessor {

    /**
     * Process a frame with the specified mode
     *
     * @param inputAddr Address of input Mat
     * @param outputAddr Address of output Mat
     * @param mode Processing mode (0=raw, 1=canny, 2=grayscale)
     * @return Processing time in milliseconds, or -1 on error
     */
    external fun processFrame(inputAddr: Long, outputAddr: Long, mode: Int): Long

    /**
     * Create a new Mat with specified dimensions
     *
     * @param width Frame width
     * @param height Frame height
     * @return Address of the created Mat
     */
    external fun createMat(width: Int, height: Int): Long

    /**
     * Release a Mat object
     *
     * @param matAddr Address of the Mat to release
     */
    external fun releaseMat(matAddr: Long)

    /**
     * Copy byte array data into Mat
     *
     * @param matAddr Address of target Mat
     * @param data Byte array containing image data (RGBA format)
     * @param width Image width
     * @param height Image height
     */
    external fun setMatData(matAddr: Long, data: ByteArray, width: Int, height: Int)

    /**
     * Copy Mat data into byte array
     *
     * @param matAddr Address of source Mat
     * @param data Byte array to fill (must be pre-allocated)
     */
    external fun getMatData(matAddr: Long, data: ByteArray)
}