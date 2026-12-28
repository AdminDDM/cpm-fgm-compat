<img align="right" src="src/main/resources/assets/fgm_cpm_compat/icon.png" width="64" alt="CPM Female Gender Mod Compat mod icon">

# CPM Female Gender Mod Compat

This client-side add-on for Fabric, Forge, and NeoForge fixes stretched or misplaced chest textures when you use [Female Gender Mod](https://modrinth.com/mod/female-gender) with [Customizable Player Models](https://modrinth.com/plugin/custom-player-models) (CPM). It keeps your custom model active and lets Female Gender Mod read the right pixels from its texture.

![CPM Female Gender Mod Compat in action](docs/demo.gif)

## How it works

The add-on uses the pixel coordinates set in Female Gender Mod and reads them against the actual width and height of the CPM texture. Square and rectangular textures both work, and there are no settings to change for each model.

When expanding a skin to make room for more textures, keep the pixels used by Female Gender Mod in the same positions from the top left. You can repaint them or add more space around them. If you move or scale that part of the skin, update its coordinates in Female Gender Mod's texture editor.

## Installation

Put the add-on JAR, Customizable Player Models, and Female Gender Mod in your client's `mods` folder. Choose files for the same loader and Minecraft version. Fabric users should also install Fabric API. No server installation is needed.

### Fabric

| Minecraft Java | CPM | Female Gender Mod |
| --- | --- | --- |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3 | 0.6.28a | 5.0.0 or 5.1.0 |
| 26.4 | [0.6.28b](https://modrinth.com/plugin/custom-player-models/version/ox900qeK) | [5.1.0](https://modrinth.com/mod/female-gender/version/VZPr7xQE) |
| 26.4.1 | [0.6.28c](https://modrinth.com/plugin/custom-player-models/version/xJjSbwkN) | [5.1.1](https://modrinth.com/mod/female-gender/version/oaEcS7Po) |

### Fabric on Minecraft 1.20 and 1.21

Use Java 17 on 1.20 and 1.20.1, and Java 21 on 1.21 and later 1.21.x versions. The 1.20 pair shares one add-on JAR, as does 1.21 with 1.21.1. The other versions below use separate JARs.

| Minecraft Java | CPM | Female Gender Mod | Fabric API |
| --- | --- | --- | --- |
| 1.20 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/NtsrhQer) | [3.0.1](https://modrinth.com/mod/female-gender/version/nYZ0oktX) | 0.83.0+1.20 |
| 1.20.1 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/NtsrhQer) | [3.0.1](https://modrinth.com/mod/female-gender/version/nYZ0oktX) | 0.92.13+1.20.1 |
| 1.21 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/GYTnib08) | [3.2.1](https://modrinth.com/mod/female-gender/version/kJmjQvAS) | 0.102.0+1.21 |
| 1.21.1 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/GYTnib08) | [3.2.1](https://modrinth.com/mod/female-gender/version/kJmjQvAS) | 0.116.12+1.21.1 |
| 1.21.4 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/YlZgs8ck) | [4.3.3](https://modrinth.com/mod/female-gender/version/T31mEfNe) | 0.119.4+1.21.4 |
| 1.21.7 | [0.6.27a](https://modrinth.com/plugin/custom-player-models/version/E0T7n0xA) | [4.3.4](https://modrinth.com/mod/female-gender/version/Z3yx6MPE) | 0.129.0+1.21.7 |
| 1.21.11 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/XDLYtg3Y) | [5.0.0 Beta 3](https://modrinth.com/mod/female-gender/version/W7WJBV1r) | 0.141.7+1.21.11 |

Female Gender Mod does not have an official NeoForge build for Minecraft 1.21.4, 1.21.7, or 1.21.11.

### Forge on Minecraft 1.20 and 1.20.1

Use the same add-on JAR for both versions, with Java 17. Fabric API is not needed.

| Minecraft Java | CPM | Female Gender Mod |
| --- | --- | --- |
| 1.20, 1.20.1 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/2TmXwX5W) | [Forge 3.1 file](https://www.curseforge.com/minecraft/mc-mods/female-gender-neoforge/files/4896743) |

Female Gender Mod's download is listed for 1.20.1. Use that same file on 1.20. It was tested with Forge **46.0.14** on Minecraft 1.20 and Forge **47.4.28** on 1.20.1.

### NeoForge

| Minecraft Java | CPM | Female Gender Mod |
| --- | --- | --- |
| 1.21, 1.21.1 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/MgXxTnW7) | [3.2.2](https://modrinth.com/mod/female-gender/version/kKffHCGl) |
| 26.1.2 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/58bhJ7uw) | [5.1.0](https://modrinth.com/mod/female-gender/version/Nar4HZJg) |
| 26.2 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/22aKPaX8) | [5.1.0](https://modrinth.com/mod/female-gender/version/WgF0CcA8) |
| 26.3 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/HGI6FzDH) | [5.1.0](https://modrinth.com/mod/female-gender/version/vmBwjs72) |
| 26.4 | [0.6.28b](https://modrinth.com/plugin/custom-player-models/version/XcwWaV93) | [5.1.0](https://modrinth.com/mod/female-gender/version/wAzDE891) |
| 26.4.1 | [0.6.28c](https://modrinth.com/plugin/custom-player-models/version/ad9O6z5s) | [5.1.1](https://modrinth.com/mod/female-gender/version/GnJJsKoy) |

For Minecraft 26.1 and 26.1.1, use Fabric. Female Gender Mod's NeoForge JAR for the 26.x series requires at least Minecraft 26.1.2.

On NeoForge 1.21 and 1.21.1, both versions use the same add-on JAR and Java 21.

## Tested in-game

Version 0.1.3 was verified on Minecraft 26.4.1 with Fabric Loader 0.20.0 and Fabric API 0.170.1+26.4.1, and NeoForge 26.4.1.7-beta, using CPM 0.6.28c and Female Gender Mod 5.1.1. Integration tests in local worlds checked actual GPU texture dimensions and FGM render-layer UV coordinates for square and rectangular CPM textures (64×64, 128×128, 128×256, 256×128, 64×128 and 128×64), unchanged geometry and non-CPM rendering, jacket and no-jacket paths, and continued gameplay for another 100 ticks. See [the test harness](qa/26.4.1/README.md). Live multiplayer and exported CPM model visuals were not tested in this run.

Version 0.1.2 was tested in local worlds with CPM textures at **128×128**, **128×256**, and **256×128** on these setups:

| Loader | Minecraft Java |
| --- | --- |
| Fabric | 1.20, 1.20.1, 1.21, 1.21.1, 1.21.4, 1.21.7, 1.21.11, 26.1.2, 26.4 |
| Forge | 1.20, 1.20.1 |
| NeoForge | 1.21, 1.21.1, 26.1.2, 26.2, 26.3, 26.4 |

On the older Fabric versions listed above and on Forge 1.20.1, the same test model was also checked without the add-on to reproduce the texture issue.

## Build from source

Use `python build.py` with JDK 25 for Minecraft 26.x. For older builds, use `python legacy/build.py <target>` with JDK 21 or newer. Choose `1.20-fabric`, `1.21-fabric`, `1.21-neoforge`, `1.21.4`, `1.21.7`, or `1.21.11`. For classic Forge, use `python legacy/forge120/build.py`. The JARs go in `build/libs`.
