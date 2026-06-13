# SwingSync

A competitive PvP quality-of-life mod for Minecraft 1.21.11 that renders a standalone attack cooldown bar on the HUD.

## Features

- **Custom Attack Cooldown Bar**: Displays your sword/axe attack cooldown separate from the vanilla crosshair indicator
- **Color Progression**: Bar changes color based on cooldown progress
  - Red (0-49%): Not ready
  - Yellow (50-79%): Warming up
  - Green (80-100%): Ready to attack
- **Segmented Display**: 10 individual segments for clear visual feedback
- **Ready Flash Effect**: Screen-edge flash when your attack is fully charged
- **Weapon Detection**: Only shows when holding a weapon (items with attack damage)
- **Fully Configurable**: Adjust bar size, position, colors, and more via in-game GUI

## Installation

1. Install [Fabric Loader](https://fabricmc.net/)
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Install [Cloth Config](https://modrinth.com/mod/cloth-config)
4. Install [Mod Menu](https://modrinth.com/mod/modmenu) (optional, for GUI)
5. Place the SwingSync JAR in your `mods/` folder
6. Launch Minecraft

## Configuration

Open the mods list in-game and click the config button for SwingSync to adjust:

- **Enabled**: Toggle the mod on/off
- **Bar Width**: Customize bar width (40-200 pixels)
- **Bar Height**: Customize bar height (4-20 pixels)
- **Horizontal/Vertical Offset**: Position the bar wherever you want
- **Show Only Weapons**: Hide the bar when not holding a weapon
- **Ready Flash**: Enable/disable the charge flash effect
- **Show Segments**: Toggle between segmented and solid bar

## Build Instructions

```bash
./gradlew clean build
```

The compiled JAR will be located at: `build/libs/swingsync-1.0.0.jar`

## Author

Muhammad Umair

## License

All Rights Reserved
