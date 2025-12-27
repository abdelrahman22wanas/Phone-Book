# Phone Book Application

A modern JavaFX-based contact management application with a polished GUI, dark/light theme support, and comprehensive validation.

## Overview

This project extends a basic console-based phone book into a full-featured desktop application using **JavaFX**. It provides an intuitive interface for managing contacts with a rich user experience, including animations, real-time filtering, and input validation.

## Features

### Core Functionality
- **Add Contacts**: Create new contacts with name, phone, email, and address.
- **Edit Contacts**: Update existing contact details.
- **Delete Contacts**: Remove contacts with a confirmation dialog.
- **Search & Filter**: Real-time filtering across all fields (name, phone, email, address).
- **Persistent Storage**: All changes are synced to the underlying `Main.contacts` ArrayList.

### User Interface
- **TableView**: Sortable columns for all contact fields with responsive layout.
- **Split Layout**: Table view on the left (60%), form on the right (40%).
- **Context Menu**: Right-click on rows for quick edit/delete actions.
- **Double-Click**: Double-click table rows to load contact into the form.
- **Status Bar**: Real-time feedback on actions and filter results.

### Visual Enhancements
- **Colored Buttons**:
  - Add: Green (#2ecc71)
  - Edit: Purple (#9b59b6)
  - Update: Blue (#3498db)
  - Delete: Red (#e74c3c)
  - Clear: Gray (#95a5a6)
  - Search: Purple (#8e44ad)
  - Reset: Orange (#f39c12)
  - Theme Toggle: Dark Gray (#34495e)
- **Hover Animations**: Smooth scale-up (1.06x) and drop-shadow effects on button hover.
- **Rounded Corners**: 6px border-radius on all buttons for modern aesthetics.

### Theme Support
- **Light Theme**: Clean white/blue gradient with readable dark text.
  - Top bar: Linear gradient (#f0f4ff → #ffffff)
  - Form: White background with light border
  - Table: White with dark text
  - Status bar: Light blue background
- **Dark Theme**: Professional dark colors for reduced eye strain.
  - Top bar: Dark gradient (#2d2d2d → #3d3d3d)
  - Form: Dark gray (#2d2d2d) with light borders
  - Table: Dark background with light text
  - Status bar: Very dark background (#2a2a2a)
- **Toggle Button**: "🌙 Dark" / "☀️ Light" in the top-right to switch themes.

### Input Validation
- **Name**: Required field.
- **Phone**: Required, must be at least 5 characters, allows digits, `+`, `()`, `-`, and spaces.
- **Email**: Optional; if provided, must match valid email pattern.
- **Validation Feedback**: 
  - Invalid fields highlighted with red border and error background.
  - Alert dialog displays all validation errors.
  - Clear status messages.

### Keyboard Shortcuts
- `Ctrl+N`: Create new contact.
- `Ctrl+F`: Focus search field.
- `Delete`: Delete selected contact.

## Project Structure

```
phone_Book/
├── src/
│   ├── Main.java              # Console UI (original); stores contacts in static ArrayList
│   └── PhoneBookFX.java        # JavaFX GUI application
├── javafx-sdk-25.0.1/          # JavaFX SDK (local copy)
│   └── lib/                    # JavaFX module JARs
├── pom.xml                     # Maven build configuration
├── .vscode/
│   ├── settings.json           # VS Code JavaFX & module-path settings
│   └── launch.json             # Debug configuration
├── target/                     # Build output (after `mvn package`)
│   ├── classes/                # Compiled .class files
│   └── phone-book-1.0.0.jar    # Packaged JAR
└── README.md                   # This file
```

## Technology Stack

- **Language**: Java 22
- **UI Framework**: JavaFX 25.0.1
- **Build Tool**: Apache Maven 3.11.0
- **JavaFX Plugins**:
  - `javafx-maven-plugin` (0.0.8): For easy run with module-path setup.
  - `build-helper-maven-plugin` (3.5.0): To include custom `src/` directory.

## Prerequisites

- **Java 22+** (or adjust `<java.version>` in `pom.xml` if using a different JDK)
- **Maven 3.6+**
- **JavaFX SDK 25.0.1** (included in workspace at `javafx-sdk-25.0.1/`)

## Build & Run

### Build with Maven
```powershell
mvn clean package
```

### Run with Maven (Recommended)
```powershell
mvn javafx:run -DmainClass=PhoneBookFX
```

### Run from Command Line
```powershell
java --module-path "d:\Important\phone_Book\javafx-sdk-25.0.1\lib" `
  --add-modules javafx.controls,javafx.graphics `
  -cp "d:\Important\phone_Book\target\classes" `
  PhoneBookFX
```

### Run from VS Code
1. Open **Run and Debug** (Ctrl+Shift+D).
2. Select **"Launch PhoneBookFX"** from the dropdown.
3. Click the green play button or press F5.

## Key Implementation Details

### Contact Model
A nested `Contact` class uses `SimpleStringProperty` for reactive binding to the TableView:
```java
static class Contact {
    final SimpleStringProperty name = new SimpleStringProperty("");
    final SimpleStringProperty phone = new SimpleStringProperty("");
    final SimpleStringProperty email = new SimpleStringProperty("");
    final SimpleStringProperty address = new SimpleStringProperty("");
    // ...
}
```

### Data Sync
- **syncFromMain()**: Converts the static `Main.contacts` ArrayList into observable `contactsFX`.
- **syncToMain()**: Converts `contactsFX` back to `Main.contacts` after add/update/delete.

### Filtering & Sorting
- Uses `FilteredList<Contact>` for live search filtering.
- Uses `SortedList<Contact>` bound to table's comparator for column sorting.
- Filter predicate matches against all fields (case-insensitive for name/email/address).

### Validation
- Regex patterns:
  - Phone: `[+0-9()\\s\\-]{5,}` (at least 5 chars, digits, `+`, `()`, `-`, spaces)
  - Email: `^[^@\\n]+@[^@\\n]+\\.[^@\\n]+$` (basic email pattern)
- Invalid fields are highlighted with a red border and semi-transparent error background.
- Errors are displayed in an Alert dialog.

### Theme System
- **applyLightTheme()** / **applyDarkTheme()**: Update styles for `root`, `topBar`, `form`, `statusArea`, and `table`.
- Theme state persists during the application session (not saved between runs).

## Changes Made

### From Console to GUI
1. **Replaced Console I/O** with JavaFX UI components (TextField, Button, TableView, etc.).
2. **Added TableView** with 4 sortable columns (Name, Phone, Email, Address).
3. **Added Form Panel** for adding/editing contacts on the right side.
4. **Added Search Bar** at the top with real-time filtering.
5. **Added Status Bar** at the bottom for user feedback.

### Visual & UX Improvements
1. **Color-Coded Buttons**: Each action button has a distinct color for quick visual recognition.
2. **Hover Animations**: Smooth scale and drop-shadow effects for interactivity.
3. **Keyboard Shortcuts**: Ctrl+N, Ctrl+F, Delete for faster workflows.
4. **Context Menu**: Right-click on table rows for quick actions.
5. **Double-Click Loading**: Double-click to load a contact into the form.
6. **Responsive Layout**: SplitPane divider allows resizing between table and form.

### Theme Support
1. **Dark/Light Toggle**: "🌙 Dark" button in the top-right corner switches themes.
2. **Comprehensive Styling**: All components (buttons, table, form, status bar) adapt to the selected theme.
3. **Color Consistency**: Professional gradients and contrasting text for readability.

### Input Validation
1. **Field-Level Validation**: Name and phone are required; email is optional but validated if provided.
2. **Visual Feedback**: Invalid fields are highlighted with a red border and error styling.
3. **Error Alerts**: Validation errors are displayed in a dialog before adding/updating.

### Code Quality
1. **Fixed Regex Escaping**: Corrected Java string escape sequences (`\\s`, `\\-`, `\\n`) for proper pattern matching.
2. **Added showAlert() Method**: Centralized alert dialog creation.
3. **Separation of Concerns**: Validation, styling, theming, and data syncing are in separate methods.

## Configuration Files

### pom.xml
Configures Maven to:
- Set Java 22 as the target version.
- Include JavaFX 25.0.1 dependencies with Windows classifier.
- Use the `build-helper-maven-plugin` to include the `src/` directory (non-standard layout).
- Use the `javafx-maven-plugin` to run with proper module-path configuration.

### .vscode/settings.json
Configures VS Code to:
- Add JavaFX SDK JARs to the referenced libraries.
- Set module-path and add-modules for debug sessions.

### .vscode/launch.json
Provides a debug configuration to:
- Launch `PhoneBookFX` with proper VM arguments (`--module-path`, `--add-modules`).

## Future Enhancements

- **Persistent Storage**: Save/load contacts from a JSON or SQLite database.
- **Contact Groups**: Organize contacts into categories (work, personal, etc.).
- **Export**: Export contacts to CSV or vCard format.
- **Import**: Import contacts from external files.
- **Phone Number Formatting**: Auto-format phone numbers with separators.
- **Contact Photos**: Add profile pictures for each contact.
- **Duplicate Detection**: Warn before adding duplicate phone numbers.
- **Undo/Redo**: Support for undoing recent actions.

## Troubleshooting

### Build Fails with "Cannot Find Symbol"
- Ensure the JavaFX SDK is present at `javafx-sdk-25.0.1/` in the workspace root.
- Verify `pom.xml` references the correct JavaFX version.

### Application Won't Run
- Verify Java 22+ is installed: `java -version`.
- Ensure Maven is available: `mvn -version`.
- Try building and running separately:
  ```powershell
  mvn clean package
  mvn javafx:run -DmainClass=PhoneBookFX
  ```

### Module-Path Issues
- Check that `.vscode/launch.json` has the correct path to `javafx-sdk-25.0.1/lib`.
- Adjust paths if the JavaFX SDK is in a different location.

## License

This project is part of a personal phone book management system. Feel free to extend and modify as needed.

---

**Author**: Created as an enhanced version of a console-based phone book.  
**Last Updated**: December 27, 2025  
**Version**: 1.0.0
