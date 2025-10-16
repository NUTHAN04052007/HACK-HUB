# HackHub Compilation Guide

## Overview
HackHub consists of two main components:
1. **Console Application** - Core functionality accessible via command line
2. **GUI Application** - JavaFX-based graphical user interface

## Console Application (Recommended for Quick Start)

### Prerequisites
- Java 17 or higher
- No additional dependencies required

### Compilation
Use the provided compilation script:
```bash
# Windows
.\compile-console.bat

# Manual compilation (cross-platform)
javac -cp "target/classes" -d "target/classes" src/main/java/com/hackathonfinder/model/*.java
javac -cp "target/classes" -d "target/classes" src/main/java/com/hackathonfinder/service/DatabaseService.java src/main/java/com/hackathonfinder/service/GoogleAuthService.java
javac -cp "target/classes" -d "target/classes" src/main/java/com/hackathonfinder/SimpleLauncher.java
```

### Running
```bash
java -cp "target/classes" com.hackathonfinder.SimpleLauncher
```

## GUI Application (Full Features)

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- JavaFX 19.0.2.1 (automatically managed by Maven)

### Compilation
```bash
mvn clean compile
```

### Running
```bash
mvn javafx:run
```

## Current Status

### ✅ Working Components
- Console application (SimpleLauncher)
- Core model classes (User, Hackathon, UserHackathon, HackathonResult)
- Database service (SQLite integration)
- Google OAuth service
- All method name mismatches fixed

### ⚠️ Known Issues
- GUI components require JavaFX runtime environment
- NotificationService has JavaFX dependencies (Platform, ButtonType)
- Maven not available in current environment

### 🔧 Recent Fixes Applied
1. Fixed `hackathon.getName()` → `hackathon.getTitle()` across all files
2. Fixed DatabaseService mapping issues:
   - `setName()` → `setTitle()`
   - `setPrizePool(String)` → `setPrizeAmount(BigDecimal)`
   - `setOnline()` → `setIsOnline()`
   - `setStudentOnly()` → `setIsStudentOnly()`
   - Fixed UserHackathon Status enum conversion
3. Removed SLF4J logging dependency for console mode
4. Created console-only compilation script

## Troubleshooting

### JavaFX Not Found Errors
If you see errors like "package javafx.application does not exist":
1. Ensure Maven is installed
2. Use `mvn clean compile` instead of direct javac
3. For console-only usage, use the provided compilation script

### Database Issues
- SQLite database is created automatically on first run
- Sample data includes 2 users and 3 hackathons
- Database file: `hackathon_finder.db`

## Development Notes
- The application supports both console and GUI modes
- Console mode provides full core functionality
- GUI mode offers enhanced user experience with charts and visual components
- All core business logic is independent of UI framework