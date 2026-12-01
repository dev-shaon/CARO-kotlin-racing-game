# CARO – 3D Car Racing (Android, Kotlin, Jetpack Compose, MVVM)

## Run
1. Android Studio Koala (2024.1) or newer -> **Open** this folder (`CARO`).
2. Let Gradle sync (needs internet the first time; JDK 17 = Studio's bundled JBR).
3. Pick an emulator / phone (Android 7.0+, API 24) -> **Run**. The game runs in landscape.

## Gameplay
- 4 maps x 25 levels = **100 levels** (Jungle 1-25, Mountain 26-50, Snow Road 51-75, Desert 76-100).
- Every 5th level is a **Boss race** (2x diamonds), every 5th+3 is a **Time Trial**.
- Finish top-3 to win (1st = 3 stars, 2nd = 2, 3rd = 1). Winning pays **diamonds** and unlocks the next level.
- Clearing level 25/50/75 unlocks the next map (+500 bonus diamonds).
- **Garage**: 100 cars (Starter / Common / Rare / Epic / Legendary) and 66 car parts
  (engine, tires, brakes, nitro, spoiler, body kit, paint, rims) are unlocked with diamonds.
- Controls: hold ◀ ▶ to steer, BRAKE, NITRO. Gas is automatic.

## MVVM structure (package com.caro.racing)
```
data/
  model/Models.kt            data classes (Car, Part, Level, PlayerProgress, MapTheme ...)
  CarCatalog.kt              100 cars (generated, deterministic)
  PartCatalog.kt             66 parts
  LevelCatalog.kt            100 levels, 4 maps
  MapThemes.kt               colours / decor / grip per map
  repository/GameRepository  single source of truth, StateFlow + SharedPreferences (JSON) save
domain/
  BuildResolver.kt           car + equipped parts -> final stats & visuals
  RewardCalculator.kt        stars + diamond rewards
game/
  Track.kt                   procedural track from level seed
  RaceEngine.kt              pure-Kotlin simulation (physics, AI, laps, nitro, collisions)
  RaceRenderer.kt            pseudo-3D perspective road renderer (Compose Canvas)
  CarPainter.kt              draws cars (colour / spoiler / body kit / rims all visible)
ui/
  viewmodel/                 HomeViewModel, GarageViewModel, RaceViewModel, factory
  screens/                   Splash, Menu, MapSelect, LevelSelect, Garage, Race
  components/, theme/, navigation/
```
View -> ViewModel (StateFlow) -> Repository -> SharedPreferences. `RaceEngine` has no Android imports.

## Tuning
- Prices / rewards: `CarCatalog`, `PartCatalog`, `RewardCalculator`.
- Difficulty: `LevelCatalog` (laps, AI count, `aiDifficulty`), AI speed in `RaceEngine`.
- Car handling: formulas at the top of `RaceEngine`.

## Notes
- "3D" is a classic pseudo-3D (perspective-projected road, no mesh models), so the project needs
  zero external assets. Real 3D models (libGDX/Filament) can replace `game/RaceRenderer.kt` +
  `CarPainter.kt` while `RaceEngine` and everything else stay unchanged.
- No audio yet. Progress is saved locally.
