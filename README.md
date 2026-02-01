[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/zqVInknP)
# To-Do App – Preliminary Assignment Submission
⚠️ Please complete **all sections marked with the ✍️ icon** — these are required for your submission.

👀 Please Check ASSIGNMENT.md file in this repository for assignment requirements.

## 🚀 Project Setup & Usage
**How to install and run your project:**

Android (Gradle + Android Studio)

- Prerequisites:
	- JDK 17 (recommended) or JDK ≥ 11
	- Android Studio Iguana/Koala or newer (with Android SDK Platform API 36 installed)
	- Appropriate Android SDK Build-Tools (via SDK Manager)

- Open in Android Studio:
	1) File > Open... and select the project folder `mobile-track-naver-vietnam-ai-hackathon-plozdev`
	2) Wait for Gradle sync; when prompted for Gradle JDK, choose JDK 17
	3) Press Run ▶ to build and install on a device/emulator

- Build via Windows PowerShell:
	1) Ensure `JAVA_HOME` points to JDK 17
	2) From the project root, run:

	```powershell
	.\gradlew.bat assembleDebug
	```

	3) APK output: `app/build/outputs/apk/debug/app-debug.apk`
	4) Install the APK on your device (enable developer options and allow unknown sources)

## 🔗 Deployed Web URL or APK file
✍️ [[APK link]](https://github.com/NAVER-Vietnam-AI-Hackathon/mobile-track-naver-vietnam-ai-hackathon-plozdev/releases/download/apk/app-debug.apk) or you can install it via release on git repo.


## 🎥 Demo Video
**Demo video link (≤ 2 minutes):**  
📌 **Video Upload Guideline:** when uploading your demo video to YouTube, please set the visibility to **Unlisted**.  
- “Unlisted” videos can only be viewed by users who have the link.  
- The video will not appear in search results or on your channel.  
- Share the link in your README so mentors can access it.  

✍️ [\[Youtube Link\]](https://youtube.com/shorts/RYvSBs-WuZI?feature=share)


## 💻 Project Introduction

### a. Overview
To-Do App is a fast and simple personal task manager focused on quick creation, clear tracking, and reliable deadline reminders. It’s built with Jetpack Compose, Room, and WorkManager for a smooth, offline-friendly experience.

### b. Key Features & Function Manual
- Core Task Management:
	- Add / Edit / Delete / Mark as completed
	- Mark as important
	- Categorize tasks (Inbox, Work, Personal, Study, Shopping – easily extendable)
- Calendar:
	- Month/Week views with deadline highlights and per-day task lists
- Analytics:
	- Pie/Bar charts by category to visualize task distribution
- Search:
	- Live filtering by title and description on the Inbox screen
- Notifications:
	- Requests POST_NOTIFICATIONS permission on Android 13+
	- Schedules reminders at 2h/1h/30m/15m before deadlines (WorkManager + Notification)

Quick guide:
- Tap the + FAB to add a task (bottom sheet). Tap an existing task to edit (bottom sheet opens in Edit mode).
- Inside Edit, set Date/Time/Category/Priority then press Save.
- Swipe a task to reveal a quick Delete action or use the trash icon in Edit (with confirmation).

### c. Unique Features (What’s special about this app?) 
- Pure Compose UI: modern look and feel with fast inline bottom-sheet editing.
- Calendar month/week views update immediately with well-managed state.
- Multi-stage pre-deadline reminders powered by WorkManager, even when the app is closed.
- Instant in-app language switching (no device restart required).

### d. Technology Stack and Implementation Methods
- Kotlin, Jetpack Compose (Material 3)
- Room (local DB): Task entity with title, description, category, isImportant, isCompleted, deadline
- WorkManager: schedule deadline reminders; NotificationCompat to display notifications
- Navigation Compose: flows across Home/Calendar/Analytics/Settings
- MVVM + StateFlow: `TaskViewModel` manages `currentTask`, lists, and CRUD operations
- AppCompat Per-App Language: `AppCompatDelegate.setApplicationLocales` + `LocaleListCompat`

### e. Service Architecture & Database structure (when used)
- Layering:
	- UI (Compose): `MainScreen`, `CalendarScreen`, `AnalyticsScreen`, `SettingsScreen`, `AddEditTaskScreen`, `TaskItem`
	- ViewModel: `TaskViewModel` (StateFlow, load/save/update/delete, schedule reminders)
	- Data: `TaskDao`, `TaskDatabase`, `Task` entity
	- Notifications: `TaskReminderWorker`, `TaskNotificationManager`
- Room `Task` fields:
	- `id: Int (PK, auto)`
	- `title: String`, `description: String?`, `deadline: Date?`, `category: String`
	- `isImportant: Boolean`, `isCompleted: Boolean`, `created: Long`
- Data flow:
	- UI interactions -> ViewModel updates `currentTask` -> Room persists -> WorkManager queues reminders if deadline exists

## 🧠 Reflection

### a. If you had more time, what would you expand?
- Authentication: Login/Sign-Up
- Remote sync with Firebase (Firestore or Realtime DB + Auth):
	- Online + offline storage (offline-first with cache and sync)
	- Flexible Category management (create/delete/edit), allow a task to belong to multiple categories
	- Subtasks: each task can have nested subtasks with independent completion states
	- Team collaboration: assign tasks to members, permissions/roles, and team progress tracking


### b. If you integrate AI APIs more for your app, what would you do?
- Integrate an AI API (e.g., Gemini) to:
	- Analyze users’ task completion logs and consistency
	- Suggest task breakdowns when procrastination or overload patterns are detected
	- Auto-suggest categories based on title/description during task creation
	- Propose optimized schedules based on deadlines and workload


## ✅ Checklist
- [x] Code runs without errors  
- [x] All required features implemented (add/edit/delete/complete tasks)  
- [x] All ✍️ sections are filled  
