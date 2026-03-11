# Task Manager App — CLAUDE.md

## Project Overview
Personal Task Manager Android app for CIA III (MCA518-3, Mobile Application Development).
- **Package**: `com.example.taskmanagerapp`
- **Stack**: Kotlin, Jetpack Compose, Room Database, MVVM architecture
- **Min SDK**: 24 | **Target SDK**: 36

## Assignment Rubric (20 Marks Total)
| Component | Marks | Priority |
|---|---|---|
| Room Database + MVVM (Entity, DAO, Repository, ViewModel) | 10 | HIGHEST — half the grade |
| Top App Bar | 3 | High |
| Bottom Navigation (2 tabs) | 3 | High |
| FAB (Add Task) | 2 | Medium |
| Task Display + Update/Delete via ViewModel | 2 | Medium |

Every feature MUST route through ViewModel → Repository → DAO → Room. No direct DB access from UI.

---

## Dependencies to Add

### `gradle/libs.versions.toml` — add these entries:
```toml
[versions]
room = "2.6.1"
navigationCompose = "2.7.7"
lifecycleViewmodelCompose = "2.6.1"
materialIconsExtended = "1.6.1"
ksp = "2.2.10-1.0.31"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

### `build.gradle.kts` (root) — add:
```kotlin
alias(libs.plugins.ksp) apply false
```

### `app/build.gradle.kts` — add:
```kotlin
// In plugins block:
alias(libs.plugins.ksp)

// In dependencies block:
implementation(libs.androidx.room.runtime)
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
implementation(libs.androidx.navigation.compose)
implementation(libs.androidx.lifecycle.viewmodel.compose)
implementation(libs.androidx.compose.material.icons.extended)
```

---

## Architecture — MVVM (Strict Layering)

```
UI (Compose Screens)
    ↕ collects StateFlow
ViewModel (TaskViewModel)
    ↕ calls suspend functions
Repository (TaskRepository)
    ↕ delegates to
DAO (TaskDao)
    ↕ queries
Room Database (TaskDatabase)
```

### Model Layer — `data/Task.kt`
```kotlin
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val taskId: Int = 0,
    val title: String,
    val description: String,
    val dueDate: String,
    val isCompleted: Boolean = false
)
```
Note: `isCompleted` is added beyond the assignment spec to support the Manage tab's functionality.

### DAO Layer — `data/TaskDao.kt`
- `@Insert(onConflict = OnConflictStrategy.REPLACE)` suspend fun insertTask(task: Task)
- `@Query("SELECT * FROM tasks ORDER BY dueDate ASC")` fun getAllTasks(): Flow<List<Task>>
- `@Update` suspend fun updateTask(task: Task)
- `@Delete` suspend fun deleteTask(task: Task)
- `@Query("DELETE FROM tasks WHERE taskId IN (:ids)")` suspend fun deleteTasksByIds(ids: List<Int>)

Return type for retrieval: **`Flow<List<Task>>`** — NOT LiveData.

### Repository Layer — `data/TaskRepository.kt`
- Constructor takes `TaskDao`
- Exposes `allTasks: Flow<List<Task>>` directly from DAO
- Wraps insert/update/delete as suspend functions
- No business logic here — pure data intermediary

### ViewModel Layer — `viewmodel/TaskViewModel.kt`
- Takes `TaskRepository` via manual constructor (no Hilt/DI — keep it simple for assignment)
- Use `ViewModelProvider.Factory` pattern for instantiation
- Exposes `uiState: StateFlow<TaskUiState>` using `stateIn()` with `SharingStarted.WhileSubscribed(5000)`
- All mutations via `viewModelScope.launch { repository.insertTask(...) }`

### UI State — sealed interface:
```kotlin
sealed interface TaskUiState {
    object Loading : TaskUiState
    data class Success(val tasks: List<Task>) : TaskUiState
    object Empty : TaskUiState
}
```

---

## Package Structure

```
app/src/main/java/com/example/taskmanagerapp/
├── data/
│   ├── Task.kt              ← @Entity
│   ├── TaskDao.kt            ← @Dao interface
│   ├── TaskDatabase.kt       ← @Database, singleton
│   └── TaskRepository.kt     ← intermediary
├── viewmodel/
│   └── TaskViewModel.kt      ← StateFlow + operations
├── ui/
│   ├── screens/
│   │   ├── TaskListScreen.kt     ← Tab 1: LazyColumn of tasks
│   │   ├── AddEditTaskScreen.kt  ← Add/Edit form (navigated from FAB or edit action)
│   │   └── ManageTasksScreen.kt  ← Tab 2: Bulk select + delete
│   ├── components/
│   │   ├── TaskCard.kt           ← ElevatedCard for each task
│   │   └── EmptyStateView.kt     ← Icon + message for empty lists
│   └── theme/
│       ├── Color.kt              ← MODIFY: warm tone palette
│       ├── Theme.kt              ← MODIFY: manual dark/light toggle
│       └── Type.kt               ← keep as-is
├── navigation/
│   └── NavGraph.kt               ← NavHost with routes
└── MainActivity.kt               ← REWRITE: Scaffold + NavHost + theme state
```

---

## UI & Design Rules

### Color Palette — Warm Tones
Replace the default Purple/Pink with a warm, productivity-focused palette:

**Light Theme:**
- Primary: `#C46210` (burnt orange)
- OnPrimary: `#FFFFFF`
- PrimaryContainer: `#FFDDB3` (soft peach)
- Secondary: `#755846` (warm brown)
- SecondaryContainer: `#FFDDB3`
- Background: `#FFFBFF`
- Surface: `#FFFBFF`
- SurfaceVariant: `#F4DED0` (warm cream)
- Error: `#BA1A1A`

