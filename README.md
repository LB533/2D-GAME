# Dungeon Crawler

A 2D turn-based dungeon game built with Java and libGDX. Pick a hero, explore the floors, fight monsters and make choices in events.

## Contents

- [Getting started](#getting-started)
- [How to play](#how-to-play)
- [Controls](#controls)
- [Troubleshooting](#troubleshooting)

## Getting started

Pick one of the three options.

| Option | Best if | You need |
|---|---|---|
| [1. Jar file](#option-1-jar-file) | You were sent a `.jar` | Java 17 or newer |
| [2. Project folder](#option-2-project-folder) | You have the project folder | Java 17 or newer (JDK) |
| [3. Docker](#option-3-docker-linux) | You are on Linux and prefer containers | Docker, an X11 desktop |

### Option 1: Jar file

1. Install Java 17 or newer (a JRE is enough). Check with:

   ```bash
   java -version
   ```

2. Open a terminal in the folder containing the jar and run:

   ```bash
   java -jar dungeon-crawler.jar
   ```

   Use the real file name of your jar. On most systems, double-clicking the jar also works.

The jar already contains the game and everything it needs. Nothing else has to be installed.

### Option 2: Project folder

1. Install a JDK, version 17 or newer, and check with `java -version`.
2. Open a terminal in the project folder and run:

   ```bash
   # Linux / macOS
   ./gradlew lwjgl3:run

   # Windows
   gradlew.bat lwjgl3:run
   ```

The first start downloads the libraries, so it takes a minute. After that it starts in a few seconds.

To build a jar you can pass on to someone else:

```bash
./gradlew lwjgl3:dist
```

The jar is created in `lwjgl3/build/libs/`.

### Option 3: Docker (Linux)

The game opens a normal window on your desktop through the X11 display. This works on Linux with X11 and on Windows with WSLg. It does **not** work with Docker Desktop on Windows or macOS; use Option 1 or 2 there.

1. Install Docker with the Compose plugin.
2. Open a terminal in the project folder and run:

   ```bash
   xhost +local:docker
   docker context use default
   docker compose up --build
   ```

The first build takes a few minutes. It also runs the game's unit tests and stops if one fails.

Next times, start it with `docker compose up`. Press `Ctrl+C` in the terminal to quit.

## How to play

- **Pick a class:**
  - Tank: tough
  - Mage: fireballs
  - Thief: fast, good with chests and traps
  - Priest: heals
  - Assassin: hits hard
- **Explore:** walk around the floor. Stepping on a marked spot starts a fight, starts an event or takes you to the next floor.
- **Fight:** choose to attack or use a skill, then pick a target. Skills cost Magick.
- **Events:** choose an option. Some options are greyed out because you lack the class or item they need.
- **Bag:** wear weapons, armor and shields, and drink potions.
- **Game over:** if your health reaches 0, the game is over.

## Controls

| Where | Keys |
|---|---|
| Map | Arrow keys to move, `I` opens the bag |
| Fight | Choose from the menu, then pick a target |
| Event | `UP`/`DOWN` or `W`/`S` to select, `ENTER` or `SPACE` to confirm |
| Bag | `I` or `ESC` to close |

## Troubleshooting

| Problem | What to do |
|---|---|
| `java` is not recognized | Install Java 17 or newer and open a new terminal |
| `Unsupported class file major version` | Your Java is too old; install Java 17 or newer |
| Black window or an OpenGL error | Update your graphics driver. In Docker, start the game with Option 1 or 2 instead |
| Docker: `cannot open display` | Run `xhost +local:docker` again and check that `echo $DISPLAY` is not empty |
| Docker: `mounts denied` | Docker Desktop on Windows or macOS cannot show the window; use Option 1 or 2 |
| Docker: `no such file or directory: /dev/dri` | Your machine has no graphics device for Docker; use Option 1 or 2 |
