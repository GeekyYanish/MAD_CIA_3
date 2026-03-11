# Task Manager App — Manual Test Cases

## Assignment: CIA III — MCA518-3, Mobile Application Development

## Evaluation Rubric Summary

| # | Component | Marks | Test Cases |
|---|-----------|-------|------------|
| 1 | Top App Bar Implementation | 3 | TC-1.1 to TC-1.13 |
| 2 | Room Database + MVVM (Entity + DAO + Repository + ViewModel) | 10 | TC-2.1 to TC-2.17 |
| 3 | Floating Action Button (Add Task) | 2 | TC-3.1 to TC-3.7 |
| 4 | Bottom Navigation | 3 | TC-4.1 to TC-4.9 |
| 5 | Task Display & Update/Delete using ViewModel | 2 | TC-5.1 to TC-5.15 |
| 6 | Data Persistence (Room) | — | TC-6.1 to TC-6.5 |
| 7 | Input Validation & Toast Messages | — | TC-7.1 to TC-7.12 |
| 8 | Theme & Visual Polish | — | TC-8.1 to TC-8.6 |
| 9 | App Icon & Splash Screen | — | TC-9.1 to TC-9.6 |
| 10 | Navigation Drawer & Filtered Screens | — | TC-10.1 to TC-10.10 |
| 11 | Manage Screen — Status Badges | — | TC-11.1 to TC-11.4 |
| | **Total** | **20** | **82 test cases** |

---

## 1. Top App Bar (3 Marks)

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-1.1 | Title displayed | Launch app | `MediumTopAppBar` shows title "Task Manager" (from `R.string.app_title`) | |
| TC-1.2 | Menu icon present and functional | Launch app, tap menu icon | Left side of TopAppBar has hamburger icon (`Icons.Default.Menu`). Tapping it opens the navigation drawer. | |
| TC-1.3 | Theme toggle icon present | Launch app | Right side of TopAppBar has a dark mode icon (`Icons.Outlined.DarkMode`) | |
| TC-1.4 | TopBar visible on Tasks tab | Tap "Tasks" tab | TopAppBar with "Task Manager" title is visible | |
| TC-1.5 | TopBar visible on Manage tab | Tap "Manage" tab | TopAppBar with "Task Manager" title is still visible | |
| TC-1.6 | TopBar hidden on Add screen | Tap FAB (+) | Main TopAppBar disappears; Add Task screen shows its own TopAppBar with back arrow and title "Add Task" | |
| TC-1.7 | TopBar hidden on Edit screen | Tap edit icon on any task card | Main TopAppBar disappears; Edit Task screen shows its own TopAppBar with back arrow and title "Edit Task" | |
| TC-1.8 | TopBar hidden on Filtered screens | Open drawer, tap "Completed Tasks" | Main TopAppBar disappears; Filtered screen shows its own TopAppBar with back arrow and title "Completed Tasks" | |
| TC-1.9 | TopBar returns after navigating back | On Add/Edit/Filtered screen, tap the back arrow (`Icons.AutoMirrored.Filled.ArrowBack`) | Main TopAppBar with "Task Manager" reappears | |
| TC-1.10 | Theme toggle switches to dark | Tap the dark mode icon in TopAppBar | Entire app switches to dark theme — icon changes to `Icons.Outlined.LightMode` (sun icon) | |
| TC-1.11 | Theme toggle switches back to light | Tap the sun icon again | App switches back to light theme — icon changes back to moon icon | |
| TC-1.12 | Scroll collapse behavior | Add 10+ tasks, scroll down on Tasks tab | `MediumTopAppBar` collapses via `exitUntilCollapsedScrollBehavior` — title area shrinks as you scroll | |
| TC-1.13 | TopAppBar colors match theme | Observe TopAppBar in light and dark mode | Uses `MaterialTheme.colorScheme.surface` for both `containerColor` and `scrolledContainerColor` | |

---

## 2. Room Database + MVVM Architecture (10 Marks)

