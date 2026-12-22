# Student Management System

A beginner-friendly Java console project. Student objects are managed in an `ArrayList` and saved to a local CSV file; no database or external libraries are used.

## Requirements

- Install a JDK (Java Development Kit). The Windows launcher looks for Java on `PATH` or in the standard Eclipse Temurin installation folder.
- In VS Code, open this project folder.

## Run in VS Code (Windows)

Open the integrated terminal with **Terminal > New Terminal**. At the PowerShell prompt in the project folder, run `.\run.bat`. The launcher compiles the Java files and starts the menu. If the menu does not appear, make sure a JDK is installed.

When the program shows **Enter your choice:**, enter a number from 1 to 7 and follow the prompts. Choose **7** to exit.

## Features

- Add students with unique IDs; names and departments cannot be blank.
- View, search, update, and delete student records.
- Validate age (1-120), marks (0-100), and menu input.
- Calculate grades: 90-100 A+, 80-89 A, 70-79 B, 60-69 C, 50-59 D, below 50 Fail.

Student records are saved in `students.csv` in the project folder. The app loads this file when it starts and saves changes after adding, updating, or deleting a student, so records remain after exit. The CSV file is created automatically.

## Sample console output

```text
====================================
      STUDENT MANAGEMENT SYSTEM
====================================
1. Add Student
2. View All Students
3. Search Student
4. Update Student
5. Delete Student
6. Calculate Grade
7. Exit
Enter your choice: 1
--- Add Student ---
Student ID: S101
Student Name: Alex
Age (1-120): 20
Department: Computer Science
Marks (0-100): 92
Student added successfully.
```
