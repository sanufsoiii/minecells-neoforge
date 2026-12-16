# Mine Cells: Unofficial NeoForge Port

Unofficial port of **[Mine Cells](https://github.com/mim1q/MineCells)** by **Mim1q** (Fabric 1.21.1, version 2.0.3) to **NeoForge 1.21.1**.

## Status: early alpha

The port loads without errors and was briefly tested in game with no bugs found so far. It is still a first release: please report anything that behaves differently from the original (see below). Dedicated server has not been tested yet.

## Download

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mine-cells-unofficial)
- [Modrinth](https://modrinth.com/mod/mine-cells-unofficial)
- [GitHub Releases](https://github.com/sanufsoiii/minecells-neoforge/releases)

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.200 or newer
- [owo-lib](https://modrinth.com/mod/owo-lib) for NeoForge
- Optional: Patchouli (guide book)

The gimm1q library (MIT, by Mim1q) and Crunch 2.0.3 (MIT, by Redempt) are bundled into the port.

## Getting textures, models and sounds

Original Mine Cells client assets (textures, models, blockstates, particles, sounds, translations, Patchouli guide book) are **All Rights Reserved** by Mim1q. They are **not included** in this port (only this port's own 11-key asset notice UI strings are bundled).

1. Download the original **Mine Cells 2.0.3** for **Fabric 1.21.1** yourself: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/minecells/files) or [Modrinth](https://modrinth.com/mod/minecells/version/2.0.3).
2. Put the downloaded `.jar` into your `resourcepacks` folder. **Not** into `mods`.

On startup the port finds the jar and loads **only its client assets** (textures, models, blockstates, particles, sounds, translations, Patchouli guide book) as a built-in resource pack. Nothing is downloaded by the mod itself. Without the jar the game works, but items and blocks are purple-black, and a one-time notice on the title screen explains what to do.

## Building

Requires JDK 21.

```bash
./gradlew build
```

The mod jar is in `build/libs/`.

## Reporting bugs

This is an **unofficial** port. Please **do not** report its bugs to Mim1q or on the original issue tracker. Use this repository instead: https://github.com/sanufsoiii/minecells-neoforge/issues

## License and credits

- Mine Cells was created by **Mim1q**: https://github.com/mim1q/MineCells. All gameplay design, art, sounds and names belong to them.
- This port is not affiliated with or endorsed by the original author.
- Code: **MIT**, same as the original code (see `LICENSE`, `LICENSE-MINECELLS-CODE-MIT`, `LICENSE-GIMM1Q-MIT`, `LICENSE-CRUNCH-MIT` and `CREDITS-ORIGINAL.md`).
- Folder `_excluded/` keeps original Fabric-only code (data generators, integrations with mods that have no NeoForge 1.21.1 version) for reference; it is not compiled.
