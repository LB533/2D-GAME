# Dungeon Crawler – Game Design Document

*Updated 2026-10-23. Replaces the earlier .odt version.*

## Vision

A 2D top-down, turn-based dungeon crawler for desktop: one hero explores Tiled maps, makes choices in events and fights groups of enemies. The player picks a class at the start, then descends floor by floor.

| | |
|---|---|
| Genre | 2D top-down dungeon crawler, turn-based combat |
| Party | One hero against several enemies |
| Platform | Desktop (libGDX LWJGL3 launcher), also runnable in Docker through a browser (VNC) |
| Tech | Java (Java 8 language level, builds on JDK 17), libGDX, Tiled `.tmx` maps, Gradle |
| Java package | `io.github.game2d.dungeoncrawler` |
| Modules | `core` (game and rules), `lwjgl3` (desktop launcher) |
| Design pillars | *To define: 3 to 5 short statements about what the game must always feel like* |
| Target length of a run | *To define* |

## Core gameplay loop

The hero walks a floor, triggers fights and events by stepping on map rectangles, collects gold and items, then takes an exit to the next floor.

1. Choose a class on the character select screen.
2. Start on the first floor at the start spawn point.
3. Walk the map. Entering an event rectangle triggers a battle, a random event or an exit.
4. Win battles for gold and sometimes an item. Make event choices for gold, stats and other effects.
5. Equip gear and drink potions from the inventory screen.
6. Take an exit to the next floor. Floors are one-way for now.
7. If the hero dies, the game over screen appears.

## Player classes

The hero is one of five classes: Tank, Mage, Thief, Priest or Assassin. A new hero starts as a new `Player`, then the class applies its stats (`PlayersetStats(name, maxHealth, maxMagick, attack, defense, initiative)`) and sets the class name the game uses to pick the sprite.

| Class | Role | HP | Attack | Defense | Initiative | Magick | Skill |
|---|---|---|---|---|---|---|---|
| Tank | Survives damage more easily | 24 | 5 | 4 | 4 | 6 | Sweep (damages all enemies) |
| Mage | Area damage | 12 | 2 | 2 | 2 | 10 | Fireball (damages all enemies) |
| Thief | Loot and traps | 12 | 4 | 3 | 8 | 3 | No combat skill, can use more chests and traps |
| Priest | Heals and buffs | 20 | 3 | 3 | 3 | 6 | Regeneration (heals self) |
| Assassin | Damage dealer | 12 | 5 | 2 | 6 | 6 | Backstab (single target) |

Change since the first version: hit points are halved compared to the first draft, so fights are shorter and events that cost health hurt more.

### Skills

Skills cost Magick. A skill has a type: `SELF`, `ENEMY` (one target) or `ALL_ENEMY`.

| Skill | Class | Type | Cost | Amount |
|---|---|---|---|---|
| Fireball | Mage | All enemies | 5 | 10 |
| Sweep | Tank | All enemies | 3 | 4 |
| Backstab | Assassin | One enemy | 3 | 8 |
| Regeneration | Priest | Self (heal) | 3 | 5 |

## Exploration

Each floor is one Tiled map shown by its own `GameScreen`, created with the map file and the name of the spawn point where the hero appears.

- **Movement:** arrow keys (WASD possible later).
- **Camera:** follows the hero, clamped to the map edges, 640 by 360 view scaled by a `FitViewport`.
- **Triggers:** an event fires when the hero enters its rectangle; the first overlapping rectangle wins.
- **Progress on a floor:** a won battle or finished random event is marked as done for that screen.
- **Floors are one-way:** the next map has no exit back, so the old screen is disposed and its progress is dropped.
- **Debug keys:** `B` starts the `goblin_ambush` battle, `I` opens the inventory, `E` opens the shrine event.

### Tiled conventions

| Layer | Kind | Purpose |
|---|---|---|
| `walls` | Tile layer | Any tile in this layer blocks movement |
| `events` | Object layer | Rectangles with a `type` property. Spawn objects can live here too, found by name |
| `spawns` | Object layer (optional) | Named points where the hero can appear |

| `type` | Properties | Effect |
|---|---|---|
| `battle` | `battle` = id in `All_Battles` | Opens the fight screen, rewards on victory |
| `random` | `random` = id in `All_Events` | Opens the event screen |
| `exit` | `map` = next `.tmx` file, `spawn` = spawn name (defaults to `start`) | Loads the next floor |

