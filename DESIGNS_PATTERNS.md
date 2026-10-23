# Design Patterns in the Dungeon Crawler — Expanded Guide

> Expanded from the supplied project note. The class names and behaviours below follow that note. Code snippets are illustrative Java 8 sketches, not verified drop-in replacements for the project source.

## 1. Big picture

The game uses design patterns to keep three concerns separate:

- **Content creation and lookup:** factories create fresh items/enemies; registries find named events and battles.
- **Game rules:** `Battle`, `Player`, `Inventory`, `Effect`, and `Requirement` contain rules that can be tested without libGDX.
- **Presentation and flow:** screens draw, forward input, and report results through callbacks.

```mermaid
flowchart TD
    GS[GameScreen<br/>gameplay hub] -->|opens| FS[FightScreen]
    GS -->|opens| ES[EventScreen]
    GS -->|opens| IS[InventoryScreen]

    FS -->|uses| B[Battle rules]
    FS -->|receives| CB[onWin callback]
    ES -->|runs| O[Outcome / Effects]
    ES -->|receives| CC[onClose callback]
    IS -->|reads/updates| P[Player + Inventory]

    B --> P
    B --> E[Enemy objects]
    B --> SK[Skills]
    CB --> GS
    CC --> GS

    CAT[All_Battles / All_Events registries] -->|lookup by id| GS
    CAT --> BD[BattleDefinition]
    BD -->|creates fresh| E
    BD -->|creates reward| IT[Item]
```

**How to read it:** screens coordinate the user experience, while the rules layer owns game decisions. Registries provide content by id, and factories create the runtime objects needed for a particular encounter.

## 2. Pattern catalogue

| Pattern | Project example | Why it is useful | Watch out for |
|---|---|---|---|
| Static factory method | `All_Items.woodenClub()`, `ironSword()` | Produces a fresh item instance each time | Avoid accidentally returning a shared mutable object |
| Factory object | `ItemMaker`, `EnemyMaker`, `BattleDefinition` | Defers object creation until a fight begins | Be explicit about who owns a created reward |
| Adapter | `maker(Goblin::applyStats)` | Converts “configure an enemy” into “create an enemy” | Keep the adapter small and predictable |
| Registry | `All_Events`, `All_Battles`, `allSkills` | Central lookup by stable id | Global static catalogs can complicate isolated tests |
| Strategy | `Effect`, `Requirement` | Makes behaviour replaceable by object | Too many tiny classes can be harder to navigate |
| Command | Effects collected in an `Outcome` | Stores actions now and executes them later | Decide how failures and partial outcomes are handled |
| State | Screen, battle turn, inventory mode | Input behaviour depends on current phase | Keep transitions explicit and testable |
| Callback | `Runnable onWin`, `Runnable onClose` | Sends completion back to the caller | Avoid callbacks that capture stale state |
| Facade | `Player.equipWeapon`, `Battle` | Hides multi-step bookkeeping | Do not let a facade become a “god object” |
| Polymorphism | `Combatant`, `Item` hierarchy | Lets shared code work with different concrete types | Keep `instanceof` branches limited to true presentation differences |
| Dependency injection | Screen and battle constructors | Makes collaborators replaceable in tests | Constructor argument lists can become unwieldy |
| Data-driven design | Tiled event properties and catalogs | Content can change without rewriting control flow | Validate map properties early |
| Game loop | libGDX `render(delta)` | Repeatedly updates and draws the active screen | Avoid expensive work or resource creation every frame |

## 3. Creational patterns: making the right objects

### 3.1 Static factory methods

The note describes `All_Items` as a non-instantiable utility class with one method per item. Each call should return a **new object**. This matters because two identical-looking drops must still be separate objects in the inventory.

```java
public final class All_Items {
    private All_Items() { }

    public static Item woodenClub() {
        return new Weapon(/* name, stats, etc. */);
    }

    public static Item ironSword() {
        return new Weapon(/* name, stats, etc. */);
    }
}
```

Object-identity sketch:

