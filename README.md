# 🎃 Chip or Treat! - SWEN225 Project Team 16

> *A creative reimagining of Chip’s Challenge.*
> Explore mazes, collect pumpkins, solve puzzles, and reach the exit before time runs out!

---

## Description

**SWEN225 Challenge - Team 16**

In *Chip or Treat!*, your goal is to collect all the pumpkins scattered throughout each level.
The **red tile** marks the exit, but beware! It’s locked behind a **Spooky Face Door** that only opens once every pumpkin has been collected.

Find keys to unlock new rooms.
Avoid lava and spiders,they’ll send you straight back to the main menu!

---

## Documentation

- **UML Diagrams:** [`/docs/UML Diagrams`](./docs/UML%20Diagrams)
- **JavaDoc:** [`/docs/All Module JavaDoc/index.html`](./docs/All%20Module%20JavaDoc/index.html) (must be run)
- **Meeting notes:** `meetingnotes.md`

---

## Usage

Run the game from the main directory:
```bash
./gradlew run
```

Run tests:
```bash
./gradlew test
```

To unlock **Level 2**, first complete **Level 1**.

---

## Saves & Replays

- **Replays:**
  - Found under the **Extras** button.
  - Saved using a unique incrementing identifier.

> [!important] *Successful runs are automatically saved!*

- **Saves:**
  - Found under the **Load** button.
  - Automatically named with the current date and time.
  - `CTRL+S` saves only while playing.

---

## Controls

| Action | Keybind |
|:-------|:--------|
| Pause game | `SPACE` |
| Resume game | `ESC` |
| Save game | `CTRL + S` |
| Resume saved game | `CTRL + R` |
| Start Level 1 | `CTRL + 1` |
| Start Level 2 | `CTRL + 2` |
| Exit game without saving | `CTRL + X` |
| Return to main menu | `CTRL + H` |


> [!note] Save file can only be created while playing a level

---

## Tests

- Located in: `app/src/test`
- Generate coverage report:
  ```bash
  ./gradlew test
  ```
- View results: [`app/build/jacocoHtml/index.html`](app/build/jacocoHtml/index.html)

---

## Dependencies

![Dependency Graph](./Dependencies.png)

See the dependencies live on [gitlab pages](https://swen225-project-1272da.glp.ecs.vuw.ac.nz/) - Courtesy of Piper Inns Hall's home server lab

---

## Contributing

Please see our [**CONTRIBUTING.md**](CONTRIBUTING.md) for contribution guidelines.

1. **Clone the repository:**
   [swen225-project (Team16)](https://gitlab.ecs.vuw.ac.nz/course-work/swen225/2025/project1/team16/swen225-project)

2. **Open** the project in your preferred IDE or text editor.

---

## Authors & Acknowledgments

See [**team.md**](team.md) for full team details.
Team contract: [**Team_Contract.md**](Team_Contract.md)

**Developed by Team 16:**
- **Domain:** Daniel
- **App:** Piper
- **Renderer:** Laurie
- **Persistency:** Dave
- **Recorder:** Nick
- **Fuzz:** Anjola

> *Victoria University of Wellington - SWEN225, 2025*
