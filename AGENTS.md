# Agent instructions

Boulder Dash game in Java, using JavaFX. The rules, mechanics and architecture are described in
[docs/design/overview.md](docs/design/overview.md).

## Requirements

- JDK 21. The Gradle toolchain in `build.gradle` asks for exactly this version.
- No Gradle installation: use the wrapper, `gradlew.bat` on Windows and `./gradlew` elsewhere.
- JavaFX 21 is downloaded by Gradle. Later JavaFX versions than 23 need a newer JDK than 21.

## Run

- Start the game: `./gradlew run`. It opens windows and plays music.
- Create a runnable distribution: `./gradlew installDist`, then start the script in
  `build/install/Boulder Dash/bin`.
- Create an application with its own Java runtime: `./gradlew packageApp`. The result is in `build/package` and only
  runs on the platform it was built on. `./gradlew packageZip` also creates a zip file of it in `build/distributions`.
- Saved levels go to `~/.boulderdash/levels`. To use another folder with the distribution, set
  `JAVA_OPTS=-Dboulderdash.levels.dir=<folder>`. With the application, use `JAVA_TOOL_OPTIONS` instead.

## Test

- Compile and run all tests: `./gradlew build`
- Run the tests only: `./gradlew test`
- Run one test class: `./gradlew test --tests '*LevelStoreTest'`
- The report is in `build/reports/tests/test/index.html`.
- Measure the test coverage: `./gradlew jacocoTestReport`. It runs the tests first. The report is in
  `build/reports/jacoco/test/html/index.html`, the numbers per class are in
  `build/reports/jacoco/test/jacocoTestReport.csv`.

Tests use JUnit 6, are in `src/test/java` and run without a started JavaFX application, so they cannot create
windows. They must not play sound, and they must not write to the real level folder: use a temporary
directory.

The tests run on the class path and do not check `module-info.java`. After a change of the dependencies or of the
module, or when using a new part of the JDK, also create the application with `./gradlew packageApp`, start it and play a
level. Its runtime lacks modules that Java only looks up at run time, which `./gradlew run` does not show.

## Documentation

- Markdown documentation does not contain tables. Use lists instead.
- Keep `docs/design/overview.md` up to date when rules, mechanics or architecture change.
- Keep the user manual in `docs/manual` up to date when rules, controls or windows change. It is written for players.
- After a change of the manual, run `python docs/manual/build.py` and commit the result in
  `src/main/resources/manual` too. Do not edit the result by hand. This needs Python with `sphinx` and `myst-parser`;
  the Gradle build does not.
