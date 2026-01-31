# AGENTS.md - Exalted Machinery Development Plan

## Project Overview

Exalted Machinery is an IndustrialCraft 2-inspired industrial automation mod for Hytale, featuring power management, machine processing chains, and technical progression.

**Base Package:** `com.criticalrange.exaltedmachinery`

**Energy System:** EM (Exalted Machinery) Units

**Inspired By:** IndustrialCraft 2, focusing on realistic power distribution, machine processing chains, and technological progression.

---

## Phase 1: Package Restructure & Template Cleanup

**Goal:** Migrate from template structure to proper mod structure with `com.criticalrange.exaltedmachinery` package

### Tasks

#### 1. Package Structure Migration

Move from `com.criticalrange` → `com.criticalrange.exaltedmachinery`

Create sub-packages:
- `com.criticalrange.exaltedmachinery.core` - Core systems (main plugin class, registries)
- `com.criticalrange.exaltedmachinery.blocks` - Block definitions
- `com.criticalrange.exaltedmachinery.items` - Item definitions
- `com.criticalrange.exaltedmachinery.energy` - Energy system interfaces and implementation
- `com.criticalrange.exaltedmachinery.machines` - Machine logic and block entities
- `com.criticalrange.exaltedmachinery.network` - Energy network/cables
- `com.criticalrange.exaltedmachinery.config` - Configuration system
- `com.criticalrange.exaltedmachinery.commands` - Command implementations
- `com.criticalrange.exaltedmachinery.events` - Event handlers

#### 2. File Updates

- [x] Update `ExaltedMachinery.java` main class with proper package
- [x] Update command handlers with new package structure
- [x] Update event handlers with new package structure
- [x] Update `manifest.json` entry point to `com.criticalrange.exaltedmachinery.core.ExaltedMachinery`
- [x] Update `gradle.properties` entry point reference
- [x] Verify build system compiles correctly

#### 3. Documentation

- [x] Update README.md with actual mod information
- [x] Remove template references
- [x] Add mod-specific getting started guide
- [x] Document energy system basics

### Success Criteria

- ✅ All files use `com.criticalrange.exaltedmachinery` package structure
- ✅ `./gradlew build` succeeds without errors (requires Java 25 and Gradle 9.2.1)
- ✅ Mod loads in Hytale server with new package name
- ✅ Basic command and event handlers properly registered

### Phase 1 Complete! ✅

**Date Completed:** January 19, 2026

**Build Notes:**
- Gradle 9.2.1 with Java 25 required for build (matching Hytale requirements)
- Package structure migrated successfully to `com.criticalrange.exaltedmachinery`
- Mod successfully detected by Hytale PluginManager
- All classes compiled and packaged correctly

**Build Command:**
```bash
./gradlew build
```

---

## Phase 2: Working Prototype (Minimal Viable Product)

**Goal:** Implement basic energy system with one generator, one cable, and one machine

### Energy System Design (EM - Exalted Machinery Units)

**Base Unit:** EM (Exalted Machinery)

**Features:**
- Configurable energy loss on cables (default: lossless)
- Energy storage in machines and generators
- Tick-based energy transfer (20 ticks/second)
- Energy network pathfinding for cable connections

**Core Interfaces:**
```java
IEnergyProvider    // Can output energy
IEnergyReceiver    // Can receive energy
IEnergyStorage     // Has internal energy buffer
IEnergyConductor   // Transfers energy (cables)
```

### Components to Implement

#### 1. Coal Generator

**Purpose:** Burns coal/charcoal to generate EM energy

**Specifications:**
- Internal energy buffer: 10,000 EM
- Generation rate: 10 EM/tick while actively burning
- Output rate: 20 EM/tick to connected cables/machines
- Fuel: Coal, Charcoal (standard vanilla fuel values)
- Fuel consumption: Standard vanilla burn times

**Features:**
- Visual indicator when burning (particle effects/animation)
- Stores fuel in internal inventory slot
- Outputs energy to all 6 adjacent sides
- Saves state (fuel, energy, burn time) on server restart

**GUI Elements:**
- Fuel slot
- Energy buffer indicator
- Burn progress bar
- Energy output indicator

#### 2. Copper Cable

**Purpose:** Transfers energy between machines and generators

**Specifications:**
- Energy transfer rate: 32 EM/tick
- Energy loss: Lossless by default (configurable in config)
- Max cable length: Unlimited (as long as cables are connected)
- Connection: Automatically connects to adjacent cables and machines

**Features:**
- Visual connection rendering (connects to adjacent blocks)
- No inventory or GUI
- Conducts energy in all 6 directions
- Smart pathfinding (finds optimal route through cable network)

**Advanced (Optional for Phase 2):**
- Configurable loss per block (e.g., 0.5 EM/block)
- Max distance before signal degradation

#### 3. Electric Furnace

**Purpose:** Smelts items using EM energy instead of fuel

**Specifications:**
- Energy consumption: 2 EM/tick while actively smelting
- Internal energy buffer: 5,000 EM
- Processing speed: 150% of vanilla furnace (faster)
- Recipe support: All vanilla furnace recipes