Spawn lookup tries the requested name, then `start`, then a fixed fallback position, and logs a warning each time it falls back. A typo in a battle or event id throws immediately instead of silently doing nothing.

## Combat

Fights are turn-based, one hero against several enemies, shown from the hero's point of view: the screen only shows the enemies. The rules live in `Battle`; `FightScreen` only displays them.

- **Who goes first:** the hero if its initiative is at least that of the fastest living enemy.
- **Damage:** `max(1, attacker attack - target defense)` for both sides.
- **Hero skills:** cost Magick; types are self (heal), one enemy and all enemies.
- **Enemy phase:** enemies attack one at a time, in list order. Dead enemies are skipped.
- **Feedback:** the attacking enemy lunges toward the viewer, the screen flashes red and shakes when the hero is hit, damage numbers pop up.
- **Rewards:** each `BattleDefinition` carries a gold reward and an optional item reward. Both are given by a callback (`onWin`) when the hero wins. If the hero loses, the game over screen appears.

```mermaid
stateDiagram-v2
    [*] --> PlayerTurn
    PlayerTurn --> EnemyTurn: attack or skill
    EnemyTurn --> PlayerTurn: every enemy has acted
    EnemyTurn --> Over: player at 0 HP
    PlayerTurn --> Over: last enemy dead
    Over --> [*]
```

| Screen state | Meaning |
|---|---|
| `MENU` | Choose attack, skills or another action |
| `SKILLS` | Choose a skill |
| `TARGET` | Choose the enemy to hit |
| `PLAYER_ACTION` | The hero's action plays |
| `ENEMY_WAIT` / `ENEMY_ACTION` | The next living enemy waits, then attacks |
| `ENDING` | Victory or defeat is shown, then the screen closes |

### Enemies

| Enemy | HP | Attack | Defense | Initiative | Zone |
|---|---|---|---|---|---|
| Skeleton | 5 | 4 | 2 | 1 | Dungeon |
| Goblin | 6 | 5 | 2 | 4 | Dungeon |
| Venomous Frog | 5 | 4 | 1 | 5 | Poison swamp |
| Snakemen | 7 | 5 | 2 | 6 | Poison swamp |
| Medusa | 20 | 9 | 1 | 7 | Boss |
| Yeti | 9 | 6 | 2 | 3 | Ice caves |
| Ice Golem | 10 | 4 | 3 | 1 | Ice caves |
| Ice Wyrm | 24 | 8 | 2 | 6 | Ice caves, boss |
| Demon | 18 | 8 | 2 | 5 | Boss |

*The zone column is a suggestion from the themes of the sprites and events; adjust it to your maps.*

Enemies are built fresh for every fight (`EnemyMaker`), so a rematch never reuses a dead enemy. Sprites are named after the enemy (`ice_golem.png`, `ice_wyrm.png`, `yeti.png`) and drawn in the Medusa art style: front facing, white and blue tones.

### Balance notes

- With hit points halved and defense at 2 to 5, early enemies with attack 4 to 6 hit hard; the Mage (defense 2, 12 HP) is the first class that will feel it.
- Equipment is the main lever: armor adds 2 to 6 defense, which turns many enemy hits into the minimum of 1.

## Events

An event is data, not code: a title, a description and a list of choices, each with an optional requirement and an outcome made of effects. New events are added by writing data in `All_Events`.

| Concept | Role | Example |
|---|---|---|
| Event | id, title, description, choices | `shrine` |
| Choice | label, optional `Requirement` (none = always available), `Outcome` | "Pick the lock" |
| Requirement | `playerTest`, `itemTest` and `describe()` for the locked message | `IsClass("Assassin")` |
| Outcome | story text and a list of Effects | "You pocket some coins." |
| Effect | `apply(Player)` changes the hero and returns a result line | `GainGold(30)` |

```mermaid
flowchart LR
    Event --> Choice --> Outcome
    Requirement -. locks .-> Choice
    Outcome --> E1[GainGold]
    Outcome --> E2[LoseHealth]
    Outcome --> E3[GainStrength ...]
```

### Effects

| Effect | What it does |
|---|---|
| `GainGold` | Adds gold |
| `GainHealth` | Heals, capped at max health |
| `LoseHealth` | Damages the hero |
| `GainMagick` | Adds Magick |
| `GainStrength` | Adds permanent attack |
| `GainInitiative` | Adds permanent initiative (`bonusInitiative`) |
| `GainDefense` | Adds permanent defense (`bonusDefense`) |

