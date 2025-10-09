cmake_minimum_required(VERSION 3.18.1)

project("edgedetector")

# Set C++ standard
set(CMAKE_CXX_STANDARD 14)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# OpenCV configuration
# Update this path to your OpenCV Android SDK location
set(OpenCV_DIR ${CMAKE_SOURCE_DIR}C:/Users/ashut/Downloads/opencv-4.11.0-android-sdk/sdk/native/jni)

# Find OpenCV package
find_package(OpenCV REQUIRED)

# Include OpenCV headers
include_directories(${OpenCV_INCLUDE_DIRS})

# Add source files
add_library(
        edgedetector
        SHARED
        native-lib.cpp
)

# Link libraries
target_link_libraries(
        edgedetector
        ${OpenCV_LIBS}
        android
        log
        GLESv2
        EGL
)

# Compiler flags
target_compile_options(edgedetector PRIVATE
        -frtti
        -fexceptions
        -Wall
        -Wextra
)

# Add definitions
target_compile_definitions(edgedetector PRIVATE
        -DANDROID
)

# Strip symbols in release mode
if(CMAKE_BUILD_TYPE STREQUAL "Release")
    set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -s")
endif()