```mermaid
sequenceDiagram
    participant Bag as Inventory
    participant Catalog as All_Items
    Bag->>Catalog: woodenClub()
    Catalog-->>Bag: Weapon instance A
    Bag->>Catalog: woodenClub()
    Catalog-->>Bag: Weapon instance B
    Note over Bag: A and B have the same item type,<br/>but are different objects
```

A useful test is `assertNotSame(first, second)`. If items later gain durability, enchantments, or unique names, fresh instances prevent one drop from unintentionally changing another.

### 3.2 Factory objects and battle definitions

`ItemMaker` and `EnemyMaker` represent creation as a small interface. `BattleDefinition` stores makers and calls them when a fight begins.

```mermaid
classDiagram
    class ItemMaker {
      <<interface>>
      +create() Item
    }
    class EnemyMaker {
      <<interface>>
      +create() Enemy
    }
    class BattleDefinition {
      -List~EnemyMaker~ enemyMakers
      -ItemMaker rewardMaker
      +createEnemies() List~Enemy~
      +createItemReward() Item
    }
    BattleDefinition --> EnemyMaker : stores
    BattleDefinition --> ItemMaker : stores
```

Illustrative Java 8 usage:

```java
ItemMaker rewardMaker = All_Items::chainmail;
EnemyMaker enemyMaker = maker(Goblin::applyStats);
```

**Lifecycle distinction:** enemies are created for the encounter, so a rematch gets new enemy objects. The reward is created once and then shared between the fight screen (which displays it) and the game screen (which awards it). Avoid creating two reward instances independently if the UI and inventory are meant to refer to the same object.

### 3.3 Registry

A registry maps stable identifiers to definitions. In the supplied design, `All_Events` and `All_Battles` populate maps through `register()` and reject duplicate ids and unknown lookups.

```mermaid
flowchart LR
    T["Tiled property<br/>battle = crypt_guard"] --> R["All_Battles.get(id)"]
    R -->|Known ID| D["BattleDefinition"]
    D --> M["EnemyMaker + ItemMaker"]
    R -->|Unknown ID| X["Throw exception"]
```

This “fail fast” behaviour is valuable: a typo is found when content is loaded or used, rather than becoming a silent no-op in gameplay.

A simplified registry shape:

```java
Map<String, BattleDefinition> battles = new HashMap<>();

void register(String id, BattleDefinition definition) {
    if (battles.containsKey(id)) {
        throw new IllegalArgumentException("Duplicate battle id: " + id);
    }
    battles.put(id, definition);
}

BattleDefinition get(String id) {
    BattleDefinition result = battles.get(id);
    if (result == null) {
        throw new IllegalArgumentException("Unknown battle id: " + id);
    }
    return result;
}
```

## 4. Structural patterns: connecting the pieces

### 4.1 Adapter

`Goblin.applyStats(Enemy)` configures an already-created enemy. The battle catalog needs an `EnemyMaker`, which creates one. The adapter bridges those two shapes.

```mermaid
flowchart LR
    A["Goblin.applyStats(Enemy)"] -->|adapted by| B["maker(Goblin::applyStats)"]
    B --> C["EnemyMaker.create()"]
    C --> D["new Enemy"]
    D --> E["apply goblin stats"]
    E --> F["configured Enemy"]
```

The adapter should do only the translation: instantiate an enemy, apply the chosen configuration, and return it. This keeps monster definitions concise.

### 4.2 Facade

`Player.equipWeapon(weapon)` hides inventory and equipment bookkeeping. `Battle` similarly offers screen-friendly operations such as `playerAttack`, `playerSkill`, `enemyAct`, and `isOver`.

```mermaid
sequenceDiagram
    participant UI as InventoryScreen
    participant P as Player facade
    participant I as Inventory
    participant Slot as Weapon slot
    UI->>P: equipWeapon(newWeapon)
    P->>I: check/remove new weapon
    P->>I: return previous weapon
    P->>Slot: assign new weapon
    P-->>UI: operation complete
```

Without the facade, the screen would need to know every bookkeeping step and could accidentally skip one.

### 4.3 Polymorphism and derived stats

`Player` and `Enemy` implement `Combatant`, so battle code can operate on either through a common contract. Likewise, `Inventory` stores objects as `Item`, while subclasses represent weapons, armour, shields, potions, keys, ropes, and torches.