**Features:**
- Input slot for items to smelt
- Output slot for smelted items
- Energy buffer display
- Smelt progress bar
- Only runs when has enough energy
- Accepts energy from any side

**GUI Elements:**
- Input item slot
- Output item slot
- Energy buffer indicator
- Smelting progress bar
- Energy consumption rate display

### Implementation Details

#### Block Registration System

Use Hytale's asset system (`com.hypixel.hytale.server.core.asset`) to register:
- Custom block types (blocktype assets)
- Block entities/tile entities for machine state
- Block interactions (right-click to open GUI)

#### Energy API Design

**Interface: IEnergyStorage**
```java
int getEnergyStored();           // Current energy in buffer
int getMaxEnergyStored();        // Max capacity
boolean canReceive();            // Can accept energy input
boolean canExtract();            // Can provide energy output
```

**Interface: IEnergyProvider**
```java
int extractEnergy(int maxExtract, boolean simulate);
```

**Interface: IEnergyReceiver**
```java
int receiveEnergy(int maxReceive, boolean simulate);
```

**Interface: IEnergyConductor**
```java
int transferEnergy(int maxTransfer);
boolean canConnectTo(BlockPos pos);
```

#### Energy Network System

**EnergyNetwork Class:**
- Maintains network graph of connected conductors
- Tick-based energy distribution
- Pathfinding for optimal energy routing
- Handles network splits when cables are broken

**Energy Transfer Algorithm:**
1. Each tick, scan all energy providers
2. Find connected receivers through cable network
3. Calculate total demand from receivers
4. Distribute energy proportionally or FIFO
5. Apply cable loss if configured

#### Configuration System

**Config File:** `config/exalted-machinery.json`

```json
{
  "energy": {
    "cableLossEnabled": false,
    "copperCableLossPerBlock": 0.0,
    "copperCableTransferRate": 32,
    "coalGeneratorBuffer": 10000,
    "coalGeneratorOutput": 20,
    "coalGeneratorGeneration": 10,
    "electricFurnaceBuffer": 5000,
    "electricFurnaceConsumption": 2,
    "electricFurnaceSpeedMultiplier": 1.5
  }
}
```

#### Data Persistence

All machines must save/load:
- Energy buffer current value
- Inventory contents
- Processing progress
- Active state (burning, smelting, etc.)

Use Hytale's block entity NBT/data system.

### Testing Requirements

**Unit Tests:**
- Energy transfer between provider and receiver
- Cable network pathfinding
- Config loading and value application

**Integration Tests:**
- Place generator → cable → furnace chain works end-to-end
- Energy transfers properly through cable network
- Furnace smelts items using energy from generator
- Generator consumes fuel correctly
- Multiple furnaces share energy from one generator
- Machines save/restore state on server restart
- Removing cable breaks network correctly
- Adding cable rejoins network

**Performance Tests:**
- 100+ cable network performs acceptably
- 50+ machines running simultaneously
- Server tick time impact < 1ms for energy system

### Success Criteria

- ✅ Coal generator generates EM from coal/charcoal
- ✅ Copper cables transfer energy between blocks
- ✅ Electric furnace smelts items using EM
- ✅ Complete generator → cable → furnace chain works
- ✅ All machine states persist through server restart
- ✅ Configuration file controls energy values
- ✅ No server lag with moderate-sized networks

---

## Phase 3: Advanced Features

**Goal:** Expand to full IndustrialCraft 2-style tech mod with multiple machines, tiers, and progression

### New Processing Machines

#### 1. Macerator (Ore Doubler)

**Purpose:** Grinds ores and other materials into dust/powder

**Specifications:**
- Energy consumption: 5 EM/tick while processing
- Internal buffer: 10,000 EM
- Processing time: 10 seconds per operation
- Input: 1 item → Output: 1-2 items (depending on recipe)

**Recipes:**
- Iron Ore → 2x Iron Dust
- Gold Ore → 2x Gold Dust
- Copper Ore → 2x Copper Dust
- Cobblestone → Gravel
- Gravel → Sand
- Wheat → 2x Flour (if applicable)

**Features:**
- Dust must be smelted in furnace to get ingots
- Doubles ore output (core progression incentive)
- Can process non-ore items for utility

#### 2. Extractor

**Purpose:** Extracts resources from items (rubber, oils, etc.)

**Specifications:**
- Energy consumption: 3 EM/tick while processing
- Internal buffer: 8,000 EM
- Processing time: 8 seconds per operation

**Recipes:**
- Wood Logs → Rubber (if applicable to Hytale materials)
- Specific plants → Dyes
- Specific items → Biofuel components

**Features:**
- Provides unique resources unavailable elsewhere
- Required for advanced crafting chains

#### 3. Compressor

**Purpose:** Compresses items into denser forms

**Specifications:**
- Energy consumption: 8 EM/tick while processing
- Internal buffer: 12,000 EM
- Processing time: 12 seconds per operation
- High energy cost reflects compression difficulty

**Recipes:**
- 9x Dust → 1x Plate
- 9x Ingots → 1x Dense Plate
- 8x Stone → 1x Compressed Stone
- Coal → Diamond (expensive, many coal needed)

**Features:**
- Creates plates for advanced crafting
- High-tier recipes require compressed materials

