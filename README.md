# MyNotes App - Project Documentation & Report

This document provides a comprehensive overview of the **MyNotes** Android application, its features, architecture, and technical implementation.

---

## 1. Project Overview
**MyNotes** is a versatile note-taking application designed for Android. It allows users to create, manage, and secure personal notes with a focus on customization and ease of use. The app follows Material Design 3 guidelines and uses a local SQLite database for persistent storage.

---

## 2. Key Features

### 📝 Note Management
*   **CRUD Operations:** Create, edit, and delete notes.
*   **Categorization:** Organize notes into "Work" or "Personal" categories.
*   **Persistent Storage:** All notes are saved locally using SQLite.

### 🎨 Customization
*   **Background Colors:** Choose from a set of preset colors for each note.
*   **Text Colors:** Customize text color for better visibility or style.
*   **Dark Mode:** A dedicated toggle to switch between Light and Dark themes.

### 🔍 Organization & Search
*   **Category Filtering:** Quick filter chips to view specific categories (All, Work, Personal).
*   **Real-time Search:** Integrated SearchBar to find notes by title or content instantly.
*   **Pinning:** Pin important notes to keep them at the top of the list.

### 🔒 Security
*   **Note Locking:** Secure individual notes with a password (Default: `1234`).
*   **Privacy:** Locked notes hide their content in the main list and require a password to view.

### 🃏 Flashcard Mode
*   **Fullscreen View:** Tapping a note opens a "Flashcard" view—a distraction-free, fullscreen display of the note's content.

---

## 3. Technical Architecture

### Data Layer
*   **`Note.java`**: The core data model. Stores ID, title, content, category, color settings, state (pinned/locked), and timestamps.
*   **`DatabaseHelper.java`**: Manages the SQLite database (`notes_db`). Handles table creation and SQL operations (Insert, Update, Delete, Query).

### UI Layer
*   **`MainActivity.java`**: The primary activity. Manages the lifecycle, initializes UI components (RecyclerView, SearchBar, FAB), and handles user interactions.
*   **`NotesAdapter.java`**: Bridges the data and the UI. It handles the rendering of note items in the RecyclerView and implements sorting logic (Pinned > Date).

### Layouts (XML)
*   `activity_main.xml`: Main screen layout.
*   `note_item.xml`: Design for individual note cards in the list.
*   `dialog_add_note.xml`: Input form for creating/editing notes.
*   `dialog_flashcard.xml`: Immersive fullscreen view for notes.

---

## 4. Implementation Details

*   **Sorting Logic:** Notes are sorted primarily by their "Pinned" status, then secondarily by the "Timestamp" (most recent first).
*   **Search/Filter:** Filtering is performed using Java Streams within the `NotesAdapter`, ensuring a responsive UI.
*   **UI Components:** Utilizes `ExtendedFloatingActionButton`, `SearchBar`, `SearchView`, and `MaterialSwitch` for a modern look and feel.

---

## 5. Summary Report
The **MyNotes** app successfully implements a robust local-first note-taking experience. The combination of categorization, pinning, and locking provides users with significant control over their data organization and privacy. The inclusion of the "Flashcard" mode adds a unique utility for study or presentation of note content.

**Future Roadmap:**
- Integration of Biometric (Fingerprint) lock.
- Cloud backup/sync functionality.
- Support for media attachments (images/audio).
