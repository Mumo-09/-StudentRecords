# StudentRecords

An Android application built in Java for managing student records with full CRUD (Create, Read, Update, Delete) capabilities powered by **Firebase Realtime Database**.

---

## 📱 Features

- **Create**: Add new student records with input validation.
- **Read**:
  - Search for a student by Registration Number.
  - View a real-time updating list of all registered students.
- **Update**: Modify details of an existing student record.
- **Delete**: Remove a student record with confirmation dialog.
- **Input Validation**: Ensures valid registration formats (disallows `/` in keys) and valid study year ranges (Years 1–6).

---

## 🛠️ Data Structure

Each student entry contains the following fields:

| Field | Type | Description |
| :--- | :--- | :--- |
| `regNo` | `String` | Unique Registration Number (used as Firebase key) |
| `name` | `String` | Student's Full Name |
| `course` | `String` | Enrolled Course / Major |
| `year` | `int` | Year of study (1–6) |

---

## 🧰 Tech Stack & Prerequisites

- **Language**: Java
- **UI Framework**: Android XML Layouts, AppCompat, Edge-to-Edge window insets
- **Database**: Firebase Realtime Database
- **Build System**: Gradle (Kotlin DSL `build.gradle.kts`)
- **Min SDK**: API level 24 (Android 7.0)
- **Target SDK**: API level 35 (Android 15)

---

## 🚀 Setup & Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/StudentRecords.git
   cd StudentRecords