#### 4. Battery Box (Energy Storage)

**Purpose:** Stores large amounts of energy for later use

**Specifications:**
- Capacity: 100,000 EM (Basic), 1,000,000 EM (Advanced), 10,000,000 EM (Ultimate)
- Output rate: 32 EM/tick per connected side (configurable)
- Input rate: Unlimited (accepts all incoming energy)
- Special: Can charge energy items placed in inventory slots

**Features:**
- Acts as energy buffer for power fluctuations
- 6 inventory slots for charging items (RE-Battery, tools, etc.)
- Multi-tier progression (Basic → Advanced → Ultimate)
- Energy loss over time (configurable, default: none)

**GUI Elements:**
- Energy buffer indicator (large display)
- 6 item charging slots
- Input/output rate displays
- Side configuration panel

---

### Advanced Power Generation

#### 1. Solar Panel

**Purpose:** Generates energy from sunlight

**Specifications:**
- Generation rate: 1 EM/tick during day (clear weather)
- Reduced rate: 0.5 EM/tick during rain/clouds
- Night generation: 0 EM/tick
- No fuel required
- Must have clear sky above

**Tiers:**
- Basic Solar Panel: 1 EM/tick
- Advanced Solar Panel: 8 EM/tick (8x compressed panels)
- Hybrid Solar Panel: 64 EM/tick (expensive recipe)
- Ultimate Solar Panel: 512 EM/tick (very expensive)

**Features:**
- Weather-dependent generation
- Sky visibility check (blocked by blocks above)
- Set-and-forget power source (balanced by low output)

#### 2. Geothermal Generator

**Purpose:** Generates energy from lava

**Specifications:**
- Fuel: Lava buckets
- Generation rate: 20 EM/tick while burning
- Burn time: 1000 seconds per lava bucket (20,000 ticks)
- Internal buffer: 20,000 EM
- Returns empty bucket after consumption

**Features:**
- Long-lasting power source
- Higher output than coal generator
- Lava bucket automation possible
- Good mid-game power option

#### 3. Wind Turbine

**Purpose:** Generates energy from wind (height-based)

**Specifications:**
- Generation rate: Base 2 EM/tick + height bonus
- Height bonus: +0.1 EM/tick per block above Y=64
- Weather bonus: +5 EM/tick during storms
- Must have clear space around (no blocks within 3 blocks)
- Rotor can break in extreme conditions (very rare)

**Formula:**
```
Generation = 2 + (max(0, height - 64) * 0.1) + (isStormy ? 5 : 0)
```

**Features:**
- Encourages building tall structures
- Weather interaction
- Free power but position-dependent
- Higher risk/reward than solar

---

### Power Distribution Upgrades

#### Cable Tiers

**Copper Cable** (Already in Phase 2)
- Transfer rate: 32 EM/tick
- Loss: Configurable (default: lossless)
- Cost: Cheap (copper-based)

**Gold Cable**
- Transfer rate: 128 EM/tick
- Loss: 1 EM per 10 blocks (configurable)
- Cost: Moderate (gold-based)
- Better for medium-distance transmission

**High Voltage Cable**
- Transfer rate: 512 EM/tick
- Loss: 2 EM per 10 blocks (configurable)
- Cost: Expensive (advanced materials)
- Long-distance high-power transmission
- Requires insulation (damages entities touching it)

**Glass Fiber Cable**
- Transfer rate: 512 EM/tick
- Loss: Lossless
- Cost: Very expensive (rare materials)
- Best cable tier
- End-game power distribution

#### Transformer

**Purpose:** Step up/down voltage to prevent cable overload and manage power flow

**Specifications:**
- Converts between cable tiers
- Step-down: High voltage → Low voltage
- Step-up: Low voltage → High voltage (with energy cost)
- Prevents cable damage from over-voltage

**Features:**
- Configurable transformation ratios
- Energy loss during conversion (5-10%)
- Required for safe HV cable use
- Multiple modes (step-up, step-down, redstone control)

**Tiers:**
- LV Transformer: 32 EM/tick ↔ 128 EM/tick
- MV Transformer: 128 EM/tick ↔ 512 EM/tick
- HV Transformer: 512 EM/tick ↔ 2048 EM/tick

---

### New Resources & Crafting Chains

#### Ores

**Note:** Implementation depends on Hytale's world generation modding support

**Copper Ore**
- Used for: Copper cables, basic components
- Spawn rate: Common (similar to iron)
- Processing: Ore → Dust (macerator) → Ingot (furnace)

**Tin Ore**
- Used for: Bronze (copper + tin), cans, casings
- Spawn rate: Common
- Processing: Ore → Dust → Ingot

**Uranium Ore** (Future - Phase 4?)
- Used for: Nuclear reactor fuel
- Spawn rate: Rare
- Processing: Complex enrichment chain
- **Not in Phase 3 scope**

#### Processed Materials

**Metal Dusts**
- Created by: Macerator (ore → 2x dust)
- Used for: Smelting into ingots (ore doubling)
- Types: Iron, Gold, Copper, Tin dusts

