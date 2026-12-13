# CPM Female Gender Mod Compat

This client-side add-on for Fabric and NeoForge fixes stretched or misplaced chest textures when you use [Female Gender Mod](https://modrinth.com/mod/female-gender) with [Customizable Player Models](https://modrinth.com/plugin/custom-player-models) (CPM). It keeps your custom model active and lets Female Gender Mod read the right pixels from its texture.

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

### NeoForge

| Minecraft Java | CPM | Female Gender Mod |
| --- | --- | --- |
| 26.1.2 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/58bhJ7uw) | [5.1.0](https://modrinth.com/mod/female-gender/version/Nar4HZJg) |
| 26.2 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/22aKPaX8) | [5.1.0](https://modrinth.com/mod/female-gender/version/WgF0CcA8) |
| 26.3 | [0.6.28a](https://modrinth.com/plugin/custom-player-models/version/HGI6FzDH) | [5.1.0](https://modrinth.com/mod/female-gender/version/vmBwjs72) |
| 26.4 | [0.6.28b](https://modrinth.com/plugin/custom-player-models/version/XcwWaV93) | [5.1.0](https://modrinth.com/mod/female-gender/version/wAzDE891) |

For Minecraft 26.1 and 26.1.1, use Fabric. Female Gender Mod's NeoForge JAR requires at least Minecraft 26.1.2.
