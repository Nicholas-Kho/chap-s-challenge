# Rendering Module - Manual Testing Record

This document records the manual testing performed for the Renderer module.
Each tested commit includes: commit ID, functionality tested, testing method, outcome, and related issue(s).

---

## Rendering and Display Layer

| Commit ID | Functionality                                          | Testing Method                                  | Outcome                                            | Issues(s)   |
|-----------|--------------------------------------------------------|-------------------------------------------------|----------------------------------------------------|-------------|
| ae54dffb  | Added tile frame panel                                 | Opened JFrame and verified tiles render in grid | Tiles displayed; base rendering works              | Opened #24  |
| f9c823d5  | Added tile demo frame for tile panel                   | Ran frame and checked layout consistency        | Grid layout consistent                             | Updated #24 |
| b4c7a281  | Implemented tiles to dummy frame and panel             | Visual inspection                               | Tiles render correctly and align in grid           | None        |
| ec18d75c  | Implement dummy maze onto panel                        | Launched window; verified all tiles visible     | Maze loads and displays correctly                  | Closed #24  |
| 7e990130  | Added dummy maze test frame                            | Viewed test maze                                | Maze appears correctly                             | None        |
| 7cb11088  | Added custom tile image icons                          | Visual inspection of walls, keys, doors         | Correct icons shown                                | Opened #29  |
| 3dfe79ea  | Implement custom tile icons to renderer panel          | Checked icon scaling                            | Icons visible; minor scaling issue                 | Updated #29 |
| 287d11d2  | Fixed icon spacing/resizing issue                      | Resized window                                  | Tiles align and scale correctly                    | Closed #29  |
| af51cb4f  | Refactored tile icons into separate class              | Visual verification                             | Rendering unaffected                               | None        |
| cf5978bc  | Implemented Chap into renderer                         | Observed player rendering                       | Chap visible and positioned correctly              | Updated #29 |
| e8edf459  | Chap now moves on maze board                           | Keyboard input test                             | Chap moves smoothly; maze refreshes                | Updated #29 |
| 80efc1c7  | Implemented focus area for Chap                        | Moved Chap across maze                          | Viewport tracks Chap correctly                     | Updated #29 |
| 78120acf  | Adjusted focus area and Chap position                  | Observed alignment                              | Alignment fixed                                    | Closed #29  |
| 1194be66  | Fixed Chap direction bug                               | Movement test                                   | Facing direction updates correctly                 | None        |
| f4514262  | Implemented small display for info message             | Triggered info messages                         | Info messages display correctly at near bottom     | Opened #27  |
| f18473ea  | Implemented spider actor to renderer panel             | Observed spider movement in game                | Spider renders and animates correctly              | Updated #27 |
| 398e1a20  | Implemented 2-frame spider animation in renderer panel | Observed spider movement in-game                | Spider animation cycles smoothly between frames    | Opened #37  |
| ff980389  | Added 2-frame animation to Chap                        | Moved Chap across maze                          | Chap animation smooth and consistent with movement | Opened #26  |
| 4b3b4929  | Added lava and teleport icons                          | Visual inspection of tiles in maze              | Icons display correctly with proper scaling        | Closed #26  |


---

## Sound System Integration

| Commit ID | Functionality                                                    | Testing Method                  | Outcome                                                   | Issues(s)   |
|-----------|------------------------------------------------------------------|---------------------------------|-----------------------------------------------------------|-------------|
| 17984e83  | Added sound effects class                                        | Played test sound               | WAV playback works                                        | Opened #30  |
| e6ecd488  | Added sound files for actions                                    | Loaded sound assets             | Sound files recognized                                    | None        |
| e64ad22f  | Integrated sound effects into renderer panel                     | Triggered move/pickup sounds    | Sounds play correctly                                     | Updated #30 |
| 4622477b  | Implemented all sounds to renderer panel                         | Verified all event-based sounds | All sounds functional                                     | Closed #30  |
| 90bf2f90  | Moved sound detector to separate class                           | Regression test                 | Functionality intact                                      | None        |
| 332759ac  | Added sound effects for lava and teleport tiles and spider actor | Triggered each sound in-game    | Sounds play once per interaction; volume and time correct | Updated #37 |
| cdce53bd  | Implemented sounds for lava and teleport tiles and spider actor  | Verified in-game behaviour      | Sounds integrated correctly; no repeated playback         | Closed #37  |

---

## Music and Ambient Sound

| Commit ID | Functionality                               | Testing Method                    | Outcome                                                | Issues(s)   |
|-----------|---------------------------------------------|-----------------------------------|--------------------------------------------------------|-------------|
| 06c26ee7  | Created Music Manager                       | Tested play/stop methods          | Music starts and stops correctly                       | Opened #36  |
| f6ce6970  | Added start/stop methods                    | In-game test                      | Start/stop works in-game                               | Updated #36 |
| eda0ef89  | Integrated MusicManager into renderer panel | Ran game                          | Music starts at level load and stops on exit           | Updated #36 |
| 35928be8  | Replaced test music with in-game track      | In-game observation               | Correct track plays                                    | None        |
| 3642d748  | Unified music playback                      | Checked loop stability            | Music loop stable; no overlap                          | Closed #36  |
| 6cbace9d  | Fixed bug where music stops when unpaused   | Paused and unpaused game repeatly | Music resumes correctly after unpause; no interruption | Closed #27  |


---

## Animation Layer

| Commit ID | Functionality | Testing Method | Outcome | Issues(s) |
|------------|---------------|----------------|----------|------------|
| 19947506 | Created Fade Animation class | Triggered fade manually | Fade works correctly | Opened #31 |
| d269ef83 | Added fade animation methods | Adjusted timing | Methods functional | None |
| 86589ce8 | Created Animation Manager class | Tested fade update via manager | Manager updates animation correctly | None |
| 526e5d0d | Implemented methods for Animation Manager | Observed manager behavior | Management stable | None |
| b37b6aeb | Integrated Animation Manager into renderer panel | Triggered fade in-game | Animation integrated successfully | None |
| 62410c54 | Fixed fade transparency issue | Observed fade visual | Transparency fixed | Updated #31 |
| 76cf649e | Smoothed fade animation | Final visual check | Fade animation smooth | Closed #31 |

---