**Metal Plates**
- Created by: Compressor (ingot → plate)
- Used for: Machine casings, advanced crafting
- Types: Iron Plate, Copper Plate, Tin Plate, Bronze Plate

**Rubber**
- Created by: Extractor (wood/plants → rubber)
- Used for: Cable insulation, advanced components
- Forms: Raw Rubber → Processed Rubber (furnace)

**Bronze Ingot**
- Created by: 3x Copper Dust + 1x Tin Dust → 4x Bronze Dust (shapeless)
- Used for: Machines, tools, armor
- Better than iron, cheaper than steel

#### Components

**Machine Casing**
- Recipe: 8x Iron Plate arranged in hollow square
- Used for: Base component of all machines
- Reusable when machine is wrenched

**Electronic Circuit**
- Recipe: Copper cable + Redstone + Iron plate
- Used for: Advanced machines, upgrades
- Tiers: Basic Circuit, Advanced Circuit, Processing Unit

**Heating Coil**
- Recipe: Copper cable (coiled) + Iron ingot
- Used for: Furnaces, high-heat machines
- Durability-based (degrades over time in machines)

**Electric Motor**
- Recipe: Iron ingot + Copper cable + Redstone
- Used for: Machines with moving parts (macerator, extractor)
- Efficiency affects machine speed

---

### Machine Upgrades

**System Design:**
- Each machine has 4 upgrade slots
- Upgrades modify machine behavior
- Stackable (multiple of same type increase effect)
- Removable with wrench

#### Upgrade Types

**Overclocker Upgrade**
- Effect: +50% speed per upgrade (stacks 4x for +200% max)
- Cost: +100% energy consumption per upgrade
- Recipe: Cooling cell + Electronic circuit + Copper cable

**Energy Storage Upgrade**
- Effect: +50% internal buffer per upgrade
- Recipe: RE-Battery + Electronic circuit + Copper plate

**Transformer Upgrade**
- Effect: Allows machine to accept higher voltage input
- Tiers: LV → MV → HV → EV
- Recipe: Transformer + Electronic circuit

**Ejector Upgrade**
- Effect: Auto-outputs items to adjacent inventory/chest
- Side-configurable
- Recipe: Piston + Electronic circuit + Hopper

**Redstone Upgrade**
- Effect: Machine responds to redstone signal
- Modes: On with signal, Off with signal, Ignore signal
- Recipe: Redstone + Electronic circuit + Lever

---

### Tools & Items

#### Wrench

**Purpose:** Configure, rotate, and remove machines safely

**Features:**
- Right-click: Rotate machine
- Shift + Right-click: Remove machine (drops with inventory/upgrades)
- Wrench mode toggle: Configure machine sides (input/output)
- Durability-based or electric (rechargeable)

**Recipe:**
- 3x Bronze Ingot + 2x Stick (Bronze Wrench)
- Electric Wrench: Bronze Wrench + RE-Battery + Electronic Circuit

#### Energy Storage Items

**RE-Battery (Rechargeable Battery)**
- Capacity: 10,000 EM
- Used for: Crafting, charging tools
- Rechargeable in Battery Box or Generator

**Energy Crystal**
- Capacity: 100,000 EM
- Crafted from: 8x RE-Battery + 1x Diamond
- Mid-tier energy storage

**Lappack (Wearable Battery)**
- Capacity: 100,000 EM
- Worn in chest slot
- Automatically charges electric tools in hotbar
- Crafted from: Energy Crystal + Electronic circuits + Plates

#### Electric Tools

**Electric Drill**
- Mining speed: 2x faster than diamond pickaxe
- Energy consumption: 50 EM per block
- Capacity: 10,000 EM (uses RE-Battery)
- Modes: Normal, Big Dig (3x3), Precise (silk touch-like)

**Electric Chainsaw**
- Cuts wood: 4x faster than diamond axe
- Tree-felling mode: Cuts entire tree at once
- Energy consumption: 50 EM per block, 500 EM per tree
- Capacity: 10,000 EM

**Electric Hoe**
- Tills land: 3x3 area
- Auto-plants seeds from inventory
- Energy consumption: 10 EM per block
- Capacity: 5,000 EM

**Electric Wrench**
- Same as Bronze Wrench but uses energy instead of durability
- Capacity: 10,000 EM
- Never breaks

---

### UI/UX Improvements

#### Machine GUIs

**Standard Elements:**
- Energy bar (vertical, shows current/max EM)
- Progress bar (horizontal, shows processing progress)
- Input/output slots with icons
- Upgrade slots (4 slots, right side)
- Information tooltips on hover

**Advanced Features:**
- Recipe preview (shows what will be crafted)
- Energy consumption rate (EM/tick display)
- Estimated time remaining
- Side configuration panel (click sides to set input/output)

#### Cable Connectivity Visualization

**Visual Connections:**
- Cables render connections to adjacent cables/machines
- Different thickness for different cable tiers
- Color-coding for energy flow direction
- Particle effects showing energy movement

**Network Analyzer Tool**
- Right-click cable: Shows network info
- Displays: Total energy in network, producers, consumers
- Visual overlay: Highlights connected network
- Energy flow arrows

#### Information Display

