# Quiz Master - JavaFX Quiz Application

A modern, feature-rich quiz application built with JavaFX that demonstrates CRUD operations with real-time database synchronization.

## Features

### For Students
- **Take Quizzes**: Interactive quiz-taking interface with multiple-choice questions
- **Timer**: Countdown timer for time-limited quizzes
- **Progress Tracking**: Real-time progress indicator
- **Instant Results**: Immediate feedback with score, percentage, and grade
- **Beautiful UI**: Modern, gradient-based interface with smooth animations

### For Administrators
- **Quiz Management**: Create, edit, delete quizzes
- **Question Management**: Add, edit, delete questions with multiple-choice options
- **Live Dashboard**: Real-time statistics showing total quizzes, attempts, and average scores
- **Auto-Refresh**: UI automatically updates every 5 seconds to show latest data
- **Dual-Pane Interface**: Efficient split-pane design for managing quizzes and questions simultaneously

### Technical Features
- **CRUD Operations**: Full Create, Read, Update, Delete functionality
- **Real-time Sync**: Database changes reflect immediately in the UI
- **MariaDB Database**: Robust relational database with auto-initialization
- **Modern Design**: Custom CSS styling with gradient backgrounds
- **Responsive Layout**: Adaptive UI that works at different screen sizes

## Database Schema

### Tables

**quizzes**
- id (INT, PRIMARY KEY, AUTO_INCREMENT)
- title (VARCHAR(255))
- description (TEXT)
- time_limit (INT) - in minutes
- active (TINYINT(1)) - 1 for active, 0 for inactive
- created_at (TIMESTAMP)

**questions**
- id (INT, PRIMARY KEY, AUTO_INCREMENT)
- quiz_id (INT, FOREIGN KEY)
- question_text (TEXT)
- option_a, option_b, option_c, option_d (VARCHAR(500))
- correct_answer (VARCHAR(1)) - A, B, C, or D
- points (INT)

**quiz_attempts**
- id (INT, PRIMARY KEY, AUTO_INCREMENT)
- quiz_id (INT, FOREIGN KEY)
- student_name (VARCHAR(255))
- score (INT)
- total_points (INT)
- attempt_date (TIMESTAMP)
- time_spent (INT) - in seconds

## Setup Instructions

### Prerequisites
- Java JDK 21 or higher
- MariaDB server installed and running
- Gradle (included via wrapper)

### Installation

1. **Clone or download the project**
   ```bash
   cd QuizLab
   ```

2. **Configure the database**

   Edit `src/main/resources/db.properties` with your MariaDB credentials:
   ```properties
   db.driver=org.mariadb.jdbc.Driver
   db.url=jdbc:mariadb://localhost:3306/quizlab
   db.username=root
   db.password=
   ```

3. **Start MariaDB**
   ```bash
   sudo systemctl start mariadb
   ```

4. **Build the project**
   ```bash
   ./gradlew clean build
   ```

5. **Run the application**
   ```bash
   ./gradlew run
   ```

### Using IDE (IntelliJ IDEA)

1. **Import as Gradle Project**
   - Open IntelliJ IDEA
   - File -> Open -> Select `QuizLab` directory
   - Wait for Gradle sync to complete

2. **Run QuizLabApplication.java**
   - Navigate to `src/main/java/com/example/quizlab/QuizLabApplication.java`
   - Right-click -> Run

## How to Use

### Starting the Application

1. **Home Screen**: You'll see three options:
   - **Take a Quiz**: For students to take available quizzes
   - **Admin Panel**: For creating and managing quizzes
   - **Exit**: Close the application

### Admin Panel

1. **Create a Quiz**:
   - Click "+ New Quiz" button
   - Enter quiz title, description, time limit
   - Check "Active" to make it available to students
   - Click "Create"

2. **Add Questions**:
   - Select a quiz from the left panel
   - Click "+ Add Question" in the right panel
   - Enter question text and four options
   - Select correct answer (A, B, C, or D)
   - Set points (default: 1)
   - Click "Add"

3. **Edit/Delete**:
   - Select a quiz or question
   - Click "Edit" to modify or "Delete" to remove

4. **View Dashboard**:
   - Click "Dashboard" button to see statistics
   - View total quizzes, attempts, and average scores
   - See recent quiz attempts in real-time

### Taking a Quiz

