package studentmanagement;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/** Runs the menu-driven Student Management System. */
public class StudentManagement {
    private final ArrayList<Student> students = new ArrayList<>();
    private final Scanner scanner;
    private static final Path DATA_FILE = Paths.get("students.csv");

    public StudentManagement(Scanner scanner) {
        this.scanner = scanner;
        loadStudents();
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            StudentManagement app = new StudentManagement(scanner);
            app.run();
        }
    }

    /** Repeats the menu until the user chooses to exit. */
    private void run() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInteger("Enter your choice: ");

            // Switch-case keeps each menu action easy to find and understand.
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudent();
                    break;
                case 5:
                    deleteStudent();
                    break;
                case 6:
                    calculateGrade();
                    break;
                case 7:
                    running = false;
                    System.out.println("Thank you for using Student Management System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid menu choice. Please enter a number from 1 to 7.\n");
            }
        }
    }

    private void showMenu() {
        System.out.println("====================================");
        System.out.println("      STUDENT MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Calculate Grade");
        System.out.println("7. Exit");
    }

    private void addStudent() {
        System.out.println("\n--- Add Student ---");
        String studentId = readNonEmpty("Student ID: ");
        if (findStudentById(studentId) != null) {
            System.out.println("A student with that ID already exists. Student was not added.\n");
            return;
        }

        String name = readNonEmpty("Student Name: ");
        int age = readIntegerInRange("Age (1-120): ", 1, 120);
        String department = readNonEmpty("Department: ");
        double marks = readDoubleInRange("Marks (0-100): ", 0, 100);

        Student student = new Student(studentId, name, age, department, marks);
        students.add(student);
        if (saveStudents()) {
            System.out.println("Student added and saved successfully.\n");
        } else {
            students.remove(student);
            System.out.println("Student was not added because the file could not be saved.\n");
        }
    }

    private void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        if (students.isEmpty()) {
            System.out.println("There are no students to display.\n");
            return;
        }

        System.out.printf("%-14s %-22s %-6s %-20s %-8s %-6s%n",
                "STUDENT ID", "NAME", "AGE", "DEPARTMENT", "MARKS", "GRADE");
        System.out.println("-------------------------------------------------------------------------------");
        for (Student student : students) {
            System.out.printf("%-14s %-22s %-6d %-20s %-8.2f %-6s%n",
                    student.getStudentId(), student.getName(), student.getAge(),
                    student.getDepartment(), student.getMarks(), student.getGrade());
        }
        System.out.println();
    }

    private void searchStudent() {
        System.out.println("\n--- Search Student ---");
        String studentId = readNonEmpty("Enter Student ID: ");
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }
        displayStudent(student);
    }

    private void updateStudent() {
        System.out.println("\n--- Update Student ---");
        String studentId = readNonEmpty("Enter Student ID to update: ");
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        String oldName = student.getName();
        int oldAge = student.getAge();
        String oldDepartment = student.getDepartment();
        double oldMarks = student.getMarks();

        student.setName(readNonEmpty("New Student Name: "));
        student.setAge(readIntegerInRange("New Age (1-120): ", 1, 120));
        student.setDepartment(readNonEmpty("New Department: "));
        student.setMarks(readDoubleInRange("New Marks (0-100): ", 0, 100));
        if (saveStudents()) {
            System.out.println("Student updated and saved successfully.\n");
        } else {
            student.setName(oldName);
            student.setAge(oldAge);
            student.setDepartment(oldDepartment);
            student.setMarks(oldMarks);
            System.out.println("Changes were not kept because the file could not be saved.\n");
        }
    }

    private void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        String studentId = readNonEmpty("Enter Student ID to delete: ");
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        students.remove(student);
        if (saveStudents()) {
            System.out.println("Student deleted and file updated successfully.\n");
        } else {
            students.add(student);
            System.out.println("Student was not deleted because the file could not be saved.\n");
        }
    }

    private void calculateGrade() {
        System.out.println("\n--- Calculate Grade ---");
        String studentId = readNonEmpty("Enter Student ID: ");
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        System.out.printf("%s scored %.2f marks. Grade: %s%n%n",
                student.getName(), student.getMarks(), student.getGrade());
    }

    private Student findStudentById(String studentId) {
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(studentId)) {
                return student;
            }
        }
        return null;
    }

    /** Loads student records from the CSV file when the application starts. */
    private void loadStudents() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine && line.equals("studentId,name,age,department,marks")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                try {
                    ArrayList<String> fields = parseCsvLine(line);
                    if (fields.size() != 5) {
                        throw new IllegalArgumentException("Expected 5 fields");
                    }
                    String id = fields.get(0);
                    int age = Integer.parseInt(fields.get(2));
                    double marks = Double.parseDouble(fields.get(4));
                    if (id.isEmpty() || fields.get(1).trim().isEmpty()
                            || fields.get(3).trim().isEmpty()
                            || age < 1 || age > 120 || !Double.isFinite(marks)
                            || marks < 0 || marks > 100 || findStudentById(id) != null) {
                        throw new IllegalArgumentException("Invalid or duplicate student data");
                    }
                    students.add(new Student(id, fields.get(1), age, fields.get(3), marks));
                } catch (IllegalArgumentException exception) {
                    System.out.println("Warning: Skipping invalid row in " + DATA_FILE + ".");
                }
            }
            System.out.println("Loaded " + students.size() + " student record(s) from " + DATA_FILE + ".\n");
        } catch (IOException exception) {
            System.out.println("Could not read " + DATA_FILE + ": " + exception.getMessage());
            System.out.println("Existing file was left unchanged.\n");
        }
    }

    /** Saves all current student records to the CSV file. */
    private boolean saveStudents() {
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8)) {
            writer.write("studentId,name,age,department,marks");
            writer.newLine();
            for (Student student : students) {
                writer.write(toCsvField(student.getStudentId()) + ","
                        + toCsvField(student.getName()) + ","
                        + student.getAge() + ","
                        + toCsvField(student.getDepartment()) + ","
                        + student.getMarks());
                writer.newLine();
            }
            return true;
        } catch (IOException exception) {
            System.out.println("Could not save " + DATA_FILE + ": " + exception.getMessage());
            return false;
        }
    }

    /** Quotes CSV text and escapes quote characters inside a field. */
    private String toCsvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Reads a single CSV row, supporting commas and escaped quotes in text. */
    private ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (current == '"') {
                if (insideQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }
        if (insideQuotes) {
            throw new IllegalArgumentException("Unclosed quote");
        }
        fields.add(field.toString());
        return fields;
    }

    private void displayStudent(Student student) {
        System.out.println("Student ID: " + student.getStudentId());
        System.out.println("Name:       " + student.getName());
        System.out.println("Age:        " + student.getAge());
        System.out.println("Department: " + student.getDepartment());
        System.out.printf("Marks:      %.2f%n", student.getMarks());
        System.out.println("Grade:      " + student.getGrade() + "\n");
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private int readIntegerInRange(String prompt, int minimum, int maximum) {
        while (true) {
            int value = readInteger(prompt);
            if (value >= minimum && value <= maximum) {
                return value;
            }
            System.out.printf("Enter a number from %d to %d.%n", minimum, maximum);
        }
    }

    private double readDoubleInRange(String prompt, double minimum, double maximum) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Show the same helpful message for text and out-of-range numbers.
            }
            System.out.printf("Enter a number from %.0f to %.0f.%n", minimum, maximum);
        }
    }
}