**Energy Tooltips:**
- Machines: Show energy stored, consumption rate
- Cables: Show transfer rate, loss rate
- Generators: Show generation rate, fuel remaining

**Machine Statistics:**
- Total items processed
- Total energy consumed
- Uptime percentage
- Efficiency rating

**Guidebook/JEI Integration:**
- Recipe viewing for all machines
- Energy requirements displayed
- Upgrade effects explained
- Progression tree visualization

---

### Configuration System

**Config File Structure:**

```json
{
  "energy": {
    "cables": {
      "copper": {
        "transferRate": 32,
        "lossPerBlock": 0.0,
        "lossEnabled": false
      },
      "gold": {
        "transferRate": 128,
        "lossPerBlock": 0.1
      },
      "hv": {
        "transferRate": 512,
        "lossPerBlock": 0.2
      },
      "glassFiber": {
        "transferRate": 512,
        "lossPerBlock": 0.0
      }
    },
    "generators": {
      "coal": {
        "buffer": 10000,
        "output": 20,
        "generation": 10
      },
      "solar": {
        "generation": 1,
        "rainMultiplier": 0.5
      },
      "geothermal": {
        "buffer": 20000,
        "output": 20,
        "burnTime": 20000
      },
      "wind": {
        "baseGeneration": 2,
        "heightBonus": 0.1,
        "stormBonus": 5
      }
    },
    "machines": {
      "electricFurnace": {
        "buffer": 5000,
        "consumption": 2,
        "speedMultiplier": 1.5
      },
      "macerator": {
        "buffer": 10000,
        "consumption": 5,
        "processTime": 200
      },
      "extractor": {
        "buffer": 8000,
        "consumption": 3,
        "processTime": 160
      },
      "compressor": {
        "buffer": 12000,
        "consumption": 8,
        "processTime": 240
      }
    },
    "storage": {
      "batteryBox": {
        "basicCapacity": 100000,
        "advancedCapacity": 1000000,
        "ultimateCapacity": 10000000,
        "outputRate": 32
      }
    },
    "upgrades": {
      "overclocker": {
        "speedBonus": 0.5,
        "energyPenalty": 1.0
      },
      "energyStorage": {
        "bufferBonus": 0.5
      }
    }
  },
  "worldGen": {
    "ores": {
      "copper": {
        "enabled": true,
        "minHeight": 0,
        "maxHeight": 64,
        "veinSize": 8,
        "veinsPerChunk": 12
      },
      "tin": {
        "enabled": true,
        "minHeight": 0,
        "maxHeight": 48,
        "veinSize": 6,
        "veinsPerChunk": 10
      }
    }
  },
  "general": {
    "enableDebugLogging": false,
    "energyNetworkUpdateRate": 1,
    "maxCableNetworkSize": 5000
  }
}
```

**Runtime Reload:**
- `/em reload` command to reload config without restart
- Validates values on load
- Falls back to defaults on invalid values
- Logs config changes

---

### Progression System

**Early Game:**
1. Gather copper and tin ore
2. Craft coal generator
3. Build copper cables
4. Power electric furnace (faster smelting)

**Mid Game:**
1. Craft macerator (ore doubling)
2. Build solar panels for passive power
3. Create battery boxes for energy storage
4. Craft bronze tools and components

**Late Game:**
1. Advanced machines (extractor, compressor)
2. High-voltage cable networks
3. Electric tools
4. Automated processing chains
5. Ultimate solar panels

**End Game:**
1. Maximum efficiency setups
2. Fully automated factories
3. Glass fiber cable networks
4. All upgrades and tools

**Achievement Integration:**
- "Powered Up" - Craft first generator
- "Industrial Revolution" - Build all basic machines
- "Master Engineer" - Craft all machine upgrades
- "Renewable Energy" - Generate 1M EM from solar panels
- "Ore Baron" - Process 10,000 ores in macerator

---

## Technical Architecture

### Core Systems

```
EnergyNetwork
├── NetworkNode (machines, cables, generators)
│   ├── Position tracking
│   ├── Energy input/output capabilities
│   └── Connection management
├── EnergyTransfer (tick-based distribution)
│   ├── Provider scanning
│   ├── Receiver scanning
│   ├── Energy distribution algorithm
│   └── Cable loss calculation
└── PathFinding (cable network routing)
    ├── Network graph construction
    ├── Shortest path finding
    └── Network split detection

MachineRegistry
├── Machine definitions (block types, recipes)
├── Recipe systems (shaped, shapeless, machine-specific)
├── Upgrade handling (slot management, effect application)
└── GUI registration

BlockRegistry
├── Custom block types (generator, cables, machines)
├── Block entities (state management, NBT serialization)
└── Rendering (connection models for cables)

ConfigManager
├── JSON-based configs (parsing, validation)
├── Runtime reload (command integration)
└── Default values (fallback on missing/invalid)

RecipeManager
├── Machine recipe registration
├── Recipe lookup optimization
├── Input/output matching
└── Custom recipe types (macerator, extractor, compressor)
```

---

### File Structure

