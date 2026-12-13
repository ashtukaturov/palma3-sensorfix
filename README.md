# Palma 3 Sensor Fix

A tiny Android helper app that restores deep sleep on the Onyx Boox Palma 3 when a screen lock (PIN) is set.

## The problem

With a PIN set, the Palma 3 drains about 1% per hour while asleep (2–3 days of standby instead of weeks).

- Onyx replaces the stock doze component with its own (`OnyxDaydreamService`), which keeps the display in DOZE instead of OFF.
- SystemUI's lock-screen false-touch filter (`FalsingCollectorImpl`) therefore never sees "screen off" and keeps the wake-up proximity sensor registered at 20 ms.
- The sensor hub then aborts every kernel suspend attempt (`Pending Wakeup Sources: smp2p-sleepstate`), so the CPU never sleeps.

Observed on firmware 4.3.1 (Android 16). Measured: ~50 mA asleep before, ~4.7 mA with the fix (3% in 32 hours).

## The fix

Putting the sensor service into RESTRICTED mode powers the sensor down:

```bash
adb shell dumpsys sensorservice restrict com.android.server
```

That mode is lost on reboot. This app re-applies it at every boot (`LOCKED_BOOT_COMPLETED` / `BOOT_COMPLETED`) by calling `Debug.dumpService("sensorservice", …, {"restrict", "com.android.server"})`. Opening the app re-applies it too and shows the current mode.

The "Sensors Off" developer tile does **not** help: it blocks sensor data but leaves the sensor running.

## Side effects

- Only sensor clients inside the Android system server (names containing `com.android.server`) keep working: auto-rotate and system auto-brightness. SystemUI's lock-screen proximity listener, which causes the drain, is blocked.
- Sensors are unavailable to ordinary apps (step counters, compass apps, games) while the mode is active.
- PIN, fingerprint, camera and microphone are unaffected.
- The app holds `android.permission.DUMP` (read access to system diagnostics). It requests no network permission.

To undo until the next boot: `adb shell dumpsys sensorservice enable`. To undo for good, uninstall the app.

## Build and install

Needs the Android SDK (build-tools and one platform) and a JDK; Android Studio's bundled JDK is picked up automatically on macOS.

```bash
./build.sh
adb install -r sensorfix.apk
adb shell pm grant local.palma3.sensorfix android.permission.DUMP
adb shell am start -n local.palma3.sensorfix/.MainActivity
```

The app must be launched once (last command) or Android will not deliver boot events to it. USB debugging is only needed for installation and can be switched off afterwards.

`build.sh` creates a local signing key (`sensorfix.keystore`, git-ignored) on first run. Keep it if you want to update the app later without uninstalling.

## Verify

```bash
adb shell dumpsys sensorservice | grep "^Mode"
```

should print `Mode : RESTRICTED : com.android.server` after a reboot.

## Note on installing

After `adb install`, launch the app and wait about a minute before rebooting. Android saves the "has been launched" state with a delay; rebooting immediately leaves the app in the stopped state and it will not run at boot.
