# Minecraft 26.3 validation

Validated on 2026-11-16 with JDK 25 and Mesa llvmpipe on Linux.

```sh
./gradlew build
./gradlew runProductionClientGameTest
```

Both commands passed. The production test loads `build/libs/simple-hud-utilities-3.0.0.jar` with Fabric Loader 0.20.1, Fabric API 0.166.2+26.3 and Mod Menu 21.0.1. Cloth Config 26.3.159 is loaded from inside the mod JAR.

- Five JUnit tests cover day rollover/noon/midnight, negative block coordinates, Nether/Overworld conversion, all four cardinal offsets, horizontal speed, durability thresholds and opaque text colors.
- The client test creates a world, equips all six HUD slots and renders every information option. It asserts the HUD data and visible text/durability pixels.
- K hides/shows the HUD and persists its value through a config reload. F1 hides it, F3 suppresses the equipment HUD, and chat hides equipment. Screenshots also capture sprinting.
- The Mod Menu config factory opens the settings screen. The test changes the HUD setting through its button, clicks Save & Quit, reloads the TOML file and verifies the change.
- Dimension travel verifies Overworld conversion in the Nether and the absence of conversion in the End.
- A dedicated server bound to localhost accepts a client connection. The test verifies the server name/address HUD values and disconnects cleanly.

Eleven screenshots are generated in `build/run/productionClientGameTest/screenshots/`; runtime logs are in the adjacent `logs/` folder. The HUD, settings, F1/F3, sprint and dimension screenshots were visually reviewed. CI runs the same packaged-JAR test and uploads the artifacts and reports.

This validates the mod in a real client with a software renderer, singleplayer and a local multiplayer server. It does not establish compatibility with every graphics driver, modpack or public server.