### Requirements

| Requirement | Test |
|---|---|
| `IsClass` | The hero's class matches |
| `hasItem` | The hero carries or wears the named item |

### Event catalog (19 events)

| Zone | Event ids |
|---|---|
| Dungeon | `shrine`, `spike_trap`, `chest`, `dead_adventurer` |
| Poison swamp | `poison_spring`, `glowing_mushrooms`, `spore_cloud`, `poison_chest`, `rotten_chest`, `poison_dart_trap`, `gas_vent` |
| Ice caves | `thin_ice`, `frozen_fountain`, `falling_icicles`, `frozen_traveler`, `ice_chest`, `island_chest`, `ice_spikes`, `avalanche` |

Examples of the stat effects in use:

| Event | Choice | Result |
|---|---|---|
| `shrine` | Pray at the altar | Heal 5, gain 2 Magick |
| `spike_trap` | Brace yourself | Lose 3 health, gain 1 defense |
| `rotten_chest` | Smash it open | Gain 20 gold, gain 1 strength |

### Event screen

UP/DOWN or W/S moves the selection and ENTER or SPACE confirms. Choices the hero cannot take stay visible but dimmed, with the reason. Effects are applied once, when a choice is confirmed. The result is shown, then ENTER closes the screen. If the hero dies, the game over screen appears.

Place an event on a map with a rectangle in the `events` layer: `type = random` and `random = <event id>`.

## Items and inventory

Every item has a name and a description. Items are created by static factory methods in `All_Items`; every call returns a new object, so a bag can hold two clubs and remove only one. Battle rewards use `ItemMaker` method references such as `All_Items::chainmail` or `All_Items::randomArmor`.

| Type | Items | Values |
|---|---|---|
| Weapon | wooden club, rusty dagger, iron sword, steel axe, apprentice staff | Damage 2, 3, 5, 7, 4 |
| Armor | leather armor, chainmail, plate armor (random armor also exists) | Defense 2, 4, 6 |
| Shield | wooden shield, iron shield | Defense 1, 3 |
| Potion | small and large healing, weak and strong poison | Healing 15, 40. Poison 5, 12 |
| Utility | iron key, rope, torch | Used by events (`hasItem`) |

### Equipment and stats

- The hero has three slots: weapon, armor, shield.
- `equipWeapon`, `equipArmor` and `equipShield` take the item from the bag, send the previous item back to the bag and fill the slot in one call.
- `unequip` returns the item to the bag.
- `getAttack()`, `getDefense()` and `getInitiative()` are derived: base stat plus equipment plus permanent bonuses from events. Unequipping restores the base value exactly.
- `drinkPotion` applies a potion, removes it from the bag and returns a message.

### Inventory screen

Opened with `I` and closed with `ESC` or `I`. It shows the hero's stats and gold, the bag, and the equipment slots; a state enum decides what each key does (browse, equip, use). It resizes with the window.

### Planned

- ☐ Effect of poison (currently only a potion type)
- ☐ What keys, rope and torch unlock on maps
- ☐ Item rewards on more battle definitions

## Screens and UI flow

```mermaid
flowchart TD
    Menu --> ClassSelect --> Game[GameScreen]
    Game --> Fight[FightScreen]
    Game --> Event[EventScreen]
    Game --> Inv[InventoryScreen]
    Fight -->|win, onWin| Game
    Event -->|onClose| Game
    Inv -->|close| Game
    Game -->|exit tile| Game2[GameScreen, next map]
    Fight -->|lose| Over[Game over]
    Event -->|death| Over
```

The game screen opens the fight, event and inventory screens and gets control back when they close, through `Runnable` callbacks (`onWin`, `onClose`). An exit creates a new game screen for the next map and disposes the old one.

## Technical architecture

```mermaid
flowchart TD
    Tiled[Tiled maps] --> GS[GameScreen]
    Cat[All_Battles, All_Events, All_Items] --> GS
    GS --> FS[FightScreen] --> B[Battle]
    GS --> ES[EventScreen] --> EM[Event model]
    GS --> IS[InventoryScreen] --> P[Player + Inventory]
```

Map objects carry ids. The game screen looks each id up in a catalog, and the rules classes do the work with no drawing code, so the rules can change without touching any screen and can be unit-tested without a window.

### Design patterns used

