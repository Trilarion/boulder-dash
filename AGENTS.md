# Agent instructions

Boulder Dash game in Java, using Swing. The rules, mechanics and architecture are described in
[docs/overview.md](docs/overview.md).

## Requirements

- JDK 21. The Gradle toolchain in `build.gradle` asks for exactly this version.
- No Gradle installation: use the wrapper, `gradlew.bat` on Windows and `./gradlew` elsewhere.
- The JLayer MP3 library is included as `libs/jl1.0.1.jar`.

## Run

- Start the game: `./gradlew run`. It opens windows and plays music.
- Create a runnable distribution: `./gradlew installDist`, then start the script in
  `build/install/Boulder Dash/bin`.
- Create a jar that includes JLayer: `./gradlew jar`, then `java -jar "build/libs/Boulder Dash-1.0.jar"`.
- Saved levels go to `~/.boulderdash/levels`. To use another folder with the distribution, set
  `JAVA_OPTS=-Dboulderdash.levels.dir=<folder>`.

## Test

- Compile and run all tests: `./gradlew build`
- Run the tests only: `./gradlew test`
- Run one test class: `./gradlew test --tests '*LevelStoreTest'`
- The report is in `build/reports/tests/test/index.html`.

Tests use JUnit 6, are in `src/test/java` and run headless, so they cannot create windows. They must not
play sound, and they must not write to the real level folder: use a temporary directory.

## Documentation

- Markdown documentation does not contain tables. Use lists instead.
- Keep `docs/overview.md` up to date when rules, mechanics or architecture change.