### 2A. Entity / Model Layer

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-2.1 | Task entity has all required fields | Tap FAB, fill title "Buy groceries", description "Milk and eggs", pick date 2026-03-15, save | Task card in list shows: title "Buy groceries", description "Milk and eggs", date "2026-03-15" | |
| TC-2.2 | taskId auto-generates | Add two tasks, then tap edit on each | URL route shows different IDs (e.g., `edit_task/1` and `edit_task/2`) — IDs are auto-assigned | |
| TC-2.3 | isCompleted field exists and toggleable | Tap checkbox on a task card on Tasks tab | Task visual changes: text gets strike-through + reduced opacity (0.45f alpha). `isCompleted` field toggled in Room DB. | |

### 2B. DAO Layer — CRUD Operations

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-2.4 | INSERT — new task | Tap FAB, fill title "Morning run", description "5km jog", pick date, tap "Save" | Task "Morning run" appears in the Tasks tab list | |
| TC-2.5 | RETRIEVE — all tasks | Add 3 different tasks | All 3 tasks visible in LazyColumn on Tasks tab | |
| TC-2.6 | RETRIEVE — ordered by due date | Add tasks with dates: 2026-03-20, 2026-03-10, 2026-03-15 | List order: 2026-03-10, 2026-03-15, 2026-03-20 (ascending by `dueDate ASC`) | |
| TC-2.7 | UPDATE — existing task | Tap edit icon on a task, change title to "Updated Title", tap Save | Task list shows "Updated Title" instead of old title | |
| TC-2.8 | DELETE — single task (swipe) | On Tasks tab, swipe a task card to the left | Task removed from list. Red background with delete icon shown during swipe. | |
| TC-2.9 | DELETE — bulk delete | Go to Manage tab, check 2 tasks, tap "Delete Selected", tap "Confirm" on dialog | Both tasks removed from both Tasks and Manage tabs | |
| TC-2.10 | Flow reactive retrieval | Stay on Tasks tab, add a new task via FAB | New task appears in list instantly WITHOUT manual refresh — `Flow<List<Task>>` from DAO pushes update | |

### 2C. Repository Layer

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-2.11 | Repository mediates all operations | Perform: Add a task, Edit it, Delete it | All three operations succeed — proves `TaskRepository` correctly delegates to `TaskDao` for insert, update, delete | |

### 2D. ViewModel Layer

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-2.12 | ViewModel provides data on launch | Add tasks, force-close app, reopen | Tasks load and display immediately — `TaskViewModel.uiState` StateFlow emits `Success` with tasks from Room | |
| TC-2.13 | ViewModel handles insert | Add task via FAB and Save | UI updates reactively — ViewModel calls `repository.insertTask()`, Flow emits new list | |
| TC-2.14 | ViewModel handles update | Edit a task and Save | UI updates reactively — ViewModel calls `repository.updateTask()` | |
| TC-2.15 | ViewModel handles delete | Swipe-delete a task | UI updates reactively — ViewModel calls `repository.deleteTask()` | |
| TC-2.16 | UI state: Loading then Success | Launch app (with tasks in Room DB) | Brief Loading state (initial value) then tasks appear (StateFlow emits `Success`) | |
| TC-2.17 | UI state: Empty | Delete ALL tasks from the app | `EmptyStateView` shows: CheckCircle icon (64dp) + "No tasks yet" + "Tap + to add your first task" | |

---

## 3. Floating Action Button — FAB (2 Marks)

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-3.1 | FAB visible on Tasks tab | Launch app, ensure Tasks tab is selected | `ExtendedFloatingActionButton` visible at bottom-right with "+" icon and "Add Task" text | |
| TC-3.2 | FAB navigates to Add screen | Tap FAB | Navigates to `AddEditTaskScreen` with empty fields — TopAppBar shows "Add Task" | |
| TC-3.3 | FAB saves task via ViewModel | On Add screen: fill title + date, tap Save | Task appears in list — saved through ViewModel -> Repository -> Room pipeline | |
| TC-3.4 | FAB collapses on scroll down | Add 10+ tasks, scroll the list downward | FAB shrinks from extended (icon + "Add Task" text) to compact (icon only) | |
| TC-3.5 | FAB expands on scroll up | After scrolling down, scroll back up | FAB expands back to show icon + "Add Task" text | |
| TC-3.6 | FAB hidden on Manage tab | Switch to Manage tab | FAB is not visible (only `TaskListScreen` renders the FAB inside its own Scaffold) | |
| TC-3.7 | FAB hidden on Add/Edit screen | Tap FAB to open Add screen | Main FAB is not visible on the Add/Edit screen | |

