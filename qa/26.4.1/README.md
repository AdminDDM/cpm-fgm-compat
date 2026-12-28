# Minecraft 26.4.1 render integration QA

This is a test-only companion mod, not included in the production add-on.

Compile all Java sources with JDK 25, annotation processing disabled, against the 26.4.1 client JAR, its libraries and Mixin, CPM, Female Gender Mod, and the production compatibility JAR. Package the compiled classes together with the contents of `res/` into a separate JAR and install it alongside the production add-on, CPM and FGM in a disposable client profile. Install Fabric API for Fabric. Use a fresh game directory (skip accessibility onboarding by setting `onboardAccessibility:false` in options.txt).

The harness automatically creates a test world, extracts the actual avatar render state, uses the installed FGM GenderLayer and populates real GPU textures with synthetic CPM identifiers. It intercepts the rendered vertices to assert the pixel-preserving UV ratios, unchanged positions, color, normals, lighting and overlay, square and rectangular dimensions, the non-CPM path and the no-jacket path. A passing run emits both WORLD_RENDER_TEST_PASS and WORLD_TICKS_PASS, then closes the game after saving the world.

Verified using Mesa llvmpipe with SDL's offscreen OpenGL backend; the Minecraft renderer and integrated server ran normally. Synthetic textures were used for this test (not a visual test of user-exported CPM models). This fixture is not a network multiplayer test.

## Recorded runs

- Java 25.0.2
- Fabric Loader 0.20.0, Fabric API 0.170.1+26.4.1, CPM 0.6.28c, FGM 5.1.1
- NeoForge 26.4.1.7-beta, CPM 0.6.28c, FGM 5.1.1

Both runs:
```
FGMCPM-QA: UV_PIXELS_PASS 128x128 vertices=72
FGMCPM-QA: UV_PIXELS_PASS 128x256 vertices=72
FGMCPM-QA: UV_PIXELS_PASS 256x128 vertices=72
FGMCPM-QA: UV_PIXELS_PASS 64x128 vertices=72
FGMCPM-QA: UV_PIXELS_PASS 128x64 vertices=72
FGMCPM-QA: UV_PIXELS_PASS 64x64 vertices=72
FGMCPM-QA: NON_CPM_UNCHANGED vertices=72
FGMCPM-QA: NO_JACKET_PASS vertices=40
FGMCPM-QA: WORLD_RENDER_TEST_PASS
FGMCPM-QA: WORLD_TICKS_PASS
```