```mermaid
classDiagram
    class Combatant {
      <<interface>>
      +attack()
      +takeDamage()
    }
    class Player
    class Enemy
    Combatant <|.. Player
    Combatant <|.. Enemy

    class Item {
      <<abstract>>
      +getName() String
      +use()
    }
    class Weapon
    class Armor
    class Shield
    class Potion
    class Key
    class Rope
    class Torch
    Item <|-- Weapon
    Item <|-- Armor
    Item <|-- Shield
    Item <|-- Potion
    Item <|-- Key
    Item <|-- Rope
    Item <|-- Torch
```

The note also describes derived stats: `getAttack()` and `getDefense()` calculate base stats plus equipment bonuses. Equipment should not overwrite the base stat, or unequipping can fail to restore the original value.

```text
attack  = baseAttack  + equippedWeapon.attackBonus
defense = baseDefense + equippedArmor.defenseBonus
```

## 5. Behavioural patterns: changing what happens

### 5.1 Strategy and Command

`Effect` and `Requirement` package behaviour into objects. A choice can carry an effect (what happens if selected) and a requirement (whether it is available) without forcing the event screen to contain every rule.

```mermaid
classDiagram
    class Effect {
      <<interface>>
      +apply(Player) String
    }
    class GainGold
    class GainHealth
    class LoseHealth
    class GainMagick
    class GainInitiative
    class GainDefense
    class GainStrength
    Effect <|.. GainGold
    Effect <|.. GainHealth
    Effect <|.. LoseHealth
    Effect <|.. GainMagick
    Effect <|.. GainInitiative
    Effect <|.. GainDefense
    Effect <|.. GainStrength

    class Requirement {
      <<interface>>
      +playerTest(Player) boolean
      +itemTest(Item) boolean
    }
    class IsClass
    class HasItem
    Requirement <|.. IsClass
    Requirement <|.. HasItem
```

**Strategy angle:** different objects implement different rules behind the same interface.  
**Command angle:** an effect can be created when the catalog loads and executed later when the player chooses an option. An `Outcome` is a sequence of effects.

```mermaid
sequenceDiagram
    participant C as Choice
    participant O as Outcome
    participant E1 as GainGold
    participant E2 as GainHealth
    C->>O: selected
    O->>E1: apply(player)
    E1-->>O: "You gain gold"
    O->>E2: apply(player)
    E2-->>O: "You recover health"
    O-->>C: result messages
```

### 5.2 State

The same general idea appears in three places:

- **Screens:** the active libGDX screen receives input and draws.
- **Battle turns:** player actions are legal on the player turn; enemy actions are legal on enemy turns; a finished battle stops accepting turns.
- **Inventory mode:** a state enum changes what a key means (for example, normal navigation versus equip/use/drop mode).

```mermaid
stateDiagram-v2
    [*] --> PlayerTurn
    PlayerTurn --> EnemyTurn: player action resolves
    EnemyTurn --> PlayerTurn: enemies finish acting
    PlayerTurn --> Won: all enemies defeated
    EnemyTurn --> Won: final enemy defeated
    PlayerTurn --> Lost: player defeated
    EnemyTurn --> Lost: player defeated
    Won --> [*]
    Lost --> [*]
```

Treat this as a conceptual battle state chart; the exact transitions should be checked against the implementation. Explicit state transitions are easier to test than scattered boolean checks.

### 5.3 Callback

`FightScreen` receives `Runnable onWin`; `EventScreen` receives `Runnable onClose`. The caller supplies the follow-up behaviour. The screen reports that it is done without needing to know the wider progression rules.

```mermaid
sequenceDiagram
    participant G as GameScreen
    participant F as FightScreen
    G->>F: construct(..., onWin)
    F->>F: battle ends in victory
    F->>G: onWin.run()
    G->>G: award gold/item and record progress
```

This is a lightweight callback pattern, similar in spirit to Observer, but it is not a full multi-subscriber event system.

## 6. Architecture and data-driven maps

