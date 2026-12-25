# Figma Screen Mapping — Dayline Android To-Do App

**Figma Source:** [Android To-Do App (Dayline)](https://www.figma.com/design/MDvLQ54EBQHrLnUSU6IUTN/Android-To-Do-App?node-id=0-1)
**File Key:** `MDvLQ54EBQHrLnUSU6IUTN`
**Canvas Dimensions:** `412 × 892 dp` (Dark-first editorial palette, Inter typography, 4/8dp spacing, 48dp touch targets)
**Total Screens in Figma:** 35 (`00` – `34`) + Design & Motion Notes (`12:892`) + Splash Completion Animation Component (`15:212`)

## Design Tokens Extracted from `12:892` (Design and Motion Notes)

| Token | Hex | Role |
|---|---|---|
| `bg` | `#151815` | Primary screen background |
| `surface` | `#292E28` | Task cards, input fields, nav bar, secondary buttons |
| `surfaceElevated` | `#20251F` | Secondary container surface |
| `surfaceActive` | `#353D32` | Daily Rhythm card, active filter chips, tertiary CTAs |
| `line` | `#3B4339` | Checkbox unchecked track, progress bar track, dividers |
| `checkboxBorder` | `#A3AA98` | Unchecked circular task checkbox stroke (`1.5dp`) |
| `ink` | `#F4F5EF` | Primary text & icons on dark surfaces |
| `mut` | `#B5B9B0` | Secondary/muted text, subtitles, labels |
| `inkDark` | `#222720` / `#151815` | Primary text on pastel pills/cards/lime CTAs |
| `accent` | `#D94B2B` | Terracotta primary CTA (`+ New task`, `Create task`, destructive buttons) |
| `lime` | `#DDF0A7` | Primary highlight pill, selected nav tab, completed checkbox, Work list |
| `peach` | `#F6D8C5` | Medium priority pill, Personal list, schedule block |
| `blue` | `#DCE8F0` | List selector pill, Wellness list, schedule block |
| `butter` | `#F4E6B7` | Shopping list, list color palette, schedule block |

## Complete 35-Screen Inventory

| # | Screen Name | Final Node ID | Prototype Node ID | Compose Route | Key Components | Primary Interactions | Status |
|---|---|---|---|---|---|---|---|
| 00 | Splash Screen | `15:145` | `21:110` | `splash` | `SplashTaskCompletionAnimation` (`15:212`) | Animated 0→3 task completion sequence, auto-navigates to Home | Implemented |
| 01 | Onboarding - Welcome | `12:837` | `21:130` | `onboarding` | Rotated pastel pills (`Make time`, `Stay focused`, `Find balance`), Lime CTA | `Get started` → Today Home | Implemented |
| 02 | Home - Today | `12:568` | `21:145` | `home` | Week date strip, Daily Rhythm circular progress card, `Up next` tasks, Floating Nav Bar, Settings & Quick Add access | Select day, toggle completion, tap task → details, `View all` → Tasks, switch tabs | Implemented |
| 03 | Tasks - All Tasks | `12:625` | `21:201` | `tasks` | Filter pills (`All · N`, `Today`, `Upcoming`, `Completed`), Search & Filter actions, Priority & Later today sections, `+ New task` CTA, Nav Bar | Filter tasks, toggle completion, open task details, open search/filter, create task | Implemented |
| 04 | Tasks - Create Task | `12:749` | `21:243` | `create_task` | Title & Note input card, When pills (`Today`, `Tomorrow`, `Pick date`), Priority pills (`Low`, `Medium`, `High`), List selector, Reminder & Repeat chips, `Create task` CTA | Enter title/note, pick date/time/priority/list/reminder/repeat, save task | Implemented |
| 05 | Tasks - Task Details | `12:852` | `21:274` | `task_details/{taskId}` | Header metadata (`LIST / PRIORITY`), Due date/time, Notes card, Subtasks list (+ add/toggle/delete subtask), Edit/Delete/Duplicate/Archive actions, `Mark complete` CTA | Toggle subtasks, add subtask, edit task, delete task, mark complete/incomplete | Implemented |
| 06 | Tasks - Edit Task | `14:676` | `21:296` | `edit_task/{taskId}` | Back link, Editable rows (Title, Notes, Due date, Priority, List, Reminder, Repeat), `Save changes` Lime CTA | Edit any task field, save changes → Task Details | Implemented |
| 07 | Tasks - Completed Tasks | `14:653` | `21:328` | `completed_tasks` | Back link, Completed tasks list with timestamps, Restore/Delete/Clear Completed actions, `Back to tasks` CTA | Restore task, delete task, clear all completed, return to Tasks | Implemented |
| 08 | Tasks - Upcoming Tasks | `14:944` | `21:351` | `upcoming_tasks` | Back link, Date-grouped upcoming tasks (Tomorrow, Day of week, etc.) | Toggle completion, tap task → details | Implemented |
| 09 | Search - Task Search | `14:608` | `21:374` | `search` | Back link, Live search input card, Dynamic result count, Matching task cards | Instant search across titles & notes, tap result → details, empty query → No Results | Implemented |
| 10 | Search - Filter and Sort | `14:629` | `21:395` | `filter_sort` | Back link, Interactive option rows (`Sort by`, `Priority`, `List`, `Status`), `Apply filters` Lime CTA | Choose sort & filter criteria, apply to Tasks list | Implemented |
| 11 | Search - No Results | `14:932` | `21:419` | `search` (empty state) | Back link, `Nothing found.` header, Search bar, `Clear search` Lime CTA | Clear search query/filters, return to Search | Implemented |
| 12 | Lists - All Lists | `12:667` | `21:431` | `lists` | 2-column pastel list cards (`01`..`0N`, name, count, progress bar), `+ Create a list` CTA, Nav Bar | Tap list → List Details, create new list, switch tabs | Implemented |
| 13 | Lists - Create List | `14:708` | `21:469` | `create_list` | Back link, List name input, 5-swatch circular color selector, `Create list` Lime CTA | Enter list name, pick color, save list | Implemented |
| 14 | Lists - List Details | `14:726` | `21:487` | `list_details/{listId}` | Back link, List title & remaining count, Edit/Delete list actions, List tasks, `+ Add task` Lime CTA | Toggle/view tasks, edit list, delete list, add task to this list | Implemented |
| 15 | Calendar - Overview | `12:705` | `21:510` | `calendar` | Month header (prev/next month + Today), 7-day week selector pill bar (plus expandable month view), Timeline schedule blocks colored by list, Nav Bar | Select date, navigate weeks/months, return to Today, tap task → details | Implemented |
| 16 | Calendar - Date Picker | `14:749` | `21:554` | `date_picker` | Back link, Dynamic monthly calendar grid with prev/next month, Optional time row, `Confirm date` Lime CTA | Pick any date, open Time Picker, confirm date | Implemented |
| 17 | Scheduling - Reminder | `14:801` | `21:606` | `reminder_picker` | Back link, Option rows (`At due time`, `10 minutes before`, `1 hour before`, `1 day before`, `Custom time`, `No reminder`), `Save reminder` Lime CTA | Select reminder preset or custom time, save | Implemented |
| 18 | Scheduling - Repeat Task | `14:829` | `21:634` | `repeat_picker` | Back link, Option rows (`Never`, `Every day`, `Every week`, `Every month`, `Every year`, `Weekdays`, `Custom`), `Save repeat` Lime CTA | Select recurrence preset or open Custom Recurrence, save | Implemented |
| 19 | Settings - Overview | `14:857` | `21:662` | `settings` | Back link, Rows (`Notifications`, `Start of week`, `Appearance`, `Data and privacy`, `About Dayline`) | Navigate to Notification settings, toggle week start/theme/defaults, Data & Privacy, About | Implemented |
| 20 | Settings - Notification Permission | `14:919` | `21:688` | `notification_permission` | Back link, Explanation card, `Enable reminders` Lime CTA, `Not now` dark CTA | Request `POST_NOTIFICATIONS` permission or navigate to Disabled state | Implemented |
| 21 | Settings - Data and Privacy | `14:883` | `21:701` | `data_privacy` | Back link, Rows (`Export tasks`, `Import tasks`, `Clear completed tasks`, `Delete all data`) | Navigate to Export, Import, Clear Completed confirmation, or Delete All confirmation | Implemented |
| 22 | Tasks - Delete Confirmation | `14:905` | `21:723` | `delete_task/{taskId}` | Back link, Task summary card, `Delete task` terracotta CTA, `Cancel` dark CTA | Confirm permanent task deletion or cancel | Implemented |
| 23 | Tasks - Empty State | `12:875` | `21:737` | `home` (0 tasks state) | `ALL CAUGHT UP`, `Room to breathe.`, 240dp Lime circle with `0`, `+ Add a task` CTA, Nav Bar | Add first task, switch tabs | Implemented |
| 24 | Lists - Edit List | `19:97` | `21:753` | `edit_list/{listId}` | Back link, List name input, 5-swatch color selector with `✓`, `Save changes` Lime CTA | Rename list, change color, save | Implemented |
| 25 | Lists - Delete Confirmation | `19:115` | `21:771` | `delete_list/{listId}` | Back link, List summary, Radio cards (`Keep tasks` vs `Delete tasks`), `Delete list` terracotta CTA, `Cancel` | Choose task handling, delete list or cancel | Implemented |
| 26 | Tasks - Completion Undo | `19:134` | `21:790` | Inline overlay / `completion_undo` | Completed task state + Lime `Snackbar / Undo completion` (`Task completed` · `Undo`) | Tap `Undo` to restore task immediately | Implemented |
| 27 | Scheduling - Time Picker | `19:160` | `21:816` | `time_picker` | Back link, Large `HH : MM` + `AM / PM` interactive time selector card, `Confirm time` Lime CTA | Adjust hours, minutes, AM/PM, confirm time | Implemented |
| 28 | Data - Export Backup | `19:172` | `21:828` | `export_backup` | Back link, JSON backup info card, `dayline-backup.json` row, `Choose save location` Lime CTA | Launch Android SAF `CreateDocument` to save JSON backup | Implemented |
| 29 | Data - Import Backup | `19:186` | `21:842` | `import_backup` | Back link, File summary card, Radio cards (`Merge with existing data` vs `Replace existing data`), `Import backup` Lime CTA | Launch SAF `OpenDocument`, validate JSON, merge or replace data | Implemented |
| 30 | Data - Backup Success | `19:203` | `21:859` | `backup_success` | Back link, 120dp Lime circle with `✓`, `Backup saved successfully.`, `Done` Lime CTA | Return to Data and Privacy | Implemented |
| 31 | Data - Backup Error | `19:214` | `21:870` | `backup_error` | Back link, `Could not import.` card, `Choose another file` Lime CTA, `Cancel` dark CTA | Retry file selection or cancel | Implemented |
| 32 | Data - Delete All Confirmation | `19:227` | `21:883` | `delete_all` | Back link, Warning card, `I understand` confirmation toggle, `Erase all data` terracotta CTA, `Cancel` | Require `I understand` toggle, erase all local data & reminders | Implemented |
| 33 | Settings - Notifications Disabled | `19:243` | `21:899` | `notifications_disabled` | Back link, Explanation card, `Open Android settings` Lime CTA, `Not now` dark CTA | Open Android app notification settings intent or return | Implemented |
| 34 | Scheduling - Custom Recurrence | `19:256` | `21:912` | `custom_recurrence` | Back link, Frequency & interval selector, 7 circular day-of-week pills (`M..S`), End condition row, Dynamic `Next: ...` schedule preview, `Save repeat` Lime CTA | Configure custom interval/unit/days/end date, save rule | Implemented |
