# Avisos de terceros / Third-party notices

Dockly EmuCore reparte, dentro del APK, software de terceros. Estas son sus licencias y dónde está su código.
*Dockly EmuCore ships third-party software inside the APK. Licenses and source locations are listed here.*

## RetroArch

- Licencia / License: **GPL-3.0** (ver `COPYING`).
- Código base / Base: https://github.com/libretro/RetroArch, commit `8bf77ba4078efac52d5245f6f6fe54ea28d6a1e9`.
- Los cambios de este fork están en el historial de git de este repositorio y se resumen en `DOCKLY-EMUCORE.md`. / Changes made by this fork are in this repository's git history.

## Núcleos libretro incluidos en el APK / libretro cores bundled in the APK

Los binarios no están en este repositorio: se descargaron de los *nightly* de https://buildbot.libretro.com (Android, el 2026-12-16) y se empaquetan en el APK para `arm64-v8a` y `armeabi-v7a`. El código fuente de cada uno está en su repositorio.
*The binaries are not in this repository: they were downloaded from the libretro buildbot nightlies (Android, 2026-12-16) and packaged into the APK. Source code is in each core's repository.*

| Núcleo / Core | Licencia / License | Autores / Authors | Código fuente / Source |
|---|---|---|---|
| fceumm | GPL-2.0-or-later | FCEU Team, CaH4e3 | https://github.com/libretro/libretro-fceumm |
| snes9x | **No comercial / Non-commercial** | Snes9x Team | https://github.com/libretro/snes9x |
| gambatte | GPL-2.0-only | Sinamas | https://github.com/libretro/gambatte-libretro |
| mgba | MPL-2.0 | endrift | https://github.com/libretro/mgba |
| genesis_plus_gx | **No comercial / Non-commercial** | Charles McDonald, Eke-Eke | https://github.com/libretro/Genesis-Plus-GX |

**Importante / Important:** las licencias de `snes9x` y `genesis_plus_gx` prohíben el uso comercial. Dockly EmuCore debe repartirse gratis y no puede venderse ni incluirse en un producto de pago mientras lleve esos núcleos. / The `snes9x` and `genesis_plus_gx` licenses forbid commercial use: distribute Dockly EmuCore free of charge only.

La licencia de cada núcleo es la que indican sus archivos `.info` de libretro; consulta el repositorio de cada uno para el texto completo. / License fields come from libretro's `.info` files; see each repository for the full text.

## Shader Zadark HD (`pkg/android/phoenix/emucore-assets/dockly/shaders/`)

- Zadark HD: © Zadark (https://github.com/ryzyder/zadark-hd), licencia **MIT**.
- xBR-lv3: © 2011-2015 Hyllian, licencia **MIT**.
- AMD FidelityFX CAS (Contrast Adaptive Sharpening): © AMD, licencia **MIT**.
- La textura diagonal está inspirada en el filtro de TV de PCSX2 (código reescrito). / The diagonal texture is inspired by PCSX2's TV filter (rewritten code).

Los avisos de copyright están también en la cabecera de cada archivo `.slang`. / Copyright notices are also in each `.slang` header.

## Marcas y contenido / Trademarks and content

- "RetroArch" y "libretro" pertenecen a sus propietarios; este proyecto no está afiliado a ellos.
- No se incluyen juegos, ROMs ni BIOS.