```
src/main/java/com/criticalrange/exaltedmachinery/
├── core/
│   ├── ExaltedMachinery.java          # Main plugin class
│   ├── EMRegistry.java                # Central registry for blocks/items/recipes
│   └── EMConfig.java                  # Config loader and manager
│
├── energy/
│   ├── IEnergyProvider.java           # Interface: can output energy
│   ├── IEnergyReceiver.java           # Interface: can receive energy
│   ├── IEnergyStorage.java            # Interface: has energy buffer
│   ├── IEnergyConductor.java          # Interface: transfers energy (cables)
│   ├── EnergyNetwork.java             # Network graph and transfer logic
│   ├── EnergyNetworkNode.java         # Individual node in network
│   └── EnergyStorageImpl.java         # Default energy storage implementation
│
├── machines/
│   ├── base/
│   │   ├── MachineBase.java           # Abstract base for all machines
│   │   ├── MachineBlockEntity.java    # Block entity with energy/inventory
│   │   ├── MachineRecipe.java         # Recipe definition interface
│   │   └── MachineGUI.java            # Base GUI for machines
│   │
│   ├── generator/
│   │   ├── CoalGenerator.java         # Phase 2: Coal burning generator
│   │   ├── SolarPanel.java            # Phase 3: Solar power
│   │   ├── GeothermalGenerator.java   # Phase 3: Lava power
│   │   └── WindTurbine.java           # Phase 3: Wind power
│   │
│   ├── processing/
│   │   ├── ElectricFurnace.java       # Phase 2: Electric smelting
│   │   ├── Macerator.java             # Phase 3: Ore doubling
│   │   ├── Extractor.java             # Phase 3: Resource extraction
│   │   └── Compressor.java            # Phase 3: Item compression
│   │
│   ├── storage/
│   │   └── BatteryBox.java            # Phase 3: Energy storage
│   │
│   └── upgrades/
│       ├── MachineUpgrade.java        # Base upgrade class
│       ├── OverclockerUpgrade.java    # Speed boost upgrade
│       ├── EnergyStorageUpgrade.java  # Buffer increase upgrade
│       ├── TransformerUpgrade.java    # Voltage upgrade
│       └── EjectorUpgrade.java        # Auto-output upgrade
│
├── blocks/
│   ├── EMBlock.java                   # Base block class
│   ├── EMBlockEntity.java             # Base block entity with NBT
│   └── BlockRegistration.java         # Block registration helper
│
├── items/
│   ├── EMItem.java                    # Base item class
│   ├── components/
│   │   ├── MachineCasing.java
│   │   ├── ElectronicCircuit.java
│   │   ├── HeatingCoil.java
│   │   └── ElectricMotor.java
│   │
│   ├── materials/
│   │   ├── MetalDust.java
│   │   ├── MetalPlate.java
│   │   └── Rubber.java
│   │
│   ├── energy/
│   │   ├── IEnergyItem.java           # Interface for energy-storing items
│   │   ├── REBattery.java
│   │   ├── EnergyCrystal.java
│   │   └── Lappack.java
│   │
│   └── tools/
│       ├── Wrench.java                # Phase 3: Machine wrench
│       ├── ElectricDrill.java
│       ├── ElectricChainsaw.java
│       ├── ElectricHoe.java
│       └── NetworkAnalyzer.java
│
├── network/
│   ├── cables/
│   │   ├── CableBase.java             # Base cable class
│   │   ├── CopperCable.java           # Phase 2: Basic cable
│   │   ├── GoldCable.java             # Phase 3: Mid-tier cable
│   │   ├── HVCable.java               # Phase 3: High voltage cable
│   │   └── GlassFiberCable.java       # Phase 3: Best cable
│   │
│   └── Transformer.java               # Phase 3: Voltage transformer
│
├── recipes/
│   ├── RecipeType.java                # Enum: FURNACE, MACERATOR, etc.
│   ├── MachineRecipeRegistry.java     # Central recipe storage
│   ├── FurnaceRecipe.java
│   ├── MaceratorRecipe.java
│   ├── ExtractorRecipe.java
│   └── CompressorRecipe.java
│
├── config/
│   ├── EMConfigValues.java            # Config value holder
│   ├── ConfigLoader.java              # JSON parsing
│   └── ConfigValidator.java           # Validation logic
│
├── commands/
│   ├── EMCommand.java                 # Base command
│   ├── ReloadCommand.java             # Config reload
│   ├── DebugCommand.java              # Debug info
│   └── NetworkInfoCommand.java        # Energy network stats
│
├── events/
│   ├── PlayerJoinHandler.java
│   ├── BlockPlaceHandler.java         # Cable network updates
│   └── BlockBreakHandler.java         # Cable network updates
│
└── util/
    ├── EnergyUtils.java               # Helper methods for energy
    ├── InventoryUtils.java            # Inventory management helpers
    ├── NBTUtils.java                  # NBT serialization helpers
    └── MathUtils.java                 # Math/calculation helpers
```

---

## Development Guidelines

### 1. Code Standards

**Naming Conventions:**
- Classes: PascalCase (e.g., `CoalGenerator`, `EnergyNetwork`)
- Methods: camelCase (e.g., `extractEnergy()`, `canReceive()`)
- Constants: UPPER_SNAKE_CASE (e.g., `MAX_TRANSFER_RATE`, `DEFAULT_BUFFER`)
- Packages: lowercase (e.g., `energy`, `machines.generator`)