| Pattern | Where |
|---|---|
| Static factory | `All_Items` |
| Factory object | `ItemMaker`, `EnemyMaker`, `BattleDefinition` |
| Adapter | `maker(Goblin::applyStats)` in `All_Battles` |
| Registry | `All_Events`, `All_Battles`, `allSkills` |
| Strategy | `Effect`, `Requirement` |
| Command | `Effect.apply(Player)` inside `Outcome` |
| State | Screens, `Battle` turn flags, inventory state enum |
| Callback | `onWin`, `onClose` |
| Facade | `Player` equip methods, `Battle` |
| Polymorphism | `Item` subclasses, `Combatant` |
| Dependency injection | Constructors of `Battle`, `FightScreen`, `EventScreen` |
| Data-driven design | Tiled properties and catalogs |
| Game loop | libGDX `render()` in each screen |

A separate document describes each one in detail.

### Conventions

- **Registries:** filled in a static block; the map must be declared above the entries; duplicate ids are rejected.
- **Rules apart from presentation:** `Battle` decides outcomes, `FightScreen` shows them. Effects change the `Player`, `EventScreen` shows the result.
- **Screens:** `Game.setScreen` hides the old screen but does not dispose it. A screen that never returns disposes itself, and a `leaving` flag defers the switch to the end of the frame.
- **Resources:** create textures, the batch and fonts in the constructor, never in `render` or `show()`, and free them in `dispose()`.
- **Drawing order:** clear, apply viewport, set camera and projection, then draw back to front. A sprite batch and a shape renderer are never open at the same time.
- **Map to screen:** an exit creates a new `GameScreen(game, player, mapFile, spawnName)`. The event check runs last in `render`, after drawing, because an exit disposes the screen.

## Art and audio

Art is loaded from PNG files by name, so adding art means dropping a correctly named file into the assets folder; a missing file falls back to a plain shape instead of crashing.

| Asset | Path | Notes |
|---|---|---|
| Hero on the map | `sprites/<class>_still.png` | Class name in lowercase, drawn at 32 by 40 pixels. White square if missing |
| Hero walk animation | `sprites/<class>/walk_<n>.png` | Planned: numbered frames, played while moving |
| Fight background | `sprites/dungeon_combat_bg.png` | Drawn behind the enemies |
| Enemy sprite | `sprites/enemies/<enemy_name>.png` | Lowercase with underscores (`ice_golem.png`). Rectangle if missing |

- **Screen sizes:** map view 640 by 360, menus and inventory 960 by 540, all scaled with a `FitViewport`.
- **Art style:** front-facing enemy portraits in pixel art with a dark outline and bevelled shading (Medusa, Yeti, Ice Wyrm and Ice Golem share it). *To define: palette, tile size and sprite size.*

### Audio

All music is in MP3 format, in the assets folder.

| File | Used for |
|---|---|
| `intro.mp3` | Intro video and menu |
| `floor.mp3` | Exploration, first floor |
| `floor2.mp3` | Exploration, second floor |
| `floor3.mp3` | Exploration, third floor |
| `battle.mp3` | Fight screen |

- **Intro video:** a 30 second intro (`dungeon_intro.mp4`) made from the menu music and the sprites.
- **Free music:** tracks from Pixabay must be credited in the game credits.
- *To define: sound effects for hits, events and menus.*

## Quality, build and delivery

| Topic | Current state |
|---|---|
| Tests | JUnit 5, in `core/src/test/java/io/github/game2d/dungeoncrawler/` (`Battle`, `Player`, `Inventory`, events, catalogs, classes and effects) |
| Coverage | JaCoCo on the logic packages (screens and `Main` excluded); `jacocoTestCoverageVerification` fails the build under 80% of lines; last report about 87% |
| Reports | `core/build/reports/tests/test/index.html` and `core/build/reports/jacoco/test/html/index.html` |
| Javadoc | Present on all classes (`{@code}` instead of `{@link}` for classes in other packages) |
| Docker | Two-stage `Dockerfile` on `eclipse-temurin:17`: the build stage runs `core:test` and `lwjgl3:dist`, the runtime stage (JRE 17 plus the X11 and OpenGL libraries LWJGL needs) copies the jars to `/app/libs` and starts the first jar found. The container draws on the host display through the X11 socket |
| Compose | One `game` service (image `mygame:latest`) with `DISPLAY` passed in, `/tmp/.X11-unix` mounted and `/dev/dri` shared for graphics. Needs a Linux host with X11 (or WSLg); Docker Desktop on Windows or macOS cannot share the X11 socket |