---

## 4. Bottom Navigation (3 Marks)

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-4.1 | Two tabs present | Launch app | `NavigationBar` shows two `NavigationBarItem`s: "Tasks" (`Icons.AutoMirrored.Filled.List`) and "Manage" (`Icons.Filled.Delete`) | |
| TC-4.2 | Tasks tab is default selection | Launch app | "Tasks" tab is highlighted/selected (`selectedTab == 0`) | |
| TC-4.3 | Tasks tab shows task list | Ensure Tasks tab selected, with tasks in DB | `TaskListScreen` displays LazyColumn of `TaskCard` components | |
| TC-4.4 | Manage tab shows delete options | Tap "Manage" tab | `ManageTasksScreen` displays: "Select All" checkbox row + task list with checkboxes + status badges + "Delete Selected" button | |
| TC-4.5 | Tab selection highlight switches | Tap "Manage" tab | Manage tab becomes highlighted, Tasks tab becomes unhighlighted | |
| TC-4.6 | Tab switching preserves data | Add a task on Tasks tab, switch to Manage, switch back to Tasks | Task is still visible in the list — no data loss on tab switch | |
| TC-4.7 | Bottom nav hidden on Add screen | Tap FAB to navigate to Add Task | Bottom `NavigationBar` disappears (`isOnSubScreen = true`) | |
| TC-4.8 | Bottom nav hidden on Edit screen | Tap edit icon on a task card | Bottom `NavigationBar` disappears | |
| TC-4.9 | Bottom nav returns after back navigation | On Add/Edit screen, tap back arrow | Bottom `NavigationBar` reappears (`isOnSubScreen = false`) | |

---

## 5. Task Display & Operations (2 Marks)

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-5.1 | Tasks rendered in LazyColumn | Add 3 tasks | All 3 displayed as `ElevatedCard` items in a scrollable `LazyColumn` (keyed by `taskId`) | |
| TC-5.2 | Task card shows title | Add task with title "Team Meeting" | `TaskCard` displays "Team Meeting" in `titleMedium` font weight Bold | |
| TC-5.3 | Task card shows description | Add task with description "Review Q1 results" | Card shows "Review Q1 results" in `bodySmall`, single line with `TextOverflow.Ellipsis` | |
| TC-5.4 | Task card shows due date | Add task with date 2026-03-15 | Card shows "2026-03-15" with a `DateRange` calendar icon (16dp) in `labelSmall` | |
| TC-5.5 | Task card hides empty description | Add task with title + date but NO description | Description line is not shown on the card (conditional: `if (task.description.isNotBlank())`) | |
| TC-5.6 | Edit icon on card | Look at any task card | Pencil icon (`Icons.Outlined.Edit`) in primary color visible on the card | |
| TC-5.7 | Delete icon on card | Look at any task card | Trash icon (`Icons.Outlined.Delete`) in error color visible on the card | |
| TC-5.8 | Completion checkbox on card | Look at any task card | Checkbox visible in top-right corner of card. Reflects `isCompleted` state. | |
| TC-5.9 | Edit button navigates to Edit screen | Tap edit (pencil) icon on a task | Navigates to `AddEditTaskScreen` with fields pre-filled: title, description, dueDate from existing task | |
| TC-5.10 | Delete button removes task | Tap delete (trash) icon on a task | Task is deleted from list via `onDeleteClick -> onDeleteTask` | |
| TC-5.11 | Swipe-to-delete gesture | Swipe a task card to the LEFT | Red background with white delete icon appears during swipe. On completion, task is removed. | |
| TC-5.12 | Undo snackbar after swipe-delete | Swipe-delete a task | `Snackbar` appears at bottom showing "Task deleted" with an "Undo" action button | |
| TC-5.13 | Undo restores the deleted task | After swipe-delete, tap "Undo" on the snackbar | Task reappears in the list — `onUndoDelete(task)` calls `taskViewModel.insertTask(task)` | |
| TC-5.14 | Completed task visual state | Tap checkbox on a task to mark complete | Title + description get `TextDecoration.LineThrough` and content alpha reduces to 0.45f (dimmed) | |
| TC-5.15 | Toggle back to pending | Tap checkbox on a completed task | Strike-through removed, alpha returns to 1.0f, task appears normal again | |

