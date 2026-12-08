# TUNA-Screen

[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-39D62E)](./LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/charlymigenes-ux/TUNA-Screen?color=39D62E)](https://github.com/charlymigenes-ux/TUNA-Screen/commits/main)
[![Status](https://img.shields.io/badge/status-active%20development-e6b422)](./CHANGELOG.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-39D62E)](app/build.gradle.kts)

[![Descargar APK](https://img.shields.io/badge/Descargar_APK-v1.0.0-39D62E?style=for-the-badge&logo=android&logoColor=white)](https://github.com/charlymigenes-ux/TUNA-Screen/releases/latest)

**Idiomas:** [Español](README.md) · [English](README.en.md) · [Português](README.pt.md)

<table>
  <tr>
    <td><img width="380" alt="Taller" src="screenshots/01-taller.png" /></td>
    <td><img width="380" alt="Tablero de impresora" src="screenshots/02-impresora.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Láser / CNC" src="screenshots/03-laser.png" /></td>
    <td><img width="380" alt="Cámaras" src="screenshots/04-camaras.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Ajustes e idioma" src="screenshots/05-ajustes.png" /></td>
    <td><img width="380" alt="Temas NOPAL / claro / rojo" src="screenshots/gif-02-impresora.gif" /></td>
  </tr>
</table>

**TUNA-Screen** es el cliente Android de **NOPAL**, construido con Kotlin y
Jetpack Compose. La app es la interfaz táctil; NOPAL sigue siendo el servidor
que integra Klipper, Marlin, GRBL, Bambu, Elegoo, FlashForge, cámaras y
accesorios.

TUNA-Screen nunca se conecta directamente al hardware. Toda lectura y acción
pasa por `/api/tunascreen/*` y `/ws/tunascreen`.

## Estado actual

- Intro NOPAL en pantalla completa y orientación horizontal.
- Android sin barra de estado ni barra de navegación durante el uso.
- Descubrimiento de NOPAL por NSD y conexión manual por IP.
- Emparejamiento con código temporal y token persistente.
- Taller, lista de máquinas, cámaras disponibles y ajustes.
- Tema oficial NOPAL, grafito y alto contraste.
- Interfaz en español, inglés y portugués (selector de idioma en Ajustes).
- Selección automática o manual del perfil físico:
  - 3.5"/4.3": máquina esencial.
  - 5": máquina avanzada.
  - 7": máquina o multimáquina.
  - 10": taller.
  - PC: dashboard completo.
- Paneles distintos para impresora 3D, láser y CNC.
- Estado en vivo por WebSocket.
- Acciones habilitadas según `machine.actions`; no se simulan funciones que
  el driver de NOPAL no soporte.

## Contrato NOPAL versión 1

Cada máquina incluye:

- `capabilities`: información o función que la UI puede representar.
- `actions`: órdenes que el backend realmente puede ejecutar.
- `status`: telemetría normalizada.

Controles integrados:

- Comunes: pausar, reanudar y cancelar.
- Impresora: home, movimiento, extrusión y temperatura.
- Láser: home, movimiento, potencia y air assist.
- CNC: home, movimiento, cero de trabajo, husillo/RPM y refrigerante.

El documento canónico está en `docs/TUNASCREEN_API.md` del repositorio NOPAL.

## Compilar

El proyecto usa JDK 17 y Android SDK 35.

```powershell
.\gradlew.bat assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Flujo de emparejamiento

1. Un administrador abre **NOPAL → Configuración → TUNA-Screen** y genera un código de seis dígitos.
2. En Android se selecciona el servidor NOPAL.
3. La app canjea el código por un token de dispositivo.
4. El token se conserva en DataStore hasta usar "Olvidar vínculo" en Ajustes.

| NOPAL: generar código | Android: conectar al servidor |
| --- | --- |
| <img width="380" alt="NOPAL: generar código" src="screenshots/pairing-01-nopal.png"> | <img width="380" alt="Android: descubrir servidor" src="screenshots/pairing-04-descubrir.png"> |

| NOPAL: código de 6 dígitos | Android: escribir el código |
| --- | --- |
| <img width="380" alt="NOPAL: código de emparejamiento" src="screenshots/pairing-02-codigo.png"> | <img width="380" alt="Android: escribir código" src="screenshots/pairing-05-emparejar.png"> |

| NOPAL: acceso del dispositivo |
| --- |
| <img width="380" alt="NOPAL: acceso del dispositivo" src="screenshots/pairing-03-acceso.png"> |
