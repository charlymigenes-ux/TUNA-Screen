# TUNA-Screen

[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-39D62E)](./LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/charlymigenes-ux/TUNA-Screen?color=39D62E)](https://github.com/charlymigenes-ux/TUNA-Screen/commits/main)
[![Status](https://img.shields.io/badge/status-active%20development-e6b422)](./CHANGELOG.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-39D62E)](app/build.gradle.kts)

[![Baixar APK](https://img.shields.io/badge/Baixar_APK-v1.0.0-39D62E?style=for-the-badge&logo=android&logoColor=white)](https://github.com/charlymigenes-ux/TUNA-Screen/releases/latest)

**Idiomas:** [Español](README.md) · [English](README.en.md) · [Português](README.pt.md)

<table>
  <tr>
    <td><img width="380" alt="Oficina" src="screenshots/01-taller.png" /></td>
    <td><img width="380" alt="Painel da impressora" src="screenshots/02-impresora.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Laser / CNC" src="screenshots/03-laser.png" /></td>
    <td><img width="380" alt="Câmeras" src="screenshots/04-camaras.png" /></td>
  </tr>
  <tr>
    <td><img width="380" alt="Ajustes e idioma" src="screenshots/05-ajustes.png" /></td>
    <td><img width="380" alt="Temas NOPAL / claro / vermelho" src="screenshots/gif-02-impresora.gif" /></td>
  </tr>
</table>

**TUNA-Screen** é o cliente Android do **NOPAL**, construído com Kotlin e
Jetpack Compose. O app é a interface de toque; o NOPAL continua sendo o
servidor que integra Klipper, Marlin, GRBL, Bambu, Elegoo, FlashForge,
câmeras e acessórios.

O TUNA-Screen nunca fala diretamente com o hardware. Toda leitura e ação passa
por `/api/tunascreen/*` e `/ws/tunascreen`.

## Estado atual

- Intro do NOPAL em tela cheia e orientação horizontal.
- Android sem barra de status nem barra de navegação durante o uso.
- Descoberta do NOPAL por NSD e conexão manual por IP.
- Emparelhamento com código temporário e token persistente.
- Oficina, lista de máquinas, câmeras disponíveis e ajustes.
- Tema oficial NOPAL, grafite e alto contraste.
- Interface em espanhol, inglês e português (seletor de idioma em Ajustes).
- Seleção automática ou manual do perfil físico:
  - 3.5"/4.3": máquina essencial.
  - 5": máquina avançada.
  - 7": máquina ou multimáquina.
  - 10": oficina.
  - PC: painel completo.
- Painéis distintos para impressora 3D, laser e CNC.
- Estado ao vivo via WebSocket.
- Ações habilitadas conforme `machine.actions`; não se simulam funções que o
  driver do NOPAL não suporta.

## Contrato NOPAL versão 1

Cada máquina inclui:

- `capabilities`: informação ou função que a UI pode representar.
- `actions`: ordens que o backend realmente pode executar.
- `status`: telemetria normalizada.

Controles integrados:

- Comuns: pausar, retomar e cancelar.
- Impressora: home, movimento, extrusão e temperatura.
- Laser: home, movimento, potência e air assist.
- CNC: home, movimento, zero de trabalho, fuso/RPM e refrigerante.

O documento canônico está em `docs/TUNASCREEN_API.md` do repositório NOPAL.

## Compilar

O projeto usa JDK 17 e Android SDK 35.

```powershell
.\gradlew.bat assembleDebug
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Fluxo de emparelhamento

1. Um administrador abre **NOPAL → Configurações → TUNA-Screen** e gera um código de seis dígitos.
2. No Android, selecione o servidor NOPAL.
3. O app troca o código por um token de dispositivo.
4. O token fica guardado no DataStore até você usar "Esquecer vínculo" em Ajustes.

| NOPAL: gerar código | Android: conectar ao servidor |
| --- | --- |
| <img width="380" alt="NOPAL: gerar código" src="screenshots/pairing-01-nopal.png"> | <img width="380" alt="Android: descobrir servidor" src="screenshots/pairing-04-descubrir.png"> |

| NOPAL: código de 6 dígitos | Android: escrever o código |
| --- | --- |
| <img width="380" alt="NOPAL: código de emparelhamento" src="screenshots/pairing-02-codigo.png"> | <img width="380" alt="Android: escrever código" src="screenshots/pairing-05-emparejar.png"> |

| NOPAL: acesso do dispositivo |
| --- |
| <img width="380" alt="NOPAL: acesso do dispositivo" src="screenshots/pairing-03-acceso.png"> |
