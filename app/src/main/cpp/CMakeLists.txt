# SPDX-License-Identifier: GPL-3.0-only
cmake_minimum_required(VERSION 3.22)
project(MulTiEmuSio LANGUAGES C CXX)

# Build the official mGBA libretro frontend with the Android SIO bridge.
set(BUILD_LIBRETRO ON CACHE BOOL "" FORCE)
set(SKIP_LIBRARY ON CACHE BOOL "" FORCE)
set(DISABLE_DEPS ON CACHE BOOL "" FORCE)
set(BUILD_QT OFF CACHE BOOL "" FORCE)
set(BUILD_SDL OFF CACHE BOOL "" FORCE)
set(BUILD_GL OFF CACHE BOOL "" FORCE)
set(BUILD_GLES2 OFF CACHE BOOL "" FORCE)
set(BUILD_GLES3 OFF CACHE BOOL "" FORCE)
set(BUILD_LTO OFF CACHE BOOL "" FORCE)
set(M_CORE_GBA ON CACHE BOOL "" FORCE)
set(M_CORE_GB OFF CACHE BOOL "" FORCE)
set(BINARY_NAME mgba)

file(REAL_PATH "${MGBA_SIO_SOURCE}" mgba_source)
set(retro_dir "${mgba_source}/src/platform/libretro")
if(NOT EXISTS "${mgba_source}/include/mgba/internal/gba/sio.h"
   OR NOT EXISTS "${retro_dir}/libretro.c")
    message(FATAL_ERROR "mgbaSioSource must point to an mGBA source tree with SIO and libretro")
endif()
add_subdirectory("${mgba_source}" mgba)
get_target_property(retro_sources mgba_libretro SOURCES)
list(REMOVE_ITEM retro_sources "${retro_dir}/libretro.c")
set_property(TARGET mgba_libretro PROPERTY SOURCES "${retro_sources}")
target_sources(mgba_libretro PRIVATE "${CMAKE_CURRENT_SOURCE_DIR}/mgba_sio_jni.c")
target_include_directories(mgba_libretro PRIVATE "${retro_dir}")
target_compile_options(mgba_libretro PRIVATE -O2)
target_link_options(mgba_libretro PRIVATE
    "-Wl,--wrap=GBASIOWriteRegister"
    "-Wl,--wrap=GBASIOWriteSIOCNT"
    "-Wl,--wrap=GBASIOWriteRCNT")
set_target_properties(mgba_libretro PROPERTIES PREFIX "lib" OUTPUT_NAME "multiemu_mgba_sio")