**Dark Theme:**
- Primary: `#FFB872` (warm gold)
- OnPrimary: `#4A2800`
- PrimaryContainer: `#6A3A00`
- Secondary: `#E5C1A8` (muted peach)
- SecondaryContainer: `#5B4130`
- Background: `#1F1B16`
- Surface: `#1F1B16`
- SurfaceVariant: `#51453A`

### Theme Toggle
- Place a dark/light mode toggle `IconButton` in the TopAppBar actions
- Use `Icons.Outlined.DarkMode` / `Icons.Outlined.LightMode`
- Store theme state in `MainActivity` using `rememberSaveable { mutableStateOf(false) }`
- Pass `isDarkTheme` down through `TaskManagerAppTheme(darkTheme = isDarkTheme)`
- Do NOT use system theme detection — user controls it manually

### Material 3 Components — Use These Specifically
| UI Element | M3 Component | NOT this |
|---|---|---|
| Top bar | `MediumTopAppBar` or `TopAppBar` | Custom Box/Row |
| Bottom nav | `NavigationBar` + `NavigationBarItem` | BottomNavigation (M2) |
| Task add button | `FloatingActionButton` with `Icons.Default.Add` | Generic Button |
| Task card | `ElevatedCard` with `CardDefaults.elevatedCardElevation()` | Basic Card or Box |
| Text inputs | `OutlinedTextField` with `isError` support | BasicTextField |
| Date picker | `DatePickerDialog` + `rememberDatePickerState()` | Plain text input for dates |
| Delete confirm | `AlertDialog` | Toast message |
| Task list | `LazyColumn` with `items(key = { it.taskId })` | Column with forEach |

### Interactions (what makes it NOT generic)
- **SwipeToDismiss**: On task cards in TaskListScreen — swipe left to delete with red background + trash icon. Show `Snackbar` with "Undo" action
- **FAB behavior**: Use `ExtendedFloatingActionButton` that collapses to icon-only when scrolling down (`nestedScrollConnection` on LazyColumn)
- **Empty state**: When task list is empty, show a centered `Column` with a large `Icons.Outlined.CheckCircle` icon (64dp, secondary color) + "No tasks yet" text + "Tap + to add your first task" subtitle
- **Staggered animation**: Use `AnimatedVisibility` with `fadeIn + slideInVertically` on each LazyColumn item using `animateItemPlacement()`
- **Card content**: Each TaskCard shows title (bold, `titleMedium`), description (1 line, ellipsis, `bodySmall`), due date with calendar icon (`labelSmall`), and a row of Edit/Delete icon buttons
- **Input validation**: Title field shows red border + "Title is required" error text when submitting empty. Description is optional.

### Spacing & Layout
- Screen horizontal padding: `16.dp`
- Card spacing in LazyColumn: `Arrangement.spacedBy(12.dp)`
- Card internal padding: `16.dp`
- Icon sizes: `24.dp` standard, `20.dp` in cards
- FAB position: default (bottom-end, managed by Scaffold)

### TopAppBar Details
- Title: "Task Manager" (use `stringResource`)
- Navigation icon: `Icons.Default.Menu` (can be non-functional, just for appearance per rubric)
- Action: Theme toggle `IconButton`
- Use `TopAppBarDefaults.mediumTopAppBarScrollBehavior()` for collapse effect

### Bottom Navigation Details
- Tab 1: icon `Icons.Default.List` / `Icons.Filled.List`, label "Tasks"
- Tab 2: icon `Icons.Default.Settings` / `Icons.Filled.Delete`, label "Manage"
- Highlight selected tab with `NavigationBarItem(selected = ...)`
- Bottom nav controls which screen is visible — use navigation state, NOT NavHost routes for tab switching (simpler)

---

## Quality Rules

1. **No LiveData** — use `Flow` in DAO, `StateFlow` in ViewModel, `collectAsStateWithLifecycle()` in UI
2. **No hardcoded strings** — use `strings.xml` + `stringResource(R.string.xxx)`
3. **Sealed interface for UI state** — never expose raw lists from ViewModel
4. **Database singleton** — `TaskDatabase.getDatabase(context)` with `@Volatile` + `synchronized`
5. **ViewModelFactory** — create a factory that passes `TaskRepository` to `TaskViewModel`
6. **Coroutines** — all DB operations in `viewModelScope.launch { }`, DAO suspend functions run on Room's IO dispatcher automatically
7. **Key parameter in LazyColumn** — `items(tasks, key = { it.taskId })` for efficient recomposition
8. **Type-safe navigation** — use sealed class or string constants for route names, not magic strings scattered in code
9. **Remember state properly** — form fields use `remember { mutableStateOf("") }`, theme uses `rememberSaveable`
10. **No God composables** — break screens into small composable functions. TaskListScreen calls TaskCard, EmptyStateView, etc.

---

## Build & Run
```bash
./gradlew assembleDebug
```
The app should compile without errors after all dependencies and code are in place.

## What Success Looks Like
1. App opens → TopAppBar with "Task Manager" + theme toggle + menu icon
2. Bottom nav shows "Tasks" and "Manage" tabs
3. Tasks tab shows empty state initially → FAB in bottom-right
4. Tapping FAB → Add task screen with title, description, date picker
5. After adding → task appears in LazyColumn as an ElevatedCard
6. Swipe card left → deletes with undo snackbar
7. Tap edit icon on card → edit screen pre-filled with task data
8. Manage tab → checkboxes next to each task + "Delete Selected" button
9. Theme toggle → instant switch between warm light/dark themes
10. Kill and reopen app → all tasks persist (Room)
