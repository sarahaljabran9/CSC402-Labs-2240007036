# CSC402 Lab 07 — Answers & Experimental Documentation

**Student Name:** [Student Name]  
**Student ID:** 2240007036  
**Course:** CSC 402 - Mobile Application Development  

---

## Task 1 — Old Views and Fragments

### 1.1 XML to View Inflation
**Question:** Which line converts the XML layout into View objects?  
**Answer:**  
In the Activity example, the line `setContentView(R.layout.activity_rate)` converts (inflates) the XML layout file `activity_rate.xml` into Java/Kotlin `View` objects on screen.  
In the Fragment example, `Fragment(R.layout.fragment_news)` (or `inflater.inflate` in `onCreateView`) inflates `fragment_news.xml` into the Fragment's view hierarchy.

---

### 1.2 Imperative vs. Declarative UI
**Question:** Is changing `label.text` imperative or declarative? Explain why.  
**Answer:**  
It is **imperative**. In imperative UI programming, the developer manually steps through operations to mutate the state of existing view instances directly (`label.text = "You gave $rating stars"`).  
In declarative UI (such as Jetpack Compose), the UI is described as a function of the current state (`Text("You gave ${uiState.stars} stars")`). When state changes, the framework automatically re-renders (recomposes) the UI to match the new state without manual view property manipulation.

---

### 1.3 Back Stack Behavior
**Question:** Which line makes the Back button return to the previous screen? What happens without it?  
**Answer:**  
The line is `addToBackStack("news")`.  
Without `addToBackStack("news")`, the transaction replacing the fragment is not added to the FragmentManager back stack. Consequently, pressing the system Back button will finish/exit the parent `Activity` directly instead of returning to the previous screen container state.

---

### 1.4 Translation Table (Legacy Views to Jetpack Compose)

| Legacy View / Fragment API | Jetpack Compose Replacement |
| :--- | :--- |
| `RatingBar` in `activity_rate.xml` | `AndroidView` wrapping `RatingBar(context)` (Interoperability) |
| `RateActivity` and `findViewById` | Single Activity (`MainActivity`) + Composable screens (`CourseRatingRoute` / `Screen`) |
| Imperative `label.text` updates | Declarative state binding: `Text("You gave ${uiState.stars} stars")` with UDF |
| `NewsFragment` and `WebView` | `CampusNewsScreen` Composable with `AndroidView` wrapping `WebView(context)` |
| `FragmentTransaction` & `addToBackStack` | Navigation Compose (`navController.navigate(...)` and `NavHost` back stack) |

---

## Task 2 — RatingBar Interoperability Experiments

### 2.3 Initial Display Verification
- **Code set:** Displayed `CourseRatingRoute` with code `"CSC 402"`.
- **Result:** Screen renders heading `Rate CSC 402`, the embedded AndroidView `RatingBar` with 5 stars, status text `You gave 0.0 stars`, and a `Reset` button.

### 2.4 Star Tap & Reset Synchronization
- **Action:** Tapped the 4th star (rating `4.0`), then tapped `Reset`.
- **Result:** 
  - Tapping 4th star: Status text updated immediately to `You gave 4.0 stars`, and 4 stars were highlighted.
  - Tapping `Reset`: Rating state was updated to `0.0`. The `update` block in `AndroidView` set `view.rating = 0f`. Both the status text (`You gave 0.0 stars`) and the `RatingBar` visual stars returned to zero.

### 2.5 Logcat Log Counts
- **Filter:** `tag:Lab07`
- **Action:** Tapped 3 different star values (e.g. 2.5, 4.0, 1.0).
- **Log Output:**
  - `factory` log count: **1** (Logged only once when `RatingBar` view was initially instantiated inside `AndroidView`).
  - `update` log count: **4** (Logged once on initial composition with initial state `0.0`, plus once for each of the 3 state changes triggered by user taps).

### 2.6 Removal of Update Lambda (UDF Broken)
- **Experiment:** Temporarily removed the `update = { view -> view.rating = stars }` lambda from `StarRating`.
- **Observation:**
  - Tapping 4 stars: User touch changed `RatingBar` visually to 4 stars, listener updated `stars` state, and status text updated to `You gave 4.0 stars`.
  - Tapping `Reset`: State `stars` reset to `0.0`, status text returned to `You gave 0.0 stars`, **but the RatingBar remained visually at 4 stars**.
- **Explanation:** State-to-UI binding (state flowing down into the View) was broken. Unidirectional Data Flow requires state to flow down to update the UI component. Without `update`, state changes in Compose fail to reflect in the underlying `View`.

### 2.7 `fromUser` Listener Check Explanation
- **Question:** Why programmatically resetting the `RatingBar` does not send another user event when the listener checks `fromUser`?
- **Answer:** `setOnRatingBarChangeListener` passes `fromUser: Boolean` as its third parameter. When `view.rating = stars` is set programmatically inside the `update` lambda, Android sets `fromUser = false`. Because `StarRating` checks `if (fromUser) onStarsChange(rating)`, programmatic updates do not trigger `onStarsChange`, preventing infinite callback loops between Compose state updates and View listener events.

### 2.8 State Restoration on Rotation (`rememberSaveable` vs `remember`)
- **Test with `rememberSaveable`:** Set 4 stars, rotated device/configuration. State `stars = 4.0` was preserved across configuration change; status text and `RatingBar` retained 4 stars.
- **Test with `remember`:** Set 4 stars, rotated device/configuration. State was lost and reset to initial value `0.0`. Status text and `RatingBar` reverted to 0 stars.
- **Explanation:** `remember` only survives recompositions within the same Activity/Composition lifecycle. `rememberSaveable` saves state into `Bundle` state across Activity re-creation caused by configuration changes (such as screen rotation).

