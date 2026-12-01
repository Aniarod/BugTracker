
# BugTracker

An offline-first Android application for reporting, managing, and synchronizing software issues.

## Project Overview

BugTracker was developed as an academic project for CS 4405 – Mobile Applications at the University of the People.

The application combines local data persistence, remote synchronization, lifecycle-aware state management, and Git version control.

## Features

- Create, read, update, and delete issues (CRUD).
- Assign issue priorities: Low, Medium, and High.
- Manage issue statuses: Open, In Progress, and Closed.
- Store issues locally using Room Database.
- Create and manage issues without an internet connection.
- Automatically synchronize pending changes with Firebase.
- Handle synchronization failures and retry limits.
- Preserve unfinished forms during application lifecycle changes.
- Display synchronization status: PENDING or SYNCED.

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | User interface |
| Room | Local database |
| SQLite | Local data storage |
| Retrofit | REST API communication |
| Firebase Realtime Database | Remote data storage |
| Firebase Authentication | Anonymous authentication |
| WorkManager | Background synchronization |
| ViewModel | Lifecycle-aware state management |
| Git and GitHub | Version control |

## Application Architecture

The application separates user interface, data persistence, networking, and background synchronization responsibilities.

- UI Layer: Jetpack Compose and ViewModel.
- Data Layer: Room, DAO, and Repository.
- Network Layer: Retrofit and Firebase REST APIs.
- Synchronization Layer: WorkManager.

## Installation

1. Clone the repository:

   git clone https://github.com/Aniarod/BugTracker.git

2. Open the project in Android Studio.
3. Configure a Firebase project with Realtime Database and Anonymous Authentication.
4. Configure the required Firebase properties in the local project configuration.
5. Synchronize Gradle dependencies.
6. Run the application on an Android device or emulator.

Local configuration files and private credentials must not be committed to GitHub.

## Testing

The application was manually tested on a physical Android device.

Testing included:

- Issue creation, editing, and deletion.
- Offline issue creation.
- Synchronization after restoring internet connectivity.
- Remote data verification through Firebase.
- Draft preservation when switching between applications.
- Successful synchronization after the retry-handling hotfix.

## Git Workflow

The project uses the following branches:

- main
- feature/room-database
- feature/remote-sync
- hotfix/sync-retry

## Version

v1.0.0 – Initial functional release.

## Author

Arleen Stefania Rodriguez Huamani

Computer Science Student  
University of the People

## Academic Purpose

Developed for CS 4405 – Mobile Applications.
