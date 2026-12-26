# SPDX-License-Identifier: GPL-3.0-only
cmake_minimum_required(VERSION 3.22)
project(MulTiEmuGpspWindows LANGUAGES C CXX ASM)

# gpSP libretro core plus the netpacket bridge (GBA Wireless Adapter) as a Windows DLL. The JVM loads the same file twice:
# System.load for the JNI calls (GpspRfu) and JNA for the libretro API. Interpreter only: gpSP's x86-64 recompiler
# targets the System V ABI, not Windows. Build with MinGW-w64.
if(NOT EXISTS "${JNI_INCLUDE_DIR}/jni.h")
    message(FATAL_ERROR "JNI_INCLUDE_DIR must contain jni.h")
endif()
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
    message(FATAL_ERROR "GPSP_SOURCE must point to a gpSP source tree")
endif()

add_library(gpsp_rfu SHARED ${gpsp_files} ${gpsp_common_files}
    "${CMAKE_CURRENT_LIST_DIR}/../../app/src/main/cpp/gpsp_rfu_jni.c")
target_include_directories(gpsp_rfu PRIVATE
    "${gpsp_source}" "${gpsp_source}/libretro" "${gpsp_common}/include" "${JNI_INCLUDE_DIR}")
target_compile_definitions(gpsp_rfu PRIVATE
    HAVE_STRINGS_H HAVE_STDINT_H HAVE_INTTYPES_H LIBRETRO INLINE=inline
    FRONTEND_SUPPORTS_RGB565 NDEBUG)
target_compile_options(gpsp_rfu PRIVATE -O3 -pthread)
target_compile_options(gpsp_rfu PRIVATE $<$<COMPILE_LANGUAGE:CXX>:-fno-rtti -fno-exceptions>)
# libretro.h marks its own functions dllexport, which stops MinGW from exporting the rest. The JNI entry points need it.
target_link_options(gpsp_rfu PRIVATE -static -static-libgcc -static-libstdc++ -pthread -Wl,--export-all-symbols)
set_target_properties(gpsp_rfu PROPERTIES
    PREFIX "" OUTPUT_NAME "multiemu_gpsp_rfu" CXX_STANDARD 11 CXX_STANDARD_REQUIRED ON)
