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

if(MGBA_SIO_SOURCE)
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
# The libretro target omits mGBA's in-memory link cable driver.
if(NOT "${retro_sources}" MATCHES "sio/lockstep\\.c")
    target_sources(mgba_libretro PRIVATE "${mgba_source}/src/gba/sio/lockstep.c")
endif()
set_target_properties(mgba_libretro PROPERTIES PREFIX "lib" OUTPUT_NAME "multiemu_mgba_sio")
endif()

# gpSP libretro core plus the Android netpacket bridge (GBA Wireless Adapter).
if(GPSP_SOURCE)
    enable_language(ASM)
    file(REAL_PATH "${GPSP_SOURCE}" gpsp_source)
    set(gpsp_common "${gpsp_source}/libretro/libretro-common")
    set(gpsp_files
        "${gpsp_source}/bios_data.S"
        "${gpsp_source}/video.cc"
        "${gpsp_source}/cpu.cc"
        "${gpsp_source}/main.c"
        "${gpsp_source}/gba_memory.c"
        "${gpsp_source}/savestate.c"
        "${gpsp_source}/input.c"
        "${gpsp_source}/sound.c"
        "${gpsp_source}/cheats.c"
        "${gpsp_source}/memmap.c"
        "${gpsp_source}/serial.c"
        "${gpsp_source}/gbp.c"
        "${gpsp_source}/rfu.c"
        "${gpsp_source}/serial_proto.c"
        "${gpsp_source}/gba_cc_lut.c"
    )
    set(gpsp_common_files
        "${gpsp_common}/compat/compat_posix_string.c"
        "${gpsp_common}/compat/compat_strl.c"
        "${gpsp_common}/compat/fopen_utf8.c"
        "${gpsp_common}/encodings/encoding_utf.c"
        "${gpsp_common}/file/file_path.c"
        "${gpsp_common}/file/file_path_io.c"
        "${gpsp_common}/streams/file_stream.c"
        "${gpsp_common}/string/stdstring.c"
        "${gpsp_common}/time/rtime.c"
        "${gpsp_common}/vfs/vfs_implementation.c"
    )
    foreach(gpsp_file IN LISTS gpsp_files gpsp_common_files)
        if(NOT EXISTS "${gpsp_file}")
            message(FATAL_ERROR "gpSP source file not found: ${gpsp_file}")
        endif()
    endforeach()
    if(NOT EXISTS "${gpsp_source}/libretro/libretro.c")
        message(FATAL_ERROR "gpspSource must point to a gpSP source tree")
    endif()

    add_library(gpsp_rfu SHARED ${gpsp_files} ${gpsp_common_files}
        "${CMAKE_CURRENT_SOURCE_DIR}/gpsp_rfu_jni.c")
    target_include_directories(gpsp_rfu PRIVATE
        "${gpsp_source}" "${gpsp_source}/libretro" "${gpsp_common}/include")
    target_compile_definitions(gpsp_rfu PRIVATE
        HAVE_STRINGS_H HAVE_STDINT_H HAVE_INTTYPES_H LIBRETRO INLINE=inline
        FRONTEND_SUPPORTS_RGB565 NDEBUG)
    if(ANDROID_ABI STREQUAL "arm64-v8a")
        foreach(gpsp_file "${gpsp_source}/cpu_threaded.c" "${gpsp_source}/arm/arm64_stub.S")
            if(NOT EXISTS "${gpsp_file}")
                message(FATAL_ERROR "gpSP dynarec file not found: ${gpsp_file}")
            endif()
        endforeach()
        target_sources(gpsp_rfu PRIVATE
            "${gpsp_source}/cpu_threaded.c" "${gpsp_source}/arm/arm64_stub.S")
        set_source_files_properties("${gpsp_source}/cpu_threaded.c" PROPERTIES
            COMPILE_OPTIONS "-Wno-unused-variable;-Wno-unused-label")
        target_compile_definitions(gpsp_rfu PRIVATE HAVE_DYNAREC ARM64_ARCH MMAP_JIT_CACHE)
    endif()
    target_compile_options(gpsp_rfu PRIVATE -O3 -fvisibility=hidden)
    target_compile_options(gpsp_rfu PRIVATE $<$<COMPILE_LANGUAGE:CXX>:-fno-rtti -fno-exceptions>)
    set_target_properties(gpsp_rfu PROPERTIES
        PREFIX "lib" OUTPUT_NAME "multiemu_gpsp_rfu" CXX_STANDARD 11 CXX_STANDARD_REQUIRED ON)
    target_link_libraries(gpsp_rfu PRIVATE m log)
endif()
