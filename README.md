# CPM Female Gender Mod Compat

This client-side Fabric add-on fixes stretched or misplaced chest textures when you use [Female Gender Mod](https://modrinth.com/mod/female-gender) with [Customizable Player Models](https://modrinth.com/plugin/custom-player-models) (CPM). It keeps your custom model active and lets Female Gender Mod read the right pixels from its texture.

![CPM Female Gender Mod Compat in action](docs/demo.gif)

## How it works

The add-on uses the pixel coordinates set in Female Gender Mod and reads them against the actual width and height of the CPM texture. Square and rectangular textures both work, and there are no settings to change for each model.

When expanding a skin to make room for more textures, keep the pixels used by Female Gender Mod in the same positions from the top left. You can repaint them or add more space around them. If you move or scale that part of the skin, update its coordinates in Female Gender Mod's texture editor.

## Installation

Install Fabric Loader and put Fabric API, Customizable Player Models, Female Gender Mod, and the add-on JAR in your client’s `mods` folder. Choose the Fabric builds that match your Minecraft version. You don't need to install the add-on on the server.

| Minecraft Java | CPM | Female Gender Mod |
| --- | --- | --- |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3 | 0.6.28a | 5.0.0 or 5.1.0 |
| 26.4 | [0.6.28b](https://modrinth.com/plugin/custom-player-models/version/ox900qeK) | [5.1.0](https://modrinth.com/mod/female-gender/version/VZPr7xQE) |

The same add-on JAR works on all six Minecraft versions listed above.