1. **Select Quiz**:
   - Click "Take a Quiz" from home screen
   - Enter your name
   - Select a quiz from the list
   - Click "Start"

2. **Answer Questions**:
   - Read each question carefully
   - Select your answer (A, B, C, or D)
   - Use "Next" and "Previous" buttons to navigate
   - Watch the timer in the top-right corner

3. **Submit**:
   - Click "Submit Quiz" when finished
   - Confirm submission
   - View your results immediately

## UI Highlights

- **Gradient Home Screen**: Pink-purple gradient background with modern card design
- **Color-Coded Buttons**:
  - Pink: Primary actions
  - Green: Success/Create actions
  - Red: Delete/Danger actions
  - Blue: Secondary actions
- **Live Timer**: Changes to red when time is running low
- **Hover Effects**: Interactive buttons with shadow and scale effects
- **Split-Pane Admin**: Efficient dual-pane layout for managing content

## Real-Time Features

The application demonstrates real-time database synchronization:

1. **Auto-Refresh**: Admin panel refreshes every 5 seconds
2. **Instant Updates**: Any CRUD operation immediately reflects in the UI
3. **Live Dashboard**: Statistics update in real-time
4. **Recent Attempts**: Shows latest quiz submissions automatically

## Project Structure

```
QuizLab/
├── build.gradle.kts
├── settings.gradle.kts
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── com/
│       │       └── example/
│       │           └── quizlab/
│       │               ├── QuizLabApplication.java
│       │               ├── model/
│       │               │   ├── Quiz.java
│       │               │   ├── Question.java
│       │               │   └── QuizAttempt.java
│       │               ├── database/
│       │               │   ├── DatabaseManager.java
│       │               │   ├── QuizDAO.java
│       │               │   ├── QuestionDAO.java
│       │               │   └── QuizAttemptDAO.java
│       │               ├── controller/
│       │               │   ├── HomeController.java
│       │               │   ├── AdminController.java
│       │               │   └── QuizTakerController.java
│       │               └── util/
│       │                   └── SampleDataLoader.java
│       └── resources/
│           ├── db.properties
│           └── com/example/quizlab/
│               └── css/
│                   └── styles.css
└── README.md
```

## Key Learning Points

This project demonstrates:

1. **CRUD Operations**: Complete implementation of Create, Read, Update, Delete
2. **Database Integration**: MariaDB with JDBC
3. **DAO Pattern**: Clean separation of data access logic
4. **JavaFX Components**: Tables, Forms, Dialogs, Layouts
5. **CSS Styling**: Custom styling for modern UI
6. **Event Handling**: Button clicks, table selection, timers
7. **Real-time Updates**: Auto-refresh and live synchronization
8. **Navigation**: Multi-screen application flow
9. **Java Module System**: Proper module declarations with module-info.java

## Troubleshooting

**Problem**: JavaFX classes not found
- **Solution**: Ensure JavaFX is properly configured. Run with `./gradlew run`.

**Problem**: Database connection error
- **Solution**: Make sure MariaDB is running (`sudo systemctl start mariadb`) and `db.properties` has correct credentials.

**Problem**: CSS not loading
- **Solution**: Verify that `styles.css` is in `src/main/resources/com/example/quizlab/css/`

**Problem**: Gradle build fails
- **Solution**: Ensure Java 21+ is installed. Run `java -version` to check.

## Demonstration Tips

To showcase all features:

1. **Start in Admin Panel**:
   - Create 2-3 sample quizzes
   - Add 5-10 questions to each quiz
   - Show edit and delete functionality

2. **Open Dashboard**:
   - Display statistics (will show 0 initially)

3. **Take a Quiz**:
   - Go back to home
   - Take one of the created quizzes
   - Submit and view results

4. **Return to Dashboard**:
   - Show updated statistics
   - Demonstrate real-time sync

## Future Enhancements

Possible extensions:

- User authentication system
- Quiz categories/tags
- Question bank/randomization
- Image support in questions
- Export results to PDF/Excel
- Multiple quiz types (true/false, fill-in-blank)
- Leaderboard system
- Dark mode theme

## License

This is an educational project. Feel free to use and modify for learning purposes.

## Author

Created as a JavaFX CRUD demonstration project for Java database integration coursework.

---

**Note**: The `quizlab` database and tables will be created automatically in MariaDB when you first run the application. Database credentials are stored in `db.properties` (excluded from version control via `.gitignore`).
