# Modern Villagers (Minecraft 1.12.2 Forge)

Backports **1.14–1.20.1 Village & Pillage** villager trading, functional workstations, bed-based breeding, daily schedules, zombie villager curing discounts, layered 3D villager outfits, modern sound effects, and full biome-themed modern villages to **Minecraft 1.12.2 Forge** — with **zero external mod dependencies**.

## Download & Install (Players)

1. Install **Minecraft 1.12.2** with **Forge 14.23.5.2859** (or compatible 1.12.2 Forge).
2. Download `modernvillagers-1.0.0.jar` from the **[Releases](../../releases)** page.
3. Drop the `.jar` into your `.minecraft/mods` folder and launch!

## Features

- **11 Functional 3D Workstations + Swinging Bell** (plus vanilla Brewing Stand & Cauldron):
  - **Lectern** (Librarian — holds & reads both Written Books and Book & Quills, comparator output)
  - **Composter** (Farmer — hollow rising-level composter producing Bone Meal)
  - **Barrel** (Fisherman — 27-slot storage container, opens under solid blocks)
  - **Smoker** (Butcher — 2× speed food cooking with animated fire)
  - **Blast Furnace** (Armorer — 2× speed ore/metal smelting with animated fire)
  - **Cartography Table** (Cartographer — zoom out maps up to level 4 with Paper, clone with Empty Map)
  - **Fletching Table** (Fletcher)
  - **Grindstone** (Weaponsmith — disenchants items returning XP orbs, repairs gear)
  - **Loom** (Shepherd — applies dye & 20 selectable banner patterns)
  - **Smithing Table** (Toolsmith — XP-free gear repair & Iron-to-Diamond upgrades preserving enchants)
  - **Stonecutter** (Mason — animated spinning sawblade, cuts stone/cobble/sandstone/quartz/bricks/purpur)
  - **Bell** (3D swinging animation when rung/hit/shot, alerts nearby villagers to run to their beds)
- **Modern 1.14–1.20.1 Trading System**:
  - Scrollable Trading GUI with click-to-autofill, **Spacebar** trade refill for mass-trading, XP bar, Novice → Master ranks, discounted green prices, and out-of-stock indicators.
  - Break & replace workstations at Novice (0 XP) to reroll professions & trades; locks after the first trade.
  - Restocks up to 2×/day at claimed workstations during work hours with authentic modern sounds and green particles.
  - Stackable zombie villager curing discounts (up to 5× by default) & gossip/reputation pricing.
- **Bed-Based Breeding & Daily Schedule**:
  - Replaces 1.12.2 door counting with unclaimed beds (2-block headroom) + food (3 bread or 12 carrots/potatoes/beetroots).
  - Villagers actively seek dropped bread/crops from 12 blocks away, share food, court with hearts, sleep in claimed beds at night, work during the day, and gather at the Bell in the afternoon.
- **Full Modern Biome-Themed Villages**:
  - Replaces vanilla 1.12.2 villages with **Plains, Desert, Savanna, Taiga, and Snowy** villages featuring Bell meeting plazas, biome paths, lamp posts, hay piles, furnished houses, Library, fireproof Smithy Forge, Church steeple, Butcher Shop + livestock pen, Profession Workshops, framed farms with Composters, loot chests, Iron Golems, and biome-matched villagers.
- **Mod Compatibility & Config**:
  - Preserves external modded villager professions; configurable via `config/modernvillagers.cfg`.

## Building from Source (IntelliJ IDEA / Gradle)

```bash
./gradlew build
```

Built JARs are output to `build/libs/modernvillagers-1.0.0.jar`.
