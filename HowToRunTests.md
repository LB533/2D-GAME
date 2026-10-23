# How to run the tests

The game's rules (battle, player, inventory, events, catalogs) are covered by JUnit 5 tests. They need no window and no graphics, so they run on any machine with a JDK.

**You need:** JDK 17 or newer. Gradle is included through the wrapper (`./gradlew`; on Windows use `gradlew.bat`).

Tests live in `core/src/test/java/io/github/game2d/dungeoncrawler/`.

## Quick commands

| Goal | Command |
|---|---|
| Run all tests | `./gradlew core:test` |
| Run all tests and build the coverage report | `./gradlew core:test core:jacocoTestReport` |
| Run everything the build checks (tests + 80% coverage gate) | `./gradlew check` |
| Force a re-run when nothing changed | `./gradlew core:test --rerun-tasks` |
| Show each test as it runs | `./gradlew core:test -i` |

Gradle skips a task whose inputs did not change, so a second `core:test` prints `UP-TO-DATE` and runs nothing. Use `--rerun-tasks` (or `cleanTest`) to run again:

```bash
./gradlew core:cleanTest core:test
```

## Run only some tests

```bash
# one class
./gradlew core:test --tests "io.github.game2d.dungeoncrawler.BattleTest"

# one method
./gradlew core:test --tests "io.github.game2d.dungeoncrawler.BattleTest.someTestName"

# several classes with a wildcard
./gradlew core:test --tests "*Player*"
```

| Test class | Covers |
|---|---|
| `BattleTest` | Turn order, damage, skills, enemy phase, win and loss |
| `PlayerTest`, `PlayerEquipmentTest` | Stats, equip and unequip, potions, derived stats |
| `InventoryTest` | Adding, removing and finding items |
| `BattleDefinitionTest` | Fresh enemies and rewards for each fight |
| `CatalogsTest` | `All_Items`, `All_Battles`, `hasItem` |
| `AllEventsTest` | Every event id loads, and its choices and outcomes work |
| `EventSystemTest` | Event, Choice, Outcome, Effect and Requirement |
| `ClassesAndEffectsTest` | The five classes and the stat effects |
| `SkillsEnemiesAndEventsTest` | Skills, enemy stats and event wiring |

## Read the results

After a run, open the HTML reports in a browser:

| Report | Path |
|---|---|
| Test results | `core/build/reports/tests/test/index.html` |
| Coverage | `core/build/reports/jacoco/test/html/index.html` |

In the coverage report, start with the `Line` column, which is the one the build checks. Click a package, then a class, to see the covered lines in green and the missed lines in red.

Raw XML results are in `core/build/test-results/test/`.

## The coverage gate

`./gradlew check` runs `jacocoTestCoverageVerification`, which **fails the build when line coverage on the logic packages is under 80%**. Screens and `Main` are excluded because they need a window. The last measured value was about 87%.

To run only the gate:

```bash
./gradlew core:test core:jacocoTestCoverageVerification
```

If it fails, open the coverage report, find the classes with the most red lines and add tests for them.

## Run the tests in Docker

The build stage of the `Dockerfile` runs `core:test`, so building the image runs the tests:

```bash
docker build --target build -t mygame-tests .
```

If a test fails, the build stops and prints the failure. No window or display is needed for this.

## Write a new test

1. Create `core/src/test/java/io/github/game2d/dungeoncrawler/MyThingTest.java` (the class name ends in `Test`).
2. Use JUnit 5:

   ```java
   package io.github.game2d.dungeoncrawler;

   import static org.junit.jupiter.api.Assertions.*;
   import org.junit.jupiter.api.Test;

   class MyThingTest {
       @Test
       void doesWhatItShould() {
           // arrange: build the objects
           // act: call one method
           // assert: check one result
           assertEquals(2, 1 + 1);
       }
   }
   ```
3. Run it: `./gradlew core:test --tests "*MyThingTest"`.

Tests must stay in `src/test/java`, not `src/main/java`, or JUnit is not on the classpath.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Cannot locate tasks that match 'core:jacocoTestReport'` | The JaCoCo plugin is missing in `core/build.gradle` (`apply plugin: 'jacoco'`) |
| `package org.junit.jupiter.api does not exist` | The test file is in `src/main/java`; move it to `src/test/java` |
| `cannot find symbol` in a test | The test calls a method that was renamed (for example `getBattleId()`); fix the name in the test or the class |
| `core:test UP-TO-DATE` and nothing runs | Nothing changed; use `--rerun-tasks` or `core:cleanTest` |
| `Javadoc` task fails with `reference not found` | Use `{@code ...}` instead of `{@link ...}` for classes in other packages |
| Tests fail only in Docker | Read the failure printed by `docker build`; run the same test locally with `--tests` |
