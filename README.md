# SWEN225 Project Team 16 Chip's Challenge

## Description

Chap's challenge TEAM16.

The red tile is the tile for completing the level. It will be blocked by a face door, which requires all pumpkins to be collected before unlocking. You must explore different rooms and obtain different keys to unlock more areas to collect all pumpkins.

Lava tiles and spiders will kill the player, resetting them back to the menu. This will not generate a replay, only successful level completions will be recorded.

To play level 2, complete level 1. Replays are automatically saved once you complete a level, and they can be accessed through the EXTRAs menu.

Dev Controls:
To directly play level 2, press `CTRL+H` + `CTRL+2`.

`CTRL+H` forces to the home menu.

UML Diagrams are located in `/docs/UML Diagrams`.

Java doc is located in `/docs/All Module JavaDoc/index.html`.

## Usage

To play, run `./gradlew run` in the main directory.

Replays are located in the Extras button. They are saved under a unique identifier that increments each time.

<!-- TODO -->

## Tests

Tests are located in `app/src/test`.

Coverage results can be seen in [index.html](app/build/jacocoHtml/index.html) after running
`./gradlew test`

Recorder coverage is at `87%` and domain coverage is at `97%`.

## Dependencies

![Dependency graph](./Dependencies.png)
![img.png](img.png))


1. **Clone the repository:** [swen225-project](https://gitlab.ecs.vuw.ac.nz/course-work/swen225/2025/project1/team16/swen225-project)

2. **Open the project in an editor of your choice**

### Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md)

## Authors and acknowledgment

See [team](team.md)

Team contract is located in: [team_contract](Team_Contract.md)
