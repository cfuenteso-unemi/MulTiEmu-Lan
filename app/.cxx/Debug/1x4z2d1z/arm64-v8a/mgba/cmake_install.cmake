# Install script for directory: C:/dev/mgba

# Set the install prefix
if(NOT DEFINED CMAKE_INSTALL_PREFIX)
  set(CMAKE_INSTALL_PREFIX "C:/Program Files (x86)/MulTiEmuSio")
endif()
string(REGEX REPLACE "/$" "" CMAKE_INSTALL_PREFIX "${CMAKE_INSTALL_PREFIX}")

# Set the install configuration name.
if(NOT DEFINED CMAKE_INSTALL_CONFIG_NAME)
  if(BUILD_TYPE)
    string(REGEX REPLACE "^[^A-Za-z0-9_]+" ""
           CMAKE_INSTALL_CONFIG_NAME "${BUILD_TYPE}")
  else()
    set(CMAKE_INSTALL_CONFIG_NAME "Debug")
  endif()
  message(STATUS "Install configuration: \"${CMAKE_INSTALL_CONFIG_NAME}\"")
endif()

# Set the component getting installed.
if(NOT CMAKE_INSTALL_COMPONENT)
  if(COMPONENT)
    message(STATUS "Install component: \"${COMPONENT}\"")
    set(CMAKE_INSTALL_COMPONENT "${COMPONENT}")
  else()
    set(CMAKE_INSTALL_COMPONENT)
  endif()
endif()

# Install shared libraries without execute permission?
if(NOT DEFINED CMAKE_INSTALL_SO_NO_EXE)
  set(CMAKE_INSTALL_SO_NO_EXE "0")
endif()

# Is this installation the result of a crosscompile?
if(NOT DEFINED CMAKE_CROSSCOMPILING)
  set(CMAKE_CROSSCOMPILING "TRUE")
endif()

# Set default install directory permissions.
if(NOT DEFINED CMAKE_OBJDUMP)
  set(CMAKE_OBJDUMP "C:/Users/Carloss/AppData/Local/Android/Sdk/ndk/28.2.13676358/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-objdump.exe")
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgba_libretrox" OR NOT CMAKE_INSTALL_COMPONENT)
  if(EXISTS "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so" AND
     NOT IS_SYMLINK "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so")
    file(RPATH_CHECK
         FILE "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so"
         RPATH "")
  endif()
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/lib" TYPE SHARED_LIBRARY FILES "C:/dev/MulTiEmu-Lan/app/build/intermediates/cxx/Debug/1x4z2d1z/obj/arm64-v8a/libmultiemu_mgba_sio.so")
  if(EXISTS "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so" AND
     NOT IS_SYMLINK "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so")
    if(CMAKE_INSTALL_DO_STRIP)
      execute_process(COMMAND "C:/Users/Carloss/AppData/Local/Android/Sdk/ndk/28.2.13676358/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-strip.exe" "$ENV{DESTDIR}${CMAKE_INSTALL_PREFIX}/lib/libmultiemu_mgba_sio.so")
    endif()
  endif()
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgba-devx" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/include" TYPE DIRECTORY FILES "C:/dev/mgba/include/mgba" FILES_MATCHING REGEX "/[^/]*\\.h$")
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgba-devx" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/include" TYPE DIRECTORY FILES "C:/dev/mgba/include/mgba-util" FILES_MATCHING REGEX "/[^/]*\\.h$")
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgba-devx" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/include/mgba" TYPE FILE FILES "C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/include/mgba/flags.h")
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgbax" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/share/doc/mGBA/licenses" TYPE FILE FILES "C:/dev/mgba/res/licenses/inih.txt")
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgbax" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/share/doc/mGBA" TYPE FILE FILES
    "C:/dev/mgba/README.md"
    "C:/dev/mgba/README_DE.md"
    "C:/dev/mgba/README_ES.md"
    "C:/dev/mgba/README_JP.md"
    "C:/dev/mgba/README_ZH_CN.md"
    )
endif()

if("x${CMAKE_INSTALL_COMPONENT}x" STREQUAL "xmgbax" OR NOT CMAKE_INSTALL_COMPONENT)
  file(INSTALL DESTINATION "${CMAKE_INSTALL_PREFIX}/share/doc/mGBA" TYPE FILE FILES
    "C:/dev/mgba/CHANGES"
    "C:/dev/mgba/LICENSE"
    )
endif()

if(NOT CMAKE_INSTALL_LOCAL_ONLY)
  # Include the install script for each subdirectory.
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/debugger/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/feature/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/script/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/arm/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/core/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/gb/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/gba/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/sm83/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/src/util/cmake_install.cmake")
  include("C:/dev/MulTiEmu-Lan/app/.cxx/Debug/1x4z2d1z/arm64-v8a/mgba/test/cmake_install.cmake")

endif()

