# Power Grid Circuit Colors

<p align="center">
  <img src="src/main/resources/assets/powergrid_colors/icon.png" alt="Power Grid Circuit Colors" width="160"/>
</p>

Visual customization and quality-of-life addon for **Create: Power Grid** (Minecraft **1.21.1** / **NeoForge**).

## Features

- **Colored Wire Traces**:
  - Draw traces in any of the **16 Minecraft dye colors**.
  - Live dragging preview in the active trace color.
  - Quick color switching with **C** / **V** hotkeys, or **RMB** on the Connect button for a 16-color palette popup.
  - Saved in NBT and rendered on 3D circuit boards in the world.
- **Per-Component Styling**:
  - Customize **Outline** and **Terminal Pad** colors per component in the properties panel.
  - 3D connector pads on placed circuit boards update to match the chosen terminal color.
- **6 PCB Substrate Themes**:
  - Default (Blue), FR-4 (Green), Matte Black (Stealth), SparkFun (Red), OSH Park (Purple), and Light (Breadboard).
- **Alt Wire Continuity Highlighter**:
  - Hold **Alt** in the Circuit Design Table to highlight the entire connected electrical net.
- **Client-Side Fallback & Compatibility**:
  - Uses an optional NeoForge network channel so you can join servers **without** `powergrid_colors` installed.
  - Automatically stores colors locally in `config/powergrid_colors_cache.json` when the server does not have the mod, and preserves board colors on modded servers if a creative-mode player without the mod edits a board.
- **Schematicannon Crash Fix**:
  - Fixes an NPE in `CircuitBoardBlockEntity.getRequiredItems` when Create's Schematicannon processes circuit board schematics.
- **Localization**:
  - Translated into 24 languages matching Create: Power Grid.

## Requirements

- **Minecraft**: 1.21.1
- **NeoForge**: 21.1.120+
- **Create**: 6.0+
- **Create: Power Grid**: 0.6.2+

## Building from Source

1. Place the compile-time dependency jars (`powergrid-mc1.21.1-0.6.2.jar`, `create-1.21.1-*.jar`, `flywheel-neoforge-*.jar`, `ponder-neoforge-*.jar`, `Registrate-MC1.21-*.jar`) into `libs/`.
2. Run with JDK 21:
   ```bash
   ./gradlew jar
   ```
3. The built mod jar will be in `build/libs/`.

## License

Licensed under the [MIT License](LICENSE).
