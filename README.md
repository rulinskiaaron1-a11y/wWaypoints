# WayPoints (Fabric, Minecraft 1.21.11)

Left-click swaps to hotbar slot 4 for the attack, then returns to slot 1.
Many multiplayer servers ban swap macros. Check the rules before using it online.

## Build
Needs JDK 21 and internet access.

    Windows:      gradlew.bat build
    macOS/Linux:  chmod +x gradlew && ./gradlew build

The JAR is `build/libs/waypoints-1.0.0.jar` (not the `-sources` one).
No JDK? Upload this folder to a GitHub repository, open Actions > build > Run workflow,
and download the `waypoints-jar` artifact. Include the hidden `.github` folder.

## Install
1. Install Fabric Loader (0.18.1 or newer) for Minecraft 1.21.11.
2. Put Fabric API for 1.21.11 and the WayPoints JAR in your `mods` folder.

## Use
- **G** enables/disables (change it in the menu). Disabled by default on first run.
- **P** opens/closes settings. In game, this takes P over from Social Interactions.
- Status light on the middle left: green = on, red = off. F1 hides it with the HUD.
- Delay: 0.01-10 ms, default 0.035. Type a value and press Enter, or drag the slider.

## Random delay
Turn on **Random delay** in the menu. Each click picks a value between the delay above
and the maximum in the box below the button (press Enter to apply). Because the delay
is checked once per frame, you are unlikely to notice any difference.

## Behavior notes
- The swap happens when the game processes the click (the next client tick, up to
  about 50 ms after the physical press), so the attack really uses slot 4.
- The delay is a minimum. It is checked once per rendered frame, so very small values
  all behave alike; at 144 FPS a frame is about 7 ms.
- No clicks are generated. Holding left-click swaps once; continued mining uses slot 1.
- Choosing another slot yourself before the return cancels the return.
- Settings: `config/waypoints.json`. Key bindings: `options.txt`.