---

## 6. Data Persistence — Room Database

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-6.1 | Data survives app kill | Add 2 tasks, force-close app (swipe from recents), reopen | Both tasks still visible — Room database `task_database` persists on disk | |
| TC-6.2 | Data survives device rotation | Add a task, rotate device (portrait to landscape) | Task still visible. Theme state also preserved (`rememberSaveable`) | |
| TC-6.3 | Delete persists across restarts | Delete a task, force-close app, reopen | Deleted task does NOT reappear | |
| TC-6.4 | Update persists across restarts | Edit a task's title, force-close app, reopen | Updated title is preserved | |
| TC-6.5 | Completion state persists | Mark a task as completed (checkbox), force-close app, reopen | Task still shows as completed (strike-through, dimmed) | |

---

## 7. Input Validation & Toast Messages

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-7.1 | Empty title — field error | Tap FAB, leave title empty, tap "Save" | `OutlinedTextField` shows error state (red border) + "Title is required" helper text | |
| TC-7.2 | Empty due date — field error | Tap FAB, fill title "Test", leave date empty, tap "Save" | Due date field shows error state + "Due date is required" helper text | |
| TC-7.3 | Toast: both fields empty | Tap FAB, leave BOTH title and date empty, tap "Save" | Toast shows "Please fill in required fields" (`R.string.please_fill_fields`) | |
| TC-7.4 | Toast: only title empty | Tap FAB, leave title empty, pick a date, tap "Save" | Toast shows "Please enter a title" (`R.string.please_enter_title`) | |
| TC-7.5 | Toast: only date empty | Tap FAB, fill title, leave date empty, tap "Save" | Toast shows "Please select a due date" (`R.string.please_select_date`) | |
| TC-7.6 | Toast: task added successfully | Tap FAB, fill all fields, tap "Save" | Toast shows "Task added successfully!" (`R.string.task_added`) | |
| TC-7.7 | Toast: task updated successfully | Tap edit on a task, change title, tap "Save" | Toast shows "Task updated successfully!" (`R.string.task_updated`) | |
| TC-7.8 | Description is optional | Tap FAB, fill title + pick date, leave description empty, tap "Save" | Task saves successfully — no error, no validation issue | |
| TC-7.9 | Date picker opens on date field tap | Tap FAB, tap the "Due Date" field | `DatePickerDialog` opens with calendar view and "Select Date" title | |
| TC-7.10 | Date picker formats correctly | Pick a date (e.g., March 15, 2026) in the date picker, tap "Confirm" | Date field shows "2026-03-15" (format: `yyyy-MM-dd`) | |
| TC-7.11 | Bulk delete confirmation dialog | Manage tab, select tasks, tap "Delete Selected" | `AlertDialog` shows title "Confirm Delete" and message "Are you sure you want to delete the selected tasks?" with "Cancel" and "Confirm" buttons | |
| TC-7.12 | Bulk delete cancel preserves tasks | On confirmation dialog, tap "Cancel" | Dialog closes, all tasks remain in list unchanged | |

---

