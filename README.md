# Autonomous Addon (Meteor Client, Minecraft 1.21.11, Fabric)

Modules (category "Autonomous"):
- **aura-plus**: attack aura with entity filter, priority (closest / lowest HP), rotations, friend and line-of-sight checks.
- **auto-trash**: drops selected junk items from the inventory.
- **pearl-predictor**: draws the flight path and landing point of the ender pearl in your hand.
- **target-hud** (HUD element): HP, armor, held item of the nearest player.

## Build
Requirements: JDK 21, Gradle 8.14+ (or a Gradle wrapper).

    gradle wrapper --gradle-version 8.14     # once, if gradlew is missing
    ./gradlew build                          # Windows: gradlew.bat build

Result: `build/libs/autonomous-addon-1.0.0.jar`.

## Install
Put the jar and the Meteor Client jar for 1.21.11 into `.minecraft/mods`, launch with Fabric Loader 0.18.4+ and Fabric API.

## If the build fails
Versions are in `gradle.properties`. A known issue: yarn `1.21.11+build.3` fails to remap Meteor's snapshot; this project uses `build.4`.
Send me the build log and I will fix the code.

## Build on GitHub (no local setup)
1. Create a GitHub repository and push this project.
2. Open the Actions tab, run the "build" workflow (it also runs on every push).
3. Download the `autonomous-addon` artifact: it contains the jar.
