# Digital Time Capsule

A JavaFX desktop application that lets a user write a message today, seal it in a digital capsule, and open it only when a chosen future date and time arrive. It is a single-user, fully local application: no backend, no account, no network access. All data is stored on the user's own machine.

Built for the Selected Labs in Software Engineering course (EELU, Fayoum branch) to apply object-oriented design, the SOLID principles, and five design patterns from the course curriculum in one working program.

## Project overview

The idea is a digital version of a real time capsule. A capsule has a title, written content, a type, and an unlock date/time. Once created, a capsule can never be edited — like sealing a real capsule. Until the unlock moment it stays **Locked** and shows a countdown. When the time comes it becomes **Ready to Open**; opening it first shows a welcome message that depends on the capsule type, then the content. After opening, the capsule can be re-read any number of times, and only then can it be deleted.

Capsule types: **Future Self**, **Memories**, **Goals & Dreams**, **Letters**, and **Free Form** (with a custom type name).

## Features

- Create a capsule with title, type, content, unlock date, and optional time (date only means 12:00 AM), with preview and confirmation before creation.
- No editing after creation: capsule data is immutable.
- Locked capsules cannot be opened early and show a countdown.
- In-app notifications one day before unlock and again when ready; each notification is sent only once.
- Type-based welcome message before the content is shown.
- Unlimited re-reading after opening; deletion only after the capsule has been opened.
- Dashboard with total / locked / ready / opened counts and the next unlock.
- Search by title (case-insensitive) and sorting by unlock date, creation date, or title.
- Local file storage (`capsules.dat`); no database, backend, or cloud.

## Project structure

```text
src/dtc/
├── Main.java                    Entry point, launches the JavaFX app
├── model/                       Data classes, no UI code
│   ├── Capsule.java             One sealed capsule and its state rules
│   ├── CapsuleDraft.java        Input data + validation before creation
│   ├── CapsuleState.java        Locked / Ready to Open / Opened
│   ├── CapsuleTemplate.java     Cloneable capsule template (Prototype)
│   └── CapsuleType.java         Capsule types
├── core/                        Application logic, no JavaFX code
│   ├── CapsuleManager.java      Central manager and rules (Singleton)
│   ├── CapsuleFactory.java      Creates capsules (Factory)
│   ├── NotificationCenter.java  Sends notifications (Observer subject)
│   ├── NotificationListener.java Notification receiver (Observer)
│   ├── TemplateRegistry.java    Holds and clones templates (Prototype)
│   ├── CapsuleDisplay.java      Display interface (Decorator)
│   ├── BasicCapsuleDisplay.java Plain capsule text
│   ├── CapsuleDisplayDecorator.java Base decorator
│   ├── TypeIconDecorator.java   Adds type icon and name
│   ├── StateBadgeDecorator.java Adds state badge and countdown
│   ├── FileCapsuleRepository.java Local file storage
│   ├── WelcomeMessages.java     Welcome text per capsule type
│   ├── DashboardStats.java      Dashboard numbers
│   ├── AppNotification.java     One notification
│   └── SortOption.java          Sorting choices
└── ui/                          JavaFX windows only
    ├── TimeCapsuleApp.java      Main window (dashboard and capsule list)
    └── CreateCapsuleWindow.java Create-capsule window
```

The `model` and `core` packages contain no JavaFX code, so the application logic is independent of the user interface. The `ui` package only displays data and forwards user actions to `CapsuleManager`.

## How to run