## 8. Theme & Visual Polish

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-8.1 | Light theme uses warm colors | Launch app (default is light) | Burnt orange primary (`#C46210`), warm cream surfaces (`#FFFBFF`), soft peach containers — NOT default purple | |
| TC-8.2 | Dark theme uses warm colors | Toggle to dark theme | Warm gold primary (`#FFB872`), dark brown background (`#1F1B16`), muted peach secondary — NOT pure Material grey | |
| TC-8.3 | Theme persists across tab switches | Toggle to dark, switch between Tasks and Manage tabs | Dark theme stays active on both tabs | |
| TC-8.4 | Theme applies to Add/Edit screen | Toggle to dark, tap FAB | Add Task screen renders in dark theme colors | |
| TC-8.5 | Animated list entry | Add a task (or launch with existing tasks) | Task cards appear with `fadeIn() + slideInVertically()` animation — not instant pop-in | |
| TC-8.6 | ElevatedCard styling | Look at task cards on Tasks tab | Cards have subtle elevation shadow (2dp via `CardDefaults.elevatedCardElevation`) — not flat rectangles | |

---

## 9. App Icon & Splash Screen

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-9.1 | Custom app icon on launcher | Install app, check device home screen / app drawer | App icon shows the custom `task_manager_app_icon` image — NOT the default green Android icon | |
| TC-9.2 | Adaptive icon on Android 8+ | On Android 8+ device, long-press app icon | Icon renders correctly inside the system-shaped mask (circle/squircle/rounded square) with warm cream background | |
| TC-9.3 | Round icon on older devices | On pre-Android 8 device or emulator | Round app icon displays correctly using `ic_launcher_round.png` | |
| TC-9.4 | Splash screen displays on cold start | Force-close app completely, then reopen | Brief splash screen appears with warm cream background (`#FFFBFF`) and the app icon centered, before main UI loads | |
| TC-9.5 | Splash screen transitions to main UI | Watch splash screen | Splash screen smoothly transitions to the main Tasks screen without flicker or blank frame | |
| TC-9.6 | Splash screen uses correct theme | Observe splash screen background color | Background is warm cream (`#FFFBFF`) matching the app's light theme — NOT white or default blue | |

---

## 10. Navigation Drawer & Filtered Screens

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-10.1 | Drawer opens on menu tap | Tap the hamburger menu icon (☰) in TopAppBar | `ModalNavigationDrawer` slides in from the left | |
| TC-10.2 | Drawer shows app title | Open drawer | "Task Manager" displayed at top in `headlineSmall` bold, primary color | |
| TC-10.3 | Drawer has 3 navigation items | Open drawer | Three items visible: "All Tasks" (list icon), "Completed Tasks" (checkmark icon), "Pending Tasks" (pending icon) | |
| TC-10.4 | "All Tasks" navigates to main screen | Open drawer, tap "All Tasks" | Drawer closes, navigates back to main task list (Tasks tab) | |
| TC-10.5 | "Completed Tasks" shows filtered screen | Open drawer, tap "Completed Tasks" | Navigates to `FilteredTasksScreen` showing ONLY tasks where `isCompleted == true`. TopAppBar shows "Completed Tasks". | |
| TC-10.6 | "Pending Tasks" shows filtered screen | Open drawer, tap "Pending Tasks" | Navigates to `FilteredTasksScreen` showing ONLY tasks where `isCompleted == false`. TopAppBar shows "Pending Tasks". | |
| TC-10.7 | Completed screen empty state | Mark all tasks as pending, open "Completed Tasks" | Centered message "No completed tasks" (`R.string.no_completed_tasks`) | |
| TC-10.8 | Pending screen empty state | Mark all tasks as completed, open "Pending Tasks" | Centered message "All tasks are completed!" (`R.string.no_pending_tasks`) | |
| TC-10.9 | Filtered screen has edit/delete | On Completed or Pending screen, look at task cards | Each card has edit and delete buttons + completion checkbox, same as main TaskCard | |
| TC-10.10 | Drawer disabled on sub-screens | Navigate to Add Task or Filtered screen, try swipe from left | Drawer does NOT open (`gesturesEnabled = !isOnSubScreen`) | |

---

## 11. Manage Screen — Status Badges

