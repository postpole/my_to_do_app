# Visual QA Report — Dayline vs. Figma

**Target Device:** Android 15 (API 35) Pixel 6 Emulator (`dayline_pixel_api35`, `1080 × 2400 px`, `arm64-v8a`)
**Figma Reference:** `MDvLQ54EBQHrLnUSU6IUTN` (`412 × 892 dp`, Dark-first editorial design system)

## Captured Emulator Screenshots

All screenshots are saved in [`screenshots/`](screenshots/):

| Screen | Figma Reference | Emulator Screenshot | Visual Match Assessment |
|---|---|---|---|
| Splash Screen (Native + Animated) | `15:145` / `15:212` | Native splash verified on cold start | Crisp `#151815` background with `#DDF0A7` circular check emblem transitioning cleanly to Home. |
| 23 / Tasks - Empty State | `12:875` | `screenshots/01_home_empty.png` | **Exact match**: `ALL CAUGHT UP` eyebrow, `Room to breathe.` 44sp Inter SemiBold, 240dp `#DDF0A7` circle with `0`, `Nothing on your list today.`, `#353D32` `+ Add a task` CTA, floating `#292E28` bottom nav bar with `#DDF0A7` Today pill. |
| 12 / Lists - All Lists | `12:667` | `screenshots/02_lists.png` | **Exact match**: `MAKE IT YOURS`, `My lists.`, 2×2 pastel cards (`01 Work` `#DDF0A7`, `02 Personal` `#F6D8C5`, `03 Wellness` `#DCE8F0`, `04 Shopping` `#F4E6B7`), dynamic `00 tasks` counts, progress tracks, `+ Create a list` CTA, floating nav bar. |
| 15 / Calendar - Overview | `12:705` | `screenshots/03_calendar.png` | **High-fidelity match + contrast fix**: `PLAN AHEAD`, `December.`, `Friday, 18 December`, rounded `#292E28` 7-day pill bar (`M 14`–`S 20`), `#DDF0A7` selected day pill (`F 18`) using high-contrast `#151815` ink, `Your schedule` section with `+ Add` and `Today`/`Month` toggle. |
| 03 / Tasks - All Tasks | `12:625` | `screenshots/04_tasks.png` | **Exact match**: `YOUR SPACE`, `All tasks.`, Search & Filter actions, `All · 0` / `Today` / `Upcoming` / `Completed` pill strip, `#D94B2B` terracotta `+ New task` CTA, floating nav bar. |
| 04 / Tasks - Create Task | `12:749` | `screenshots/05_create_task.png` | **Exact match**: `QUICK CAPTURE`, `New task.`, `What needs doing?` / `Add a note…` `#292E28` card, `When` (`Today` lime / `Tomorrow` / `Pick date`), `Priority` (`Low` / `Medium` peach / `High`), `List` pills, `Reminder` & `Repeat` pills, `#D94B2B` `Create task` CTA. |
| 02 / Home - Today (Populated & Persisted) | `12:568` | `screenshots/06_home_with_tasks.png` & `screenshots/07_reopened_airplane_mode.png` | **Exact match**: `FRIDAY / 18 DECEMBER`, `Make today count.`, 7-day date strip, `YOUR DAILY RHYTHM` `#353D32` card with `0 of 1` and animated `0%` ring, `Up next` + `View all`, `Review homepage` task card (`Work · Anytime`). |

## Visual Verification Checklist

- [x] Background (`#151815`), surface (`#292E28`), active surface (`#353D32`), lime (`#DDF0A7`), accent (`#D94B2B`), peach (`#F6D8C5`), blue (`#DCE8F0`), butter (`#F4E6B7`) verified against Figma `12:892`.
- [x] Bundled `Inter` variable font renders Medium and SemiBold weights cleanly with negative display tracking (`-1.76sp`).
- [x] Edge-to-edge transparent status bar and gesture navigation bar with proper light-on-dark icon contrast.
- [x] 48dp minimum interactive touch targets on checkboxes, icon buttons, and back links.
- [x] Zero text clipping or overflow across all captured screens.
