# Rendering Module - Manual Testing Record

This document records the manual testing performed for the Renderer module.
Each tested commit includes: commit ID, functionality tested, testing method, outcome, and related issue(s).

---

## Rendering and Display Layer

| Commit ID | Functionality | Testing Method | Outcome | Issues(s) |
|------------|---------------|----------------|----------|------------|
| ae54dffb | Added tile frame panel | Opened JFrame and verified tiles render in grid | Tiles displayed; base rendering works | Opened #24 |
| f9c823d5 | Added tile demo frame for tile panel | Ran frame and checked layout consistency | Grid layout consistent | Updated #24 |
| b4c7a281 | Implemented tiles to dummy frame and panel | Visual inspection | Tiles render correctly and align in grid | None |
| ec18d75c | Implement dummy maze onto panel | Launched window; verified all tiles visible | Maze loads and displays correctly | Closed #24 |
| 7e990130 | Added dummy maze test frame | Viewed test maze | Maze appears correctly | None |
| 7cb11088 | Added custom tile image icons | Visual inspection of walls, keys, doors | Correct icons shown | Opened #29 |
| 3dfe79ea | Implement custom tile icons to renderer panel | Checked icon scaling | Icons visible; minor scaling issue | Updated #29 |
| 287d11d2 | Fixed icon spacing/resizing issue | Resized window | Tiles align and scale correctly | Closed #29 |
| af51cb4f | Refactored tile icons into separate class | Visual verification | Rendering unaffected | None |
| cf5978bc | Implemented Chap into renderer | Observed player rendering | Chap visible and positioned correctly | Updated #29 |
| e8edf459 | Chap now moves on maze board | Keyboard input test | Chap moves smoothly; maze refreshes | Updated #29 |
| 80efc1c7 | Implemented focus area for Chap | Moved Chap across maze | Viewport tracks Chap correctly | Updated #29 |
| 78120acf | Adjusted focus area and Chap position | Observed alignment | Alignment fixed | Closed #29 |
| 1194be66 | Fixed Chap direction bug | Movement test | Facing direction updates correctly | None |

---

## Sound System Integration

| Commit ID | Functionality | Testing Method | Outcome | Issues(s) |
|------------|---------------|----------------|----------|------------|

---

## Music and Ambient Sound

| Commit ID | Functionality | Testing Method | Outcome | Issues(s) |
|------------|---------------|----------------|----------|------------|

---

## Animation Layer

| Commit ID | Functionality | Testing Method | Outcome | Issues(s) |
|------------|---------------|----------------|----------|------------|

---
