# SPDX-License-Identifier: GPL-3.0-only
<#
.SYNOPSIS
  Compila multiemu_mgba_sio.dll (mGBA libretro con el cable virtual) para Windows y la copia a %APPDATA%\MulTiEmu-Lan\cores.
.DESCRIPTION
  Necesita: el codigo de mGBA con SIO (el mismo que usa Android), CMake y Ninja (vienen con el SDK de Android),
  un compilador MinGW-w64 (gcc) y jni.h (viene en el NDK de Android).
  Si falta gcc: winget install -e --id BrechtSanders.WinLibs.POSIX.UCRT   (y abre una terminal nueva)
    .\desktop-native\build-gba-bridge.ps1
#>
[CmdletBinding()]
param(
    [string]$MgbaSource = 'C:\dev\mgba',
    [string]$Repo = ''
)
$ErrorActionPreference = 'Stop'
if (-not $Repo) { $Repo = Split-Path -Parent $PSScriptRoot }

function First-Path($candidates) {
    foreach ($c in $candidates) {
        $found = @(Get-ChildItem -Path $c -ErrorAction SilentlyContinue | Sort-Object FullName -Descending)
        if ($found.Count -gt 0) { return $found[0].FullName }
    }
    return $null
}

$sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'

$cmake = $null
$cmd = Get-Command cmake -ErrorAction SilentlyContinue
if ($cmd) { $cmake = $cmd.Source } else { $cmake = First-Path @("$sdk\cmake\*\bin\cmake.exe") }
if (-not $cmake) { throw 'No encuentro CMake. Instala CMake desde Android Studio (SDK Manager > SDK Tools > CMake).' }

$ninja = $null
$cmd = Get-Command ninja -ErrorAction SilentlyContinue
if ($cmd) { $ninja = $cmd.Source } else { $ninja = First-Path @("$sdk\cmake\*\bin\ninja.exe", (Join-Path (Split-Path $cmake) 'ninja.exe')) }
if (-not $ninja) { throw 'No encuentro Ninja. Viene con el CMake del SDK de Android.' }

$gcc = $null
$cmd = Get-Command gcc -ErrorAction SilentlyContinue
if ($cmd) { $gcc = $cmd.Source }
if (-not $gcc) {
    $gcc = First-Path @(
        "$env:LOCALAPPDATA\Microsoft\WinGet\Packages\BrechtSanders.WinLibs*\mingw64\bin\gcc.exe",
        'C:\msys64\ucrt64\bin\gcc.exe', 'C:\msys64\mingw64\bin\gcc.exe', 'C:\mingw64\bin\gcc.exe', 'C:\ProgramData\mingw64\mingw64\bin\gcc.exe'
    )
}
if (-not $gcc) {
    throw "No encuentro un compilador MinGW-w64 (gcc). Instalalo con:`n  winget install -e --id BrechtSanders.WinLibs.POSIX.UCRT`ny abre una terminal nueva."
}
$gccDir = Split-Path $gcc
$gpp = Join-Path $gccDir 'g++.exe'
if (-not (Test-Path $gpp)) { throw "Falta g++.exe junto a $gcc" }
& $gcc --version | Select-Object -First 1
& $gcc -dumpmachine

$jni = First-Path @("$sdk\ndk\*\toolchains\llvm\prebuilt\windows-x86_64\sysroot\usr\include\jni.h")
if (-not $jni -and $env:JAVA_HOME) { $jni = First-Path @("$env:JAVA_HOME\include\jni.h") }
if (-not $jni) { throw 'No encuentro jni.h. Instala el NDK desde Android Studio o define JAVA_HOME con un JDK completo.' }

if (-not (Test-Path (Join-Path $MgbaSource 'include\mgba\internal\gba\sio.h'))) {
    throw "$MgbaSource no parece el mGBA con SIO (falta include\mgba\internal\gba\sio.h)."
}

$build = Join-Path $Repo 'build\gba-bridge'
$jniDir = Join-Path $build 'jni'
New-Item -ItemType Directory -Force -Path $jniDir | Out-Null
Copy-Item $jni (Join-Path $jniDir 'jni.h') -Force

$env:PATH = "$gccDir;$(Split-Path $cmake);$(Split-Path $ninja);$env:PATH"
$source = (Join-Path $Repo 'desktop-native') -replace '\\', '/'
$mgba = $MgbaSource -replace '\\', '/'
Write-Host "Configurando con $cmake" -ForegroundColor Cyan
& $cmake -S $source -B $build -G Ninja '-DCMAKE_BUILD_TYPE=Release' "-DCMAKE_MAKE_PROGRAM=$ninja" `
    "-DCMAKE_C_COMPILER=$gcc" "-DCMAKE_CXX_COMPILER=$gpp" "-DMGBA_SIO_SOURCE=$mgba" "-DJNI_INCLUDE_DIR=$($jniDir -replace '\\', '/')"
if ($LASTEXITCODE -ne 0) { throw 'CMake no pudo configurar. Pega el primer error.' }
& $cmake --build $build --target mgba_libretro
if ($LASTEXITCODE -ne 0) { throw 'La compilacion fallo. Pega el primer error.' }

$dll = Get-ChildItem -Path $build -Recurse -Filter 'multiemu_mgba_sio.dll' | Select-Object -First 1
if (-not $dll) { throw 'No se genero multiemu_mgba_sio.dll.' }

$objdump = Join-Path $gccDir 'objdump.exe'
if (Test-Path $objdump) {
    $exports = & $objdump -p $dll.FullName | Select-String -Pattern 'Java_com_multiemulan_shared_lan_gba_GbaSio_|retro_run'
    $jniCount = @($exports | Where-Object { $_ -match 'Java_com_multiemulan' }).Count
    $retro = @($exports | Where-Object { $_ -match 'retro_run' }).Count
    Write-Host "Exportaciones: $jniCount funciones JNI y $retro de libretro."
    if ($jniCount -lt 6 -or $retro -lt 1) { throw 'Faltan exportaciones en la DLL. Pega esta salida.' }
}

$target = Join-Path $env:APPDATA 'MulTiEmu-Lan\cores'
New-Item -ItemType Directory -Force -Path $target | Out-Null
Copy-Item $dll.FullName (Join-Path $target 'multiemu_mgba_sio.dll') -Force
Write-Host "Listo: $(Join-Path $target 'multiemu_mgba_sio.dll')" -ForegroundColor Green