---

## Task 3 — Campus News WebView Experiments

### 3.3 Website Display Verification
- `CampusNewsRoute` executed. The university website `https://www.iau.edu.sa` loaded inside `WebView` wrapped in `AndroidView`, positioned below the `Back` button.

### 3.4 Removal of `WebViewClient`
- **Experiment:** Temporarily removed `web.webViewClient = WebViewClient()`.
- **Observation:** Tapping a link inside the WebView attempted to launch an external system browser app instead of navigating within the embedded app layout.
- **Explanation:** Setting a default `WebViewClient()` instructs `WebView` to handle URL navigation inline within the app's View host rather than delegating URL intents to external apps.

### 3.5 Removal of `INTERNET` Permission
- **Experiment:** Removed `<uses-permission android:name="android.permission.INTERNET" />`.
- **Observation:** WebView failed to load `https://www.iau.edu.sa` and displayed a network error message (`ERR_INTERNET_DISCONNECTED` or web page unavailable).
- **Explanation:** Accessing network URLs requires the Android system `INTERNET` permission in `AndroidManifest.xml`.

### 3.6 `loadUrl` inside `factory` vs `update`
- **Question:** Why does `loadUrl` belong inside `factory` instead of `update`?
- **Answer:** `factory` is executed exactly once when the `AndroidView` is created. `loadUrl` initiates a network request to load the web page. If `loadUrl` were placed inside `update`, it would be called repeatedly on every recomposition of `CampusWebPage`, causing unnecessary network requests and reloading the web page from scratch on every state update.

---

## Task 4 — Navigation Compose Architecture & Back Stack Table

### 4.4 Navigation Back Stack Progression

| User Action | Destination Screen | Back Stack (Bottom → Top) |
| :--- | :--- | :--- |
| 1. App starts | Home Screen | `[Home]` |
| 2. Tap "Rate CSC 402" | Course Rating Screen | `[Home, CourseRating("CSC 402")]` |
| 3. Press system Back | Home Screen | `[Home]` |
| 4. Tap "Campus news" | Campus News Screen | `[Home, CampusNews]` |
| 5. Tap Back button | Home Screen | `[Home]` |

---

### 4.5 Navigation Mechanism Comparison
- `navController.navigate(CampusNews)` replaces legacy `FragmentTransaction.replace(containerId, fragment)` calls.
- Navigation Compose automatically manages a type-safe back stack associated with `NavHost`. Calling `navigate()` pushes destinations onto the Compose back stack, replacing the need for explicit `addToBackStack(...)` transaction calls. Calling `navController.popBackStack()` pops the top destination off the stack.

---

### 4.6 Final Architecture Audit (Course Feedback App)

- [x] **Single Activity:** Exactly one `MainActivity` declared in `AndroidManifest.xml`.
- [x] **No Fragments or findViewById:** No legacy Fragments, FragmentTransactions, or `findViewById` used in source code.
- [x] **Controlled Interoperability:** `AndroidView` is restricted strictly to `StarRating` (`RatingBar`) and `CampusWebPage` (`WebView`).
- [x] **Route + Screen Pattern:** Every screen follows the decoupled Route + Screen pattern.
- [x] **Stateless Screens:** Screens hold no state; state flows down, events flow up.
- [x] **Encapsulated NavController:** Only `CourseApp` accesses `navController`. `NavHost` calls Routes, never Screens.

---

## Part 4 — Study Planner (Individual Assignment)

### P4.1 Task Row Sketch Reference & Explanation

```
+-------------------------------------------------------------+
|  [ ]  Complete Lab 7                        CSC 402         |
+-------------------------------------------------------------+
| (Checkbox) (Task Title)                   (Course Name)     |
+-------------------------------------------------------------+
```

- **Displayed Data:** Material 3 `Checkbox`, task title (e.g. `"Complete Lab 7"`), and course name (e.g. `"CSC 402"`).
- **Changeable Data:** The completion state `isDone` (represented visually by the Checkbox checked status).
- **User Actions & Events:**
  - `onDoneChange(taskId, isChecked)`: Triggered when the user toggles the Checkbox.
  - `onTaskClick(taskId)`: Triggered when the user taps anywhere on the row area (outside the Checkbox) to open the task detail view.

---

### P4.7 Single-Activity & Architecture Audit (Study Planner)

- [x] **Single Activity:** Exactly one `MainActivity` in `AndroidManifest.xml`.
- [x] **No Legacy Views / Fragments:** No Fragments, `findViewById`, `RecyclerView`, or `Adapter`.
- [x] **Material 3:** Modern Material 3 components used exclusively.
- [x] **Stateless Components:** `TaskItem` and `PlannerHomeScreen` are stateless.
- [x] **Single Source of Truth:** `PlannerUiState.tasks` is the sole source of state. Progress is calculated dynamically (`tasks.count { it.isDone } of tasks.size done`).
- [x] **UDF State Management:** State is updated via immutable `map` and `copy` operations inside `PlannerHomeRoute`.
- [x] **Compose Previews:** Three functional `@Preview` functions created and verified (`TaskItem` uncompleted, `TaskItem` completed, `PlannerHomeScreen` with 5 tasks).
- [x] **Parameter Conventions:** Custom UI composables accept `modifier: Modifier = Modifier` as the last parameter.
