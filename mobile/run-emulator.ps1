# Launch Pixel 9 Pro Android Emulator (using D: drive space), bring window on-screen, install debug APK, and open InstaTax.ai
$ErrorActionPreference = "Stop"
$sdk = "C:\Users\hk249\AppData\Local\Android\Sdk"
$adb = "$sdk\platform-tools\adb.exe"
$emulator = "$sdk\emulator\emulator.exe"
$mobileDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$env:ANDROID_AVD_HOME = Join-Path $mobileDir ".emulator_data\avd"
$apk = Join-Path $mobileDir "composeApp\build\outputs\apk\debug\composeApp-debug.apk"

if (-not (Test-Path $apk)) {
    Write-Host "Building InstaTax debug APK..." -ForegroundColor Cyan
    Push-Location $mobileDir
    .\gradlew.bat :composeApp:assembleDebug
    Pop-Location
}

& $adb start-server | Out-Null
$running = (& $adb devices) -match "emulator-\d+\s+device"
if (-not $running) {
    Write-Host "Starting Pixel_9_Pro Android Emulator on D: drive..." -ForegroundColor Cyan
    Start-Process -FilePath $emulator -ArgumentList "-avd Pixel_9_Pro -no-snapshot-load -no-snapshot-save"
}

Add-Type @"
using System;
using System.Runtime.InteropServices;
public class EmuWinPos {
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr hWnd, IntPtr hWndInsertAfter, int X, int Y, int cx, int cy, uint uFlags);
}
"@ -ErrorAction SilentlyContinue

Write-Host "Waiting for Android Emulator window & boot..." -ForegroundColor Yellow
for ($i = 0; $i -lt 90; $i++) {
    $proc = Get-Process -Name "qemu-system-x86_64" -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($proc -and $proc.MainWindowHandle -ne [IntPtr]::Zero) {
        [EmuWinPos]::ShowWindow($proc.MainWindowHandle, 9) | Out-Null
        [EmuWinPos]::SetWindowPos($proc.MainWindowHandle, [IntPtr]::Zero, 140, 20, 0, 0, 0x0001) | Out-Null
    }
    $boot = (& $adb shell getprop sys.boot_completed 2>$null)
    if ($boot -and $boot.Trim() -eq "1") { break }
    Start-Sleep -Seconds 2
}

$proc = Get-Process -Name "qemu-system-x86_64" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($proc -and $proc.MainWindowHandle -ne [IntPtr]::Zero) {
    [EmuWinPos]::ShowWindow($proc.MainWindowHandle, 9) | Out-Null
    [EmuWinPos]::SetWindowPos($proc.MainWindowHandle, [IntPtr]::Zero, 140, 20, 0, 0, 0x0001) | Out-Null
    [EmuWinPos]::SetForegroundWindow($proc.MainWindowHandle) | Out-Null
}

Write-Host "Installing and launching InstaTax.ai..." -ForegroundColor Green
& $adb install -r $apk
& $adb shell am start -n ai.instatax.mobile/ai.instatax.mobile.MainActivity
Write-Host "InstaTax.ai is now live and visible on screen!" -ForegroundColor Green
