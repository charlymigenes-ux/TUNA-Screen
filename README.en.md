# TUNA-Screen

[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-39D62E)](./LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/charlymigenes-ux/TUNA-Screen?color=39D62E)](https://github.com/charlymigenes-ux/TUNA-Screen/commits/main)
[![Status](https://img.shields.io/badge/status-active%20development-e6b422)](./CHANGELOG.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-39D62E)](app/build.gradle.kts)

[![Download APK](https://img.shields.io/badge/Download_APK-v1.0.0-39D62E?style=for-the-badge&logo=android&logoColor=white)](https://github.com/charlymigenes-ux/TUNA-Screen/releases/latest)

**Languages:** [Español](README.md) · [English](README.en.md) · [Português](README.pt.md)

<table>
  <tr>
    <td><img width="380" alt="Workshop" src="screenshots/01-taller.png" /></td>
    <td><img width="380" alt="Printer dashboard" src="screenshots/02-impresora.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Laser / CNC" src="screenshots/03-laser.png" /></td>
    <td><img width="380" alt="Cameras" src="screenshots/04-camaras.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Settings and language" src="screenshots/05-ajustes.png" /></td>
    <td><img width="380" alt="NOPAL / light / red themes" src="screenshots/gif-02-impresora.gif" /></td>
  </tr>
</table>

**TUNA-Screen** is the Android client for **NOPAL**, built with Kotlin and
Jetpack Compose. The app is the touch interface; NOPAL remains the server that
integrates Klipper, Marlin, GRBL, Bambu, Elegoo, FlashForge, cameras and
accessories.

TUNA-Screen never talks to the hardware directly. Every read and action goes
through `/api/tunascreen/*` and `/ws/tunascreen`.

## Current state

- Full-screen NOPAL intro in landscape orientation.
- Android with no status bar or navigation bar while in use.
- NOPAL discovery via NSD and manual connection by IP.
- Pairing with a temporary code and a persistent token.
- Workshop, machine list, available cameras and settings.
- Official NOPAL theme, graphite and high contrast.
- Interface in Spanish, English and Portuguese (language selector in Settings).
- Automatic or manual selection of the physical profile:
  - 3.5"/4.3": essential machine.
  - 5": advanced machine.
  - 7": machine or multi-machine.
  - 10": workshop.
  - PC: full dashboard.
- Separate panels for 3D printer, laser and CNC.
- Live status via WebSocket.
- Actions enabled according to `machine.actions`; features the NOPAL driver
  does not support are not simulated.

## NOPAL contract version 1

Each machine includes:

- `capabilities`: information or function the UI can represent.
- `actions`: commands the backend can actually execute.
- `status`: normalized telemetry.

Built-in controls:

- Common: pause, resume and cancel.
- Printer: home, movement, extrusion and temperature.
- Laser: home, movement, power and air assist.
- CNC: home, movement, work zero, spindle/RPM and coolant.

The canonical document is `docs/TUNASCREEN_API.md` in the NOPAL repository.

## Build

The project uses JDK 17 and Android SDK 35.

```powershell
.\gradlew.bat assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Pairing flow

1. An administrator opens **NOPAL → Settings → TUNA-Screen** and generates a six-digit code.
2. On Android, select the NOPAL server.
3. The app redeems the code for a device token.
4. The token is kept in DataStore until you use "Forget link" in Settings.

| NOPAL: generate code | Android: connect to server |
| --- | --- |
| <img width="380" alt="NOPAL: generate code" src="screenshots/pairing-01-nopal.png"> | <img width="380" alt="Android: discover server" src="screenshots/pairing-04-descubrir.png"> |

| NOPAL: 6-digit code | Android: enter the code |
| --- | --- |
| <img width="380" alt="NOPAL: pairing code" src="screenshots/pairing-02-codigo.png"> | <img width="380" alt="Android: enter code" src="screenshots/pairing-05-emparejar.png"> |

| NOPAL: device access |
| --- |
| <img width="380" alt="NOPAL: device access" src="screenshots/pairing-03-acceso.png"> |