```mermaid
flowchart TB
    subgraph Presentation["libGDX presentation"]
      GS[GameScreen]
      FS[FightScreen]
      ES[EventScreen]
      IS[InventoryScreen]
    end
    subgraph Rules["Plain Java rules layer"]
      P[Player]
      I[Inventory]
      B[Battle]
      EV[Event / Choice / Outcome]
      C[Combatant / Item / Skill]
    end
    subgraph Content["Content definitions"]
      T[Tiled map properties]
      R[All_Events / All_Battles]
      F[ItemMaker / EnemyMaker]
    end

    GS <--> FS
    GS <--> ES
    GS <--> IS
    FS --> B
    ES --> EV
    IS --> P
    B --> P
    B --> C
    T --> R
    R --> F
    F --> B
```

The project note says the Tiled `events` layer contains rectangles with a `type` such as `battle`, `random`, or `exit`, plus properties such as `battle`, `random`, `map`, and `spawn`. The game reads those properties and resolves ids through the relevant catalog.

This is **data-driven design**: map and catalog data select behaviours already implemented in code. It does not mean arbitrary new mechanics can be created from map data alone; genuinely new mechanics still need code support.

### Screen loop and safe switching

Each screen's `render(delta)` performs the per-frame work. The note describes deferring a screen switch with a `leaving` flag until the end of the frame, so a screen's resources are not disposed while it is still drawing.

```mermaid
flowchart LR
    A["render(delta)"] --> B["Clear frame"]
    B --> C["Update state"]
    C --> D["Draw current screen"]
    D --> E{"Leaving requested?"}
    E -- "No" --> F["Wait for next frame"]
    E -- "Yes" --> G["Switch screen after drawing"]
    G --> F
```

## 7. Testing patterns

The project note identifies these practices:

1. **Arrange–Act–Assert:** build test data, perform one action, assert the result.
2. **Test data builders:** helpers such as `player(...)` and `enemy(...)` keep tests readable.
3. **Hand-made test doubles:** interfaces such as `Effect` and `Requirement` allow small test implementations without a mocking library.
4. **Coverage gate:** JaCoCo checks line coverage in logic packages, with a stated threshold of 80%; the note reports a prior result of 87%.
5. **Build repeatability:** Gradle, a multi-stage Docker build, and GitHub Actions standardize build/test/release steps.

Example test shape:

```java
@Test
void factoryReturnsDistinctItems() {
    Item first = All_Items.woodenClub();
    Item second = All_Items.woodenClub();

    assertNotSame(first, second);
}
```

Coverage is a signal, not proof of correctness. Prefer tests of important behaviour and edge cases over chasing the percentage alone.

## 8. Improvement opportunities called out in the original note

These are reported by the supplied document, not independently verified against source code:

1. **Item-gated choices may not lock correctly.** `HasItem` reportedly overrides `itemTest`, while `Choice.isAvailable` calls `playerTest`. Check that availability tests the player's bag and equipment slots. Add tests for item present, item absent, and item equipped.
2. **`Battle.playerSkill` switches on `skillType`.** Consider moving skill-specific behaviour into a skill strategy so adding a skill does not require editing `Battle`.
3. **Null requirement.** Replace “no requirement” represented by `null` with a shared `Requirement.NONE` implementation (Null Object pattern), if it simplifies call sites.
4. **Global static catalogs.** Fine for a small fixed game, but an injectable catalog makes custom content and isolated tests easier.
5. **Naming conventions.** Names such as `skill`, `allSkills`, `hasItem`, `PlayersetStats`, and `EnemysetStats` could be made more conventional (`Skill`, `AllSkills`, `HasItem`, `setStats`) to improve readability and IDE/Javadoc support.

## 9. A practical decision guide

- Need a **new object every time**? Use a factory method or maker.
- Need to **find content by id**? Use a registry with duplicate/unknown-id checks.
- Need to **swap a rule or effect**? Use Strategy/Command-style interfaces.
- Need to **hide multi-step bookkeeping**? Add a facade method.
- Need input to depend on **the current phase**? Make the state and transitions explicit.
- Need screens to return a result without owning progression logic? Use a callback.
- Need content designers to configure existing mechanics? Put the configuration in data and validate it.

## 10. Visual companion

A generated overview poster accompanies this guide. Treat the poster as a high-level visual summary; use the Mermaid diagrams above as the more precise, editable schemas.
