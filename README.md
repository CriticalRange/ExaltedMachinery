# Exalted Machinery

Exalted Machinery is an IndustrialCraft 2-inspired industrial automation mod for Hytale, featuring power management, machine processing chains, and technical progression.

**Energy System:** EM (Exalted Machinery) Units  
**Inspired By:** IndustrialCraft 2  
**Base Package:** `com.criticalrange.exaltedmachinery`

## Requirements

- Java 25 (matches Hytale requirements)
- Hytale (installed via official launcher)
- Gradle 9.2.1 (included via wrapper)

## Getting Started

### 1. Clone/Download this project

```bash
cd ExaltedMachinery
```

### 2. Build the mod

```bash
./gradlew build
```

### 3. Run with Hytale Server

```bash
./gradlew runServer
```

### 4. Run with Hytale Client

```bash
./gradlew runClient
```

## IDE Setup

### IntelliJ IDEA
Open the project folder in IntelliJ IDEA. The IDE should automatically detect it as a Gradle project.

### VS Code
Run `./gradlew vscode` to generate VS Code launch configurations.

### Eclipse
Run `./gradlew eclipse` to generate Eclipse launch configurations.

## Features

### Current (Phase 1 - Completed)
- ✅ Proper package structure (`com.criticalrange.exaltedmachinery`)
- ✅ Basic plugin framework
- ✅ Command system
- ✅ Event handling

### Coming Soon (Phase 2)
- 🔜 EM Energy System
- 🔜 Coal Generator (burns coal/charcoal for power)
- 🔜 Copper Cables (energy transmission)
- 🔜 Electric Furnace (smelts with EM instead of fuel)

### Future (Phase 3)
- 📋 Macerator (ore doubling)
- 📋 Multiple generators (solar, geothermal, wind)
- 📋 Advanced machines (extractor, compressor)
- 📋 Machine upgrades
- 📋 Electric tools
- 📋 Cable tiers

## Project Structure

```
ExaltedMachinery/
├── src/main/java/com/criticalrange/exaltedmachinery/
│   ├── core/
│   │   └── ExaltedMachinery.java      # Main plugin class
│   ├── commands/
│   │   └── ExaltedMachineryCommand.java  # Commands
│   ├── events/
│   │   └── ExaltedMachineryEvent.java    # Event handlers
│   ├── energy/                        # Energy system (Phase 2)
│   ├── machines/                      # Machine implementations
│   ├── blocks/                        # Custom blocks
│   ├── items/                         # Custom items
│   ├── network/                       # Cables & energy distribution
│   └── config/                        # Configuration system
├── src/main/resources/
│   └── manifest.json                  # Mod manifest
├── build.gradle                       # Build configuration
├── gradle.properties                  # Mod properties
├── AGENTS.md                          # Development plan
└── README.md                          # This file
```

## Useful Gradle Tasks

- `./gradlew build` - Build the mod JAR
- `./gradlew runServer` - Start Hytale server with mod
- `./gradlew runClient` - Start Hytale client with mod
- `./gradlew copyMod` - Copy mod to Hytale mods folder
- `./gradlew cleanMod` - Remove mod from all locations
- `./gradlew ide` - Generate all IDE configurations

## License

This project is available under the CC0 License - feel free to use it however you like!

## Links

- Website: https://github.com/CriticalRange/exalted-machinery
- Hytale: [https://hytale.com](https://hytale.com)
