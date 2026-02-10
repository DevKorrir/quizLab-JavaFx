# Quick Start Guide - Quiz Master Application

## Running the Application

### Option 1: Using Gradle (Recommended)

```bash
cd QuizLab

# Build the project
./gradlew clean build

# Run the application
./gradlew run
```

### Option 2: Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA
2. Wait for Gradle sync to complete
3. Run `QuizLabApplication.java`

## Prerequisites

- **Java JDK 21** or higher
- **MariaDB** installed and running
- Start MariaDB: `sudo systemctl start mariadb`

## Database Configuration

Edit `src/main/resources/db.properties` with your credentials:
```properties
db.driver=org.mariadb.jdbc.Driver
db.url=jdbc:mariadb://localhost:3306/quizlab
db.username=root
db.password=
```

The application will automatically create the `quizlab` database and tables on first run.

## Loading Sample Data

To quickly test the application with pre-populated quizzes, run the SampleDataLoader:

```bash
# From the project root, after building:
./gradlew run --args="" -PmainClass=com.example.quizlab.util.SampleDataLoader
```

Or use the Admin Panel to create quizzes manually.

This will create:
- 3 sample quizzes (Java, Database, General Knowledge)
- 15 questions across all quizzes

## First-Time User Flow

1. **Start the Application**
   - Run using one of the methods above
   - You'll see the purple gradient home screen

2. **Try Taking a Quiz**
   - Click "Take a Quiz"
   - Enter your name (e.g., "John Doe")
   - Select a quiz from the list
   - Click "Start"
   - Answer questions and submit

3. **Explore Admin Panel**
   - Return to home screen
   - Click "Admin Panel"
   - View existing quizzes and questions
   - Try creating a new quiz
   - Add questions to your quiz

4. **View Dashboard**
   - In Admin Panel, click "Dashboard"
   - See statistics and recent attempts
   - Watch real-time updates

## Testing Real-Time Sync

1. Run the application
2. Go to Admin Panel
3. Note the auto-refresh happens every 5 seconds
4. Create a quiz or add a question
5. Watch it appear in the table immediately
6. Take a quiz
7. Go back to Dashboard to see updated statistics

## Troubleshooting

**Error: "JavaFX runtime components are missing"**
- Make sure you're using `./gradlew run`
- Or configure JavaFX in your IDE properly

**Error: "Failed to connect to MariaDB"**
- Ensure MariaDB is running: `sudo systemctl status mariadb`
- Check credentials in `db.properties`
- Verify MariaDB is listening on port 3306

**Build fails**
- Check Java version: `java -version` (should be 21+)
- Try: `./gradlew clean build --refresh-dependencies`

## Creating Your First Quiz Manually

1. **Open Admin Panel**
2. **Click "+ New Quiz"**
   - Title: "My First Quiz"
   - Description: "Testing the quiz system"
   - Time Limit: 10 minutes
   - Check "Active"
   - Click "Create"

3. **Select Your Quiz** from the left panel

4. **Click "+ Add Question"**
   - Question: "What is 2 + 2?"
   - Option A: "3"
   - Option B: "4"
   - Option C: "5"
   - Option D: "6"
   - Correct Answer: "B"
   - Points: 1
   - Click "Add"

5. **Add More Questions** (repeat step 4)

6. **Test Your Quiz**
   - Go back to home
   - Take your quiz
   - Submit and see results

## UI Design

- **Gradient Backgrounds**: Purple-to-violet gradient on home screen
- **Color-Coded Actions**:
  - Blue for primary actions
  - Green for create/success
  - Red for delete/danger
- **Smooth Animations**: Hover effects with shadows and scaling
- **Clean Layout**: Plenty of white space and rounded corners
- **Live Timer**: Dynamic countdown with color changes
- **Modern Cards**: Elevated stat cards in dashboard
- **Real-time Indicators**: Progress bars and live updates

## Understanding the Dashboard

The dashboard shows:
- **Total Quizzes**: Number of quizzes in the system
- **Total Attempts**: How many times quizzes have been taken
- **Average Score**: Mean percentage across all attempts
- **Recent Attempts Table**: Last 10 quiz submissions with:
  - Student name
  - Score achieved
  - Total possible points
  - Percentage

## Demo Tips for Your Lecturer

### Show CRUD Operations:
1. **CREATE**: Create a new quiz and add questions
2. **READ**: Display quizzes and questions in tables
3. **UPDATE**: Edit an existing quiz or question
4. **DELETE**: Remove a quiz or question

### Show Real-Time Sync:
1. Open Admin Panel
2. Wait for auto-refresh (5 seconds)
3. Create/edit/delete something
4. Point out immediate table update

### Show Database Integration:
1. Close the application
2. Reopen application
3. Show data persistence - all data saved in MariaDB

### Show Complete Flow:
1. Create quiz -> Add questions -> Take quiz -> View results -> Check dashboard

## Project Files Overview

```
QuizLab/
├── build.gradle.kts            # Gradle configuration
├── settings.gradle.kts         # Project settings
├── README.md                   # Full documentation
├── QUICKSTART.md               # This file
└── src/
    └── main/
        ├── java/               # All Java source code
        │   ├── module-info.java
        │   └── com/example/quizlab/
        └── resources/
            ├── db.properties   # Database configuration
            └── com/example/quizlab/css/
                └── styles.css  # UI styling
```

## Next Steps

After getting comfortable with the basics:
1. Try creating different quiz types
2. Experiment with the timer settings
3. Add more sample quizzes
4. Customize the CSS for different colors
5. Extend functionality (see README for ideas)

---

**Have fun with Quiz Master!**
