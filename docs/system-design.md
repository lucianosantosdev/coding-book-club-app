# System Design — Technical Book Clubs

High-level view of the system, based on the decisions in [CLAUDE.md](../CLAUDE.md#general-technical-architecture).
The open decisions there (DI, local DB, Firebase SDK, book API, code runner) are shown as **TBD**. This is the
system shape, not the module design.

## 1. System context

```mermaid
flowchart LR
    member(["Member / Moderator / Owner"])

    subgraph Devices["Mobile devices"]
        android["Android app<br/>androidApp"]
        ios["iOS app<br/>iosApp host"]
    end

    subgraph Firebase["Firebase — production project"]
        auth["Firebase Auth<br/>email · Google · Apple"]
        firestore[("Cloud Firestore<br/>clubs · books · progress<br/>threads · notes · meetings")]
        storage[("Cloud Storage<br/>avatars · covers · attachments")]
        functions["Cloud Functions<br/>TypeScript"]
        scheduler["Scheduled Functions<br/>reminders"]
        fcm["Cloud Messaging<br/>push"]
    end

    subgraph External["External services"]
        books["Book catalogue API<br/>Open Library / Google Books — TBD"]
        video["Video platforms<br/>Meet · Zoom · Discord"]
        runner["Sandboxed code runner<br/>Piston / Judge0 — TBD · Later"]
    end

    calendar["Device calendar"]

    member --> android
    member --> ios

    android & ios -->|"sign in"| auth
    android & ios <-->|"realtime listeners<br/>offline cache"| firestore
    android & ios -->|"upload / download"| storage
    android & ios -->|"callable functions"| functions
    android & ios -->|"search books"| books
    android & ios -->|"open meeting link"| video
    android & ios -->|"add event"| calendar

    firestore -->|"document triggers"| functions
    functions -->|"aggregates · roles · invites"| firestore
    scheduler -->|"deadlines · meetings"| functions
    functions -->|"send push"| fcm
    fcm -->|"notification + deep link"| android & ios
    functions -.->|"run snippet — Later"| runner
    auth -->|"user deleted trigger"| functions
```

**Trust boundary:** clients read and write their own data directly in Firestore/Storage, and **security rules**
enforce membership, roles and private-club visibility. Anything that changes other users' data or must not be
forged goes through **Cloud Functions**. That covers group progress aggregates, role changes, invite and
join-request approval, notification fan-out, moderation and account-deletion cleanup.

## 2. App internals (shared KMP code)

```mermaid
flowchart TB
    subgraph Hosts["Platform hosts"]
        mainActivity["Android · MainActivity"]
        mainVC["iOS · MainViewController"]
    end

    subgraph Shared["shared — Kotlin Multiplatform"]
        subgraph UI["UI layer — Compose Multiplatform"]
            screens["Screens<br/>clubs · book · progress · discussions · meetings"]
            vms["ViewModels<br/>UI state + intents"]
        end
        subgraph Domain["Domain layer — pure Kotlin"]
            usecases["Use cases"]
            models["Models<br/>Club · Membership · Book · ReadingPlan<br/>Progress · Thread · Post · Snippet · Note · Meeting"]
            repoApi["Repository interfaces"]
        end
        subgraph Data["Data layer"]
            repoImpl["Repository implementations"]
            remote["Remote sources<br/>Firebase SDK — TBD · Ktor for book API"]
            local[("Local cache<br/>Firestore offline — Room/SQLDelight TBD")]
        end
        platform["Platform services · expect/actual<br/>push token · calendar · share · deep links"]
    end

    mainActivity --> screens
    mainVC --> screens
    screens <--> vms
    vms --> usecases
    usecases --> models
    usecases --> repoApi
    repoImpl -.->|implements| repoApi
    repoImpl --> remote
    repoImpl --> local
    vms --> platform
```

UI state flows one way: **intent → ViewModel → use case → repository → Flow of data → UI state**.

## 3. Key flows

### 3.1 Join a club with an invite link

```mermaid
sequenceDiagram
    actor U as Reader
    participant App
    participant Fn as Cloud Functions
    participant DB as Firestore
    participant FCM

    U->>App: Opens invite link (deep link)
    App->>DB: Read club preview
    U->>App: Tap "Join"
    App->>Fn: joinClub(clubId, inviteCode)
    Fn->>DB: Validate code, club visibility
    alt Valid invite or public club
        Fn->>DB: Create membership (role = member)
        Fn-->>App: Joined
    else Private club without invite
        Fn->>DB: Create join request
        Fn->>FCM: Notify moderators
        Fn-->>App: Request pending
    end
    DB-->>App: Realtime update of my clubs
```

### 3.2 Update progress → group aggregate → reminder

```mermaid
sequenceDiagram
    actor M as Member
    participant App
    participant DB as Firestore
    participant Fn as Cloud Functions
    participant Sch as Scheduler
    participant FCM

    M->>App: Mark chapter as read
    App->>DB: Write my progress (queued if offline)
    DB->>Fn: onWrite trigger
    Fn->>DB: Recompute club progress aggregate
    DB-->>App: Group progress updates in realtime
    Sch->>Fn: Daily deadline check
    Fn->>DB: Find members behind the next milestone
    Fn->>FCM: Send reminder to those members
    FCM-->>M: "2 days left for chapters 4–5"
```

### 3.3 Chapter discussion with spoiler protection

```mermaid
sequenceDiagram
    actor M as Member
    participant App
    participant DB as Firestore
    participant Fn as Cloud Functions
    participant FCM

    M->>App: Open chapter 6 threads
    App->>DB: Listen to threads for chapter 6
    App->>App: Chapter 6 beyond my progress → blur
    M->>App: Post reply with a code snippet
    App->>DB: Write post
    DB->>Fn: onCreate trigger
    Fn->>FCM: Notify thread participants (per-club settings)
```

### 3.4 Meeting reminder

```mermaid
sequenceDiagram
    actor Mod as Moderator
    participant App
    participant DB as Firestore
    participant Sch as Scheduler
    participant Fn as Cloud Functions
    participant FCM

    Mod->>App: Schedule weekly meeting + video link + chapters
    App->>DB: Write meeting (UTC, recurrence rule)
    Sch->>Fn: Every few minutes
    Fn->>DB: Meetings starting soon
    Fn->>FCM: Remind members who did not decline
    FCM-->>App: Notification → deep link to meeting
    App->>App: "Join" opens the external video link
```

## 4. Environments

| | Local development | Production |
|---|---|---|
| Firebase | Local Emulator Suite (`firebase emulators:start`) | Single project `technical-book-clubs` (no staging) |
| Config files | contributor's own config, or the placeholder `google-services.json.example` | `google-services.json` / `GoogleService-Info.plist`, **not committed** |
| Rules & indexes | loaded by the emulators from `firebase/` | `firebase deploy --only firestore,storage` (maintainers) |
| Functions deploy | emulators | CI on release tag (later) |