| ID | Test Case | Steps | Expected Result | Pass/Fail |
|----|-----------|-------|-----------------|-----------|
| TC-11.1 | Pending task shows "Pending" badge | Add a task (default `isCompleted = false`), go to Manage tab | Card shows orange "Pending" label (`#FF9800` at 15% alpha background) on the right side | |
| TC-11.2 | Completed task shows "Completed" badge | Mark a task as completed (checkbox), go to Manage tab | Card shows green "Completed" label (`#4CAF50` at 15% alpha background) on the right side | |
| TC-11.3 | Badge text styling | Observe status badge on Manage tab | Text is `labelSmall` font, `SemiBold` weight, colored to match badge type (green/orange) | |
| TC-11.4 | Badge updates after toggle | On Tasks tab, toggle a task's completion checkbox, switch to Manage tab | Badge changes from "Pending" to "Completed" (or vice versa) reflecting the updated state | |

---

## Empty State Summary

| Screen | Condition | Expected Message | Test Case |
|--------|-----------|------------------|-----------|
| Tasks tab | No tasks in DB | "No tasks yet" + "Tap + to add your first task" + CheckCircle icon | TC-2.17 |
| Manage tab | No tasks in DB | "No tasks to manage" | TC-7.6 (was TC-7.6 in old doc) |
| Completed Tasks (drawer) | No completed tasks | "No completed tasks" | TC-10.7 |
| Pending Tasks (drawer) | All tasks completed | "All tasks are completed!" | TC-10.8 |

---

## Quick Checklist for Screenshots

For the PDF submission, capture screenshots of:

- [ ] Splash screen on app cold start
- [ ] App launch — Tasks tab with TopAppBar + BottomNav + FAB visible
- [ ] Custom app icon visible in device launcher / app drawer
- [ ] Add Task screen — showing all 3 input fields (title, description, date)
- [ ] Date picker dialog open
- [ ] Toast message on validation failure (empty title)
- [ ] Toast message on successful task add
- [ ] Task list with multiple tasks (showing cards with title, description, date, edit/delete icons, checkbox)
- [ ] Completed task visual state (strike-through + dimmed)
- [ ] Swipe-to-delete in progress (red background visible)
- [ ] Undo snackbar after delete
- [ ] Edit Task screen — fields pre-filled with existing task data
- [ ] Manage tab — checkboxes + Select All + status badges (Completed/Pending) + Delete Selected button
- [ ] Bulk delete confirmation dialog
- [ ] Navigation drawer open (showing All Tasks, Completed Tasks, Pending Tasks)
- [ ] Completed Tasks filtered screen
- [ ] Pending Tasks filtered screen
- [ ] Empty state — "No tasks yet" view with icon
- [ ] Dark theme — same screens in dark mode
- [ ] Light theme — same screens in light mode

---

## Architecture Verification Checklist

For source code review (10 marks component):

- [ ] `Task.kt` — `@Entity` with `@PrimaryKey(autoGenerate = true)`, fields: taskId, title, description, dueDate, isCompleted
- [ ] `TaskDao.kt` — `@Dao` interface with `@Insert`, `@Query` (returns `Flow<List<Task>>`), `@Update`, `@Delete`, `deleteTasksByIds`
- [ ] `TaskDatabase.kt` — `@Database` singleton with `@Volatile` + `synchronized` pattern
- [ ] `TaskRepository.kt` — Constructor takes `TaskDao`, exposes `allTasks: Flow<List<Task>>`, wraps CRUD as suspend functions
- [ ] `TaskViewModel.kt` — `StateFlow<TaskUiState>` via `stateIn()`, `ViewModelProvider.Factory`, all mutations in `viewModelScope.launch {}`
- [ ] `MainActivity.kt` — Initializes DB -> Repository -> ViewModelFactory chain, uses `collectAsStateWithLifecycle()`, `installSplashScreen()`
- [ ] `NavGraph.kt` — Sealed class with 6 routes: TaskList, ManageTasks, AddTask, EditTask, CompletedTasks, PendingTasks
- [ ] `FilteredTasksScreen.kt` — Filters tasks by `isCompleted` flag, reuses `TaskCard` component
- [ ] No direct DB access from any UI composable
- [ ] All strings use `stringResource(R.string.xxx)` — no hardcoded text
- [ ] Toast messages use `context.getString(R.string.xxx)` — not hardcoded
- [ ] Splash screen uses AndroidX SplashScreen API (`installSplashScreen()`)
