# Dockly EmuCore

**ES** — Complemento de emulación para [Dockly Launcher](https://github.com/ryzyder/Dockly-Launcher) (Android TV / Google TV, Android 8+, 32 y 64 bits). Es un fork reducido de [RetroArch](https://github.com/libretro/RetroArch): sin menús visibles, sin entrada en el lanzador, con los núcleos incluidos en el APK (no descarga nada) y pensado para que lo abra Dockly.

**EN** — Emulation add-on for [Dockly Launcher](https://github.com/ryzyder/Dockly-Launcher) (Android TV / Google TV, Android 8+, 32- and 64-bit). A reduced fork of [RetroArch](https://github.com/libretro/RetroArch): no visible menus, no launcher entry, cores bundled in the APK (no downloads), meant to be opened by Dockly.

## Qué incluye / What it includes

| Sistema / System | Núcleo / Core |
|---|---|
| NES | fceumm |
| SNES | snes9x |
| Game Boy / Game Boy Color | gambatte |
| Game Boy Advance | mgba |
| Mega Drive, Master System, Game Gear | genesis_plus_gx |

- **Shader Zadark HD** incluido. `Select + R2` recorre: desactivado, modo 1, 2, 3, 4. / Bundled shader; `Select + R2` cycles off, mode 1–4.
- **`Select + Start`** abre una confirmación para salir y volver a Dockly. / Opens a quit confirmation and returns to Dockly.
- Idiomas / Languages: español, English, Português (Brasil).
- En equipos de 32 bits o sin Vulkan usa el driver `gl` y el shader arranca apagado. / On 32-bit or non-Vulkan devices it uses the `gl` driver and starts with the shader off.

No incluye juegos ni BIOS. Necesitas tus propias copias legales. / No games or BIOS are included; bring your own legal copies.

## Compilar / Build

Ver [DOCKLY-EMUCORE.md](DOCKLY-EMUCORE.md). Avisos de licencias de terceros: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md). El README original de RetroArch está en [README-RetroArch.md](README-RetroArch.md).

## Licencia / License

Código bajo **GPLv3** (ver [COPYING](COPYING)), como RetroArch. Los núcleos y el shader tienen sus propias licencias (ver los avisos). Este proyecto no está afiliado ni respaldado por RetroArch ni por libretro. / Code under GPLv3 like RetroArch; cores and shader have their own licenses. Not affiliated with or endorsed by RetroArch or libretro.
