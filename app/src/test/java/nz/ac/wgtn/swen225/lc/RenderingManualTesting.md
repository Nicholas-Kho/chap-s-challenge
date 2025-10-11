# App Module - Manual Testing Record

This document records the manual testing performed for the **App** module.
Each tested commit includes: commit ID, functionality tested, testing method, outcome, and related issue(s).

---

## UI: Main Menu, Buttons & Visuals

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| 77571d8a  | Create App JPanel to host menu                   | Launched app; inspected main panel layout       | Main menu panel renders and occupies window correctly  | Opened #49  |
| 3df7db79  | Create DRY button class                          | Clicked each menu button                        | Buttons respond; code reduced duplication              | None        |
| 6399242a  | Add menu buttons (Start, Help, Exit)             | Clicked Start/Help/Exit                         | Buttons trigger expected state transitions             | None        |
| cc344cbd  | Refactor menu button class                       | Visual / interaction test                       | Callbacks intact; shorter button code                  | None        |
| d0deb461  | Finalize main menu appearance                    | Launched main menu and compared to spec         | Appearance matches spec; assets load                   | Closed #19  |
| de1ee3dc  | Add backgrounds for menus                        | Resize window across resolutions                | Backgrounds scale; no distortion                       | None        |
| a1a2c762  | Update AppComponent to simplify components       | Full app run-through                            | No rendering regressions after refactor                | None        |
| 526ca065  | Paint title with custom JComponent               | Opened menu and inspected title rendering       | Title draws correctly on various resolutions           | None        |
| e74f3a53  | Implement FontLoader                             | Load custom font in menus and dialogs           | Fonts applied; UI text readable and consistent         | None        |
| d70e419d  | Add Image Icon loader                             | Opened help/about and menus with icons          | Icons loaded correctly; no resource leak               | None        |

---

## State Management & Navigation

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| 534d3faa  | Create `State` interface                         | Compile & mock state implementations            | Interface compiles and integrates cleanly              | None        |
| afe5b5c5  | Add simple app state manager (lambda-based)      | Switch between dummy states                     | State transitions functional; no UI flicker            | None        |
| 6d93a083  | Overhaul App State manager                       | Launch app and navigate menus/levels            | Transitions smooth; lifecycle handling improved        | Closed #49  |
| af281ef2  | Create `AppState` enum                            | Iterate through states                          | Enum-based state management works as intended          | None        |
| 67f4e8ed  | Integrate AppStateManager with AppPanel          | Enter/exit states repeatedly                    | Proper disposal and recreation of state panels         | Closed #14  |
| d7daffde  | Add GameState object for fuzz-testing            | Run random state sequences                      | GameState holds consistent values for fuzzing tests    | None        |

---

## Input, Key Bindings & Controls

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| 5c2d6081  | Create KeyStrokes class                          | Press arrow keys, space, esc, ctrl shortcuts    | Mappings register and dispatch correctly               | None        |
| 1f7df3f5  | Implement MVC-style controller (key handling)    | Play a level and use arrow keys                 | Controller forwards key events correctly               | None        |
| 6b41a8da  | Add all keymaps (defaults & remaps)              | Verify default and remapped keys                | Key remaps persist and function                        | None        |
| e932d4ae  | Add keybind method; ensure single key handling   | Rapid multiple key presses                      | Only one movement processed at a time; no double moves | None        |
| 793daee7  | Implement working pause state                    | Press SPACE to pause mid-level                  | Game pauses; timers stop; overlay displayed            | Closed #9   |
| 528a2b15  | Implement ESC to resume                          | Press ESC after pausing                         | Game resumes; timers resume correctly                  | Closed #10  |
| 1c9696fa  | Finish key remaps UI                              | Open key remap dialog and assign keys           | Remaps save and active immediately                     | None        |
| 50090077  | Vertically center key viewer                     | Open key viewer; inspect layout                 | Key viewer centered; shows current mappings            | None        |

---

