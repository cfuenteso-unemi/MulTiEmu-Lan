# SPDX-License-Identifier: GPL-3.0-only
cmake_minimum_required(VERSION 3.22)
project(MulTiEmuSioWindows LANGUAGES C CXX)

# The official mGBA libretro core plus the link cable bridge, as a Windows DLL. The JVM loads the same file twice:
# System.load for the JNI calls and JNA for the libretro API, so both see one instance. Build with MinGW-w64.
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
    message(FATAL_ERROR "MGBA_SIO_SOURCE must point to an mGBA source tree with SIO and libretro")
endif()
if(NOT EXISTS "${JNI_INCLUDE_DIR}/jni.h")
    message(FATAL_ERROR "JNI_INCLUDE_DIR must contain jni.h")
endif()
add_subdirectory("${mgba_source}" mgba)
get_target_property(retro_sources mgba_libretro SOURCES)
list(REMOVE_ITEM retro_sources "${retro_dir}/libretro.c")
# vfs-w32.c needs mGBA directory support, which this build leaves off.
list(FILTER retro_sources EXCLUDE REGEX "vfs-w32\\.c$")
set_property(TARGET mgba_libretro PROPERTY SOURCES "${retro_sources}")
target_sources(mgba_libretro PRIVATE "${CMAKE_CURRENT_LIST_DIR}/../app/src/main/cpp/mgba_sio_jni.c")
target_include_directories(mgba_libretro PRIVATE "${retro_dir}" "${JNI_INCLUDE_DIR}")
target_compile_options(mgba_libretro PRIVATE -O2)
# The libretro target omits mGBA's in-memory link cable driver.
if(NOT "${retro_sources}" MATCHES "sio/lockstep\\.c")
    target_sources(mgba_libretro PRIVATE "${mgba_source}/src/gba/sio/lockstep.c")
endif()
# libretro.h marks its own functions dllexport, which stops MinGW from exporting the rest. The JNI entry points need it.
target_link_options(mgba_libretro PRIVATE -static -static-libgcc -Wl,--export-all-symbols)
set_target_properties(mgba_libretro PROPERTIES PREFIX "" OUTPUT_NAME "multiemu_mgba_sio")

