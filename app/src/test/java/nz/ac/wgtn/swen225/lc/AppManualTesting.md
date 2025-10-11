# App Module – Manual Testing Record

This document records manual testing conducted for the **App** module.
Each tested commit includes: commit ID, functionality tested, testing method, outcome, and related issue(s).

---

## Core Setup and Project Initialization

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
|------------|----------------|----------------|----------|-----------|
| a6de3d22 | Set up project with Gradle 8.14 | Built project via `gradle build` | Build succeeded with no dependency errors | None |
| cc03cb27 | Configure Jacoco coverage | Ran `gradle test jacocoTestReport` | Coverage report generated successfully | None |
| 13b57fe9 | Added required directory and package structure | Opened in IntelliJ, verified source/test paths | Structure conforms to `nz.ac.wgtn.swen225.lc.*` | None |
| fb2a6280 | Added level JSON files | Loaded JSON via GSON in test | Files correctly parsed and accessible | None |
| b4702c9b | Added team and contract docs | Checked repo structure | Files displayed correctly on GitLab | None |

---

## App Frame and Resource Management

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
|------------|----------------|----------------|----------|-----------|
| d70e419d | Set up image icon loader for JFrame | Opened window and verified icons | Icons loaded correctly | None |
| ec959910 | Updated `.gitignore` for IDEs | Added dummy `.idea` folder, tested commit exclusion | Ignored correctly | None |
| e74f3a53 | Implemented FontLoader | Loaded `.ttf` font from `/resources/fonts` | Font applied successfully to UI components | None |
| ddf81577 | Updated image loader to use URL instead of stream | Launched app and verified all images displayed | Resource loading stable and platform independent | None |

---

## App State Management

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
|------------|----------------|----------------|----------|-----------|
| 534d3faa | Create `State` interface | Verified compilation and mock state switching | Interface integrated cleanly | None |
| afe5b5c5 | Implemented simple state manager with lambdas | Manual switching between dummy states | State transitions functional | None |
| 6d93a083 | Overhauled App State Manager | Ran app and switched menus | Smooth transitions, reduced redundancy | None |
| af281ef2 | Created AppState Enum | Verified enum-based state selection | Cleaner and safer state management | None |
| 67f4e8ed | Created AppStateManager to clean up AppPanel | Ran app; checked transitions and disposal | No leaks; encapsulation improved | Closed #14 |

---

## User Interface (Main Menu, Buttons, Components)

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
|------------|----------------|----------------|----------|-----------|
| 9ad489b3 | Added lambda-based component drawer | Visual inspection of menu layout | Components render correctly with reduced code | None |
| 3df7db79 | Created DRY Button class | Click tests in GUI | Buttons functional and stylistically consistent | None |
| 6399242a | Added menu buttons | Verified hover/click states | Buttons respond correctly | None |
| cc344cbd | Refactored menu button class | Tested button callbacks and shortcuts | No regression in menu functionality | None |
| d0deb461 | Finalized main menu appearance | Launched main menu | UI polished and visually appealing | Closed #19 |
| a1a2c762 | Updated AppComponent for brevity | Ran full app | No rendering regression | None |
| de1ee3dc | Added background PNGs | Checked scaling across resolutions | Images scaled consistently | None |

---

## Keyboard Shortcuts and Controls

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
|------------|----------------|----------------|----------|-----------|
| 5c2d6081 | Created KeyStrokes class | Pressed mapped keys in window | Key bindings triggered correct actions | None |
| 528a2b15 | Implemented ESC resume from pause | Pressed ESC after pausing | Game resumes correctly | Closed #10 |
| 793daee7 | Implemented SPACE pause functionality | Pressed SPACE mid-game | Game pauses and timers stop | Closed #9 |
| 6b41a8da | Completed key bindings | Full keyboard input test | All key actions (Ctrl-X/S/R, Space, Esc, arrows) work | Closed #8, #9, #10 |

---

## Timer, Level Management, and Gameplay Integration

| Commit ID | Functionality | Testing Method | Outcome | Issue(s) |