## Timer, Level Controls & Gameplay

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| c68c5428  | Create countdown timer (AppTimer)                 | Start a level and observe timer                 | Timer decrements each second accurately                | Closed #14  |
| d2446e04  | Integrate timer into AppState                     | Let timer reach 0 during gameplay               | Level times out and triggers fail screen               | Closed #14  |
| 7f704582  | Implement level switching (Ctrl+1 / Ctrl+2)      | Press Ctrl+1 and Ctrl+2                         | Levels load correctly and reset gameplay variables     | Closed #11, #12 |
| 9c073a72  | Finish game screen triggered by exit tile        | Move actor to exit tile                         | Finish screen displays and returns to main menu        | None        |
| 1b6e783b  | Add fail screen on timeout                       | Wait for timer to expire                        | Fail screen shows and offers replay options            | None        |
| 93fb695a  | Begin Level 2                                    | Start level 2 and verify tiles/actors           | Level 2 assets load and actor behaviors present        | Closed #12  |

---

## Save / Load / Persistence

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| 17456e02  | Implement save/load from App (Ctrl+S / Ctrl+R)   | Save mid-level and reload                        | Game state restored correctly on load                  | Closed #2, #3 |
| 30cfc73a  | Refactor: Save games from app                     | Run save-load cycle across sessions              | Persistency stable after refactor                      | None        |
| 326303f6  | Modify persistency for domain refactor           | Save / load tests after domain changes           | Persistency works with updated domain structures       | None        |
| 9cec90a9  | Delete obsolete save files                        | Attempt to load removed/old saves                | App ignores old formats gracefully                     | None        |
| 0fcd6006  | Fix file-write human error                        | Simulate bad disk write                          | App reports error and recovers without crash           | None        |

---

## Recorder, Replay & Playback

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| 2014d1f4  | Implement game recorder                          | Record a short gameplay session                 | Replay contains player inputs & events                 | None        |
| c8c8b66f  | Recorder runs                                    | Record + play back                              | Recorder persists and plays back correctly             | None        |
| 305a273f  | Fix recorder UI and label placement              | Start recording and inspect UI label            | Recording label shown and positioned correctly         | None        |
| 560c4908  | Move replay tick label in-bounds                 | Open replay UI and inspect tick label position  | Tick label positioned within bounds                    | None        |
| 71080a7b  | Prev/Next frame working on replay                | Step through replay via prev/next               | Frame stepping works reliably                          | None        |
| 40d5017d  | Fix: Record games successfully                   | Full record/replay roundtrip                    | Replay matches original session                        | None        |
| 906dbcde  | Fix: Recording (movement fixes)                  | Record movement-heavy session                   | Movements recorded without dropped frames              | None        |
| 1d021c09  | Fix: Record games successfully (stable)          | Stress test long replay                          | No desync or crashes after long sessions               | None        |

---

## Gameplay, Collisions & Actor Behavior

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| e574a7e0  | Fix movement bug                                 | Move Chap around obstacles                      | Movement corrected; no ghosting through walls          | None        |
| f5053229  | Re-enable collisions                             | Attempt actor-walls and actor-actor collisions  | Collisions handled correctly                           | None        |
| 62d7d969  | Fix double moving on instant tick move           | Rapid tick and keypress simulation              | Double movement bug resolved                           | None        |
| 7038661c  | Refactor: Fix logical bugs when refactoring      | Run unit scenarios for collisions               | Logic stable after refactor                            | None        |
| e85cf554  | Merge key press bug fix                          | Play long input sequences                       | No input loss; Chap responds consistently              | None        |

---

## UI Features & Inventory

| Commit ID | Functionality                                    | Testing Method                                  | Outcome                                                | Issues(s)   |
|-----------|--------------------------------------------------|-------------------------------------------------|--------------------------------------------------------|-------------|
| a7ae31bd  | Add treasures inventory                          | Pick up treasures and inspect inventory UI     | Inventory increments and persists                      | None        |
| 3c4ca36b  | Fix: Treasures update correctly                  | Collect multiple treasures                      | Treasure counters update immediately                   | None        |
| 6d64a0a6  | Read only key show-er                             | Acquire keys and inspect key viewer             | Key viewer displays collected keys                     | None        |
| 0ccb82f8  | Add key remaps                                    | Remap keys and try gameplay                     | Remapped keys acted upon correctly                     | None        |
| 50090077  | Vertically center key viewer                      | Open key viewer and check position              | Viewer centered; UI aesthetics improved                | None        |

---