Requirements: JDK 21 or newer, JavaFX SDK 21 (https://gluonhq.com/products/javafx/), and NetBeans or IntelliJ IDEA (optional; command line also works).

### NetBeans (Windows)

1. Download and unzip the JavaFX SDK 21, for example to `C:\javafx-sdk-21`.
2. Open this folder as a project in NetBeans.
3. In `nbproject/project.properties`, the JavaFX paths point to the placeholder `C:/javafx-sdk-21`. Change them if your JavaFX folder is somewhere else.
4. Run the project. The main class is `dtc.Main`.

### Command line (Windows)

```bat
javac --module-path C:\javafx-sdk-21\lib --add-modules javafx.controls -d build\classes src\dtc\model\*.java src\dtc\core\*.java src\dtc\ui\*.java src\dtc\Main.java
java --module-path C:\javafx-sdk-21\lib --add-modules javafx.controls -cp build\classes dtc.Main
```

Capsules are saved locally in `capsules.dat` next to where the app runs.

## Design patterns

Five patterns from the course curriculum are applied, each where the problem it solves actually appears in this application.

### 1. Singleton — `CapsuleManager` (`dtc.core`)

- **Where:** `CapsuleManager` has a private constructor and a static `getInstance()` that always returns the same single object. Both windows work through this one manager.
- **Why:** All capsules, the rules, and the notifications must live in one shared state. If each window had its own manager, the windows would see different capsule lists. One manager means one source of truth.

### 2. Factory — `CapsuleFactory` (`dtc.core`)

- **Where:** `CapsuleFactory.create(id, draft, createdAt)` is the only place that constructs a `Capsule`. `CapsuleManager.createCapsule` validates the draft first, then asks the factory to build the capsule (the factory also trims the title).
- **Why:** Capsule creation is centralized in one class; the rest of the program never calls `new Capsule(...)` directly, so if creation steps change, only the factory changes. This is a simple factory — one creation method, kept deliberately small for this project.

### 3. Observer — `NotificationCenter` + `NotificationListener` (`dtc.core`)

- **Where:** `NotificationCenter` keeps a list of `NotificationListener` objects and calls `onNotification(...)` on each. `TimeCapsuleApp` implements `NotificationListener` and registers itself, so the GUI is told when a capsule is one day from unlocking or ready to open.
- **Why:** The core must announce events without knowing anything about windows or popups. The center only knows the `NotificationListener` interface, so another interface (for example a console) could receive the same notifications without changing the core.

### 4. Prototype — `CapsuleTemplate` + `TemplateRegistry`

- **Where:** `CapsuleTemplate` (`dtc.model`) implements `Cloneable`. `TemplateRegistry` (`dtc.core`) holds ready-made templates such as "Letter to Future Me" and "My Goal", and `cloneTemplate(index)` returns a **clone** of the chosen template.
- **Why:** Starting from a ready template is faster than building one from zero, and cloning protects the original: the user edits the copy freely while the registry's template never changes.

### 5. Decorator — `CapsuleDisplay` and its decorators (`dtc.core`)

- **Where:** `CapsuleDisplay` is the common interface for rendering a capsule as text. `BasicCapsuleDisplay` renders the plain text. `CapsuleDisplayDecorator` wraps another display; `TypeIconDecorator` adds the type icon and name, and `StateBadgeDecorator` adds the state badge and countdown. `CapsuleManager` composes them: `new TypeIconDecorator(new StateBadgeDecorator(new BasicCapsuleDisplay()))`.
- **Why:** Display features can be combined in any order and new ones added as new decorator classes, without modifying `Capsule` or creating a subclass for every combination.

## SOLID principles

### S — Single Responsibility Principle

Each class has one clear job: `Capsule` holds capsule data and state rules, `CapsuleDraft` validates input, `CapsuleFactory` creates capsules, `FileCapsuleRepository` handles file storage, `NotificationCenter` sends notifications, `WelcomeMessages` provides welcome texts, and the `ui` classes only handle windows. `CapsuleManager` is the coordinator that applies the application rules using these classes, so it is the broadest class by design.

### O — Open/Closed Principle

New behavior is added by adding classes, not editing existing ones: a new display feature is a new `CapsuleDisplayDecorator` subclass, and a new notification receiver is a new `NotificationListener` implementation. Existing display and notification code stays untouched.

### L — Liskov Substitution Principle

Every decorator can be used anywhere a `CapsuleDisplay` is expected, including wrapping another decorator, without breaking rendering. This is what makes decorator composition work.

### I — Interface Segregation Principle

The interfaces are small and focused: `NotificationListener` has a single method (`onNotification`), and `CapsuleDisplay` has a single method (`render`). No class is forced to implement methods it does not need.

### D — Dependency Inversion Principle

The core depends on abstractions where it matters most: `NotificationCenter` depends on the `NotificationListener` interface, not on the JavaFX window, and display code depends on the `CapsuleDisplay` interface, not concrete display classes. This is applied partially: `CapsuleManager` still creates its concrete helpers (`CapsuleFactory`, `TemplateRegistry`, `FileCapsuleRepository`) directly instead of receiving them through interfaces, which keeps this student project simple.

## Notes and limitations

- Single-user desktop application; data is stored unencrypted in a local file, and unlock times follow the device clock.
- Notifications are in-app only (no email or push notifications).
- Templates (Prototype) and the decorated text display (Decorator) are implemented in the core; the current GUI focuses on the create / lock / open flow.

## Team

- Mohamed Mahmoud Farouk AbuZaid
- Shahd Hamada Khair Allah Ali
- Manar Ali Hammad Gouda
- Basmala Mohamed Awed Ahmed
- Hager Mohamed Mahmoud Elsayed Abdullah