**Documentation:**
- All public APIs must have Javadoc
- Explain why, not what (code should be self-explanatory)
- Document edge cases and assumptions
- Example usage in complex APIs

**Code Organization:**
- Keep methods focused and small (< 50 lines ideally)
- Single Responsibility Principle for classes
- Use meaningful variable names (no single letters except loops)
- Avoid deep nesting (max 3 levels)

**Error Handling:**
- Never swallow exceptions silently
- Log errors with context
- Fail gracefully (don't crash server)
- Validate inputs at API boundaries

### 2. Energy Balance

**Design Principles:**
- Generator output should match typical consumption needs
- Cables should be bottleneck for very large systems
- Machines should have trade-offs (speed vs energy vs cost)
- Upgrades should have meaningful costs

**Balance Guidelines:**
- Early game: Coal generator (20 EM/tick) powers 2-3 basic machines
- Mid game: Solar panels supplement but don't replace fuel generators
- Late game: Multiple generators + battery boxes for large factories
- Cable tiers force network design decisions

**Energy Values:**
- 1 coal → ~4000 EM (enough for ~2000 smelting operations in electric furnace)
- 1 lava bucket → ~400,000 EM (20,000 ticks * 20 EM/tick)
- Solar panel → 20 EM/day average (accounting for night)
- Ore doubling cost: ~1000 EM per ore (500 ticks * 2 EM/tick)

### 3. Testing Strategy

**Unit Tests:**
- Test energy transfer calculations
- Test cable network pathfinding
- Test recipe matching logic
- Test config parsing and validation

**Integration Tests:**
- Test complete generator → cable → machine chains
- Test multiple machines sharing one generator
- Test network splits and rejoins
- Test machine state persistence

**Performance Tests:**
- Benchmark energy network with 100+ cables
- Profile tick time with 50+ active machines
- Memory profiling for network graphs
- Stress test with maximum configured values

**Manual Testing:**
- Playthrough from early to end game
- Test all machine recipes
- Verify all tooltips and GUI elements
- Test edge cases (breaking cables, removing machines mid-process)

### 4. Compatibility

**Hytale API Usage:**
- Use official asset system for blocks/items
- Follow Hytale's event system patterns
- Use Hytale's NBT/data persistence
- Don't use reflection unless absolutely necessary

**Configuration:**
- Never hardcode values
- Make everything configurable where reasonable
- Provide sensible defaults
- Document config options in comments

**Mod Compatibility:**
- Use standard Hytale APIs
- Don't modify vanilla mechanics unless necessary
- Provide API for other mods to interact with energy system
- Register oredict-style entries for materials (if Hytale supports)

**Version Compatibility:**
- Target specific Hytale server version
- Handle API changes gracefully
- Maintain backwards compatibility for save data
- Provide migration tools for breaking changes

---

## Milestones

### Phase 1 Milestones

- [x] **Milestone 1.1:** Package restructure complete
  - All files moved to `com.criticalrange.exaltedmachinery`
  - Sub-packages created
  - Build succeeds

- [x] **Milestone 1.2:** Configuration updated
  - `manifest.json` updated
  - `gradle.properties` updated
  - Entry point correct

- [x] **Milestone 1.3:** Documentation updated
  - README.md reflects mod (not template)
  - AGENTS.md created with full plan
  - Build instructions verified

- [x] **Milestone 1.4:** Verification
  - `./gradlew build` succeeds
  - Mod loads in Hytale server
  - No errors in logs

### Phase 2 Milestones

- [x] **Milestone 2.1:** Energy system foundation ✅
  - Interfaces defined (IEnergyProvider, IEnergyReceiver, IEnergyStorage, IEnergyConductor)
  - EnergyStorageImpl provides default implementation
  - Configuration system for all energy values
  - Classes compile successfully

- [x] **Milestone 2.2:** Coal generator implemented ✅
  - CoalGenerator class with burn logic
  - Energy generation while burning fuel
  - Configurable buffer, output, and generation rates
  - Fuel efficiency multiplier support
  - Active state tracking

- [x] **Milestone 2.3:** Copper cable implemented ✅
  - CopperCable class with energy transfer
  - Configurable transfer rate (32 EM/tick)
  - Optional energy loss per block
  - Position-based connection logic
  - Transfer rate limiting

- [x] **Milestone 2.4:** Electric furnace implemented ✅
  - ElectricFurnace class with processing logic
  - Energy consumption while smelting
  - Speed multiplier (1.5x faster than vanilla)
  - Progress tracking and energy requirements
  - Pause/resume when energy insufficient

- [x] **Milestone 2.5:** Logic demonstration complete ✅
  - Energy system demo shows generator → cable → furnace flow
  - All machines tick correctly
  - Energy transfers between components
  - Configuration values control behavior
  - Command to run demo (/exalted_machinery)

- [x] **Milestone 2.6:** Phase 2 Core Logic Complete! ✅
  - All machine classes implemented and compile
  - Energy interfaces working
  - Configuration system functional
  - Demo proves energy system works
  - **Ready for Hytale integration (blocks, items, GUIs)**

**Phase 2 Status:** Core energy system complete! 🎉
**Date:** January 19, 2026
**Files Created:** 14 Java classes
**JAR Size:** 19KB

**What Works:**
- ✅ Energy generation (Coal Generator burns fuel, generates EM)
- ✅ Energy storage (machines have internal buffers)
- ✅ Energy transfer (cables pass energy between components)
- ✅ Energy consumption (Electric Furnace uses EM to process)
- ✅ Configuration system (all values configurable)
- ✅ Logic simulation (demo command shows it working)

**What's Integrated:**
- ✅ **Machine Manager** - Tracks all machines in the world
- ✅ **Real-time Tick System** - Updates machines 20 times/second
- ✅ **Energy Network** - Distributes energy from generators through cables to machines
- ✅ **Command System** - `/machine` command to spawn and test machines
- ✅ **Live Testing** - Machines tick in real-time on the server

**How to Test:**
1. Join the server
2. Run `/machine` command
3. Watch the server console for real-time machine status updates!
4. The generator burns coal, cables transfer energy, furnace processes items

**Phase 2 Integration Status: Working! 🎉**
- Machines tick in real-time
- Energy flows through the network
- Everything works without actual blocks (logic-based testing)

**Future Enhancements (Phase 3+):**
- Physical blocks players can place
- GUIs and inventories  
- Visual effects
- More machines and features

### Phase 3 Milestones

- [ ] **Milestone 3.1:** Processing machines
  - Macerator implemented and tested
  - Extractor implemented and tested
  - Compressor implemented and tested
  - Battery Box implemented and tested
  - All recipes working

- [ ] **Milestone 3.2:** Advanced power generation
  - Solar panel implemented
  - Geothermal generator implemented
  - Wind turbine implemented
  - All generators balanced

- [ ] **Milestone 3.3:** Power distribution
  - Gold cable implemented
  - HV cable implemented
  - Glass fiber cable implemented
  - Transformer implemented
  - Cable network handles all tiers

- [ ] **Milestone 3.4:** Resources and crafting
  - New ores added (if world gen supported)
  - All processed materials implemented
  - All components implemented
  - Crafting chains complete

- [ ] **Milestone 3.5:** Machine upgrades
  - Upgrade system implemented
  - Overclocker upgrade working
  - Energy storage upgrade working
  - Transformer upgrade working
  - Ejector upgrade working
  - Redstone upgrade working

- [ ] **Milestone 3.6:** Tools and items
  - Wrench implemented
  - RE-Battery implemented
  - Energy Crystal implemented
  - Lappack implemented
  - Electric drill implemented
  - Electric chainsaw implemented
  - Electric hoe implemented

- [ ] **Milestone 3.7:** UI/UX polish
  - All machine GUIs polished
  - Cable connection visualization complete
  - Network analyzer tool working
  - Tooltips comprehensive
  - Information displays accurate

- [ ] **Milestone 3.8:** Phase 3 Complete
  - All features implemented
  - Balance testing complete
  - Performance optimized
  - Documentation complete
  - Full playthrough tested
  - Ready for release

---

## Success Criteria Summary

### Phase 1 Success Criteria
✅ All files use `com.criticalrange.exaltedmachinery` package structure
✅ `./gradlew build` succeeds without errors
✅ Mod loads in Hytale server with new package name
✅ Basic commands and events still work
✅ Documentation reflects actual mod (not template)

### Phase 2 Success Criteria
- ✅ Coal generator generates EM from coal/charcoal
- ✅ Copper cables transfer energy between blocks
- ✅ Electric furnace smelts items using EM
- ✅ Complete generator → cable → furnace chain works
- ✅ All machine states persist through server restart
- ✅ Configuration file controls energy values
- ✅ No server lag with moderate-sized networks
- ✅ All unit and integration tests pass

### Phase 3 Success Criteria
- ✅ All processing machines (macerator, extractor, compressor) working
- ✅ All power generation types (solar, geothermal, wind) working
- ✅ All cable tiers and transformer functional
- ✅ Complete resource/crafting chains implemented
- ✅ Machine upgrade system fully functional
- ✅ All tools and energy items working
- ✅ UI/UX polished and informative
- ✅ Configuration comprehensive and documented
- ✅ Full tech tree playable from early to end game
- ✅ Performance acceptable with large setups
- ✅ No critical bugs
- ✅ Complete documentation (user guide, API docs)

---

## Future Considerations (Phase 4+)

**Nuclear Reactors:**
- Uranium processing chain
- Reactor chambers with heat management
- Meltdown mechanics
- Very high energy output

**Automation:**
- Item pipes/tubes
- Fluid pipes
- Sorting systems
- Autocrafting

**Advanced Machines:**
- Ore washing plant
- Thermal centrifuge
- Industrial blast furnace
- Mass fabricator

**Multiblock Structures:**
- Large machines built from multiple blocks
- Industrial turbines
- Industrial electrolyzer

**Wireless Energy:**
- Wireless energy transmitter/receiver
- Dimensional energy storage

---

This document serves as the complete development roadmap for Exalted Machinery. Each phase builds incrementally on the previous one, ensuring a solid foundation before adding complexity.
