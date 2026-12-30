package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Update these values to match your local MySQL configuration.
        final String URL = "jdbc:mysql://localhost:3306/campus_placement";
        final String DB_USER = "root";
        final String DB_PASSWORD = "7671031168Sandhy@";

        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to Campus Placement database.");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            System.out.println("Check MySQL is running, schema.sql is executed, and DB credentials are correct.");
            sc.close();
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n========== CAMPUS PLACEMENT MANAGEMENT SYSTEM ==========");
            System.out.println("1. Register student");
            System.out.println("2. Admin menu");
            System.out.println("3. Student menu");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            String mainInput = sc.nextLine().trim();

            int mainChoice;
            try {
                mainChoice = Integer.parseInt(mainInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Enter a number.");
                continue;
            }

            switch (mainChoice) {
                case 1 -> {
                    String studentName;
                    do {
                        System.out.print("Enter student name: ");
                        studentName = sc.nextLine().trim();
                        if (studentName.isBlank()) System.out.println("Name cannot be blank.");
                    } while (studentName.isBlank());

                    String department;
                    do {
                        System.out.print("Enter department: ");
                        department = sc.nextLine().trim();
                        if (department.isBlank()) System.out.println("Department cannot be blank.");
                    } while (department.isBlank());

                    int[] marks = new int[6];
                    boolean marksValid = true;
                    for (int i = 0; i < marks.length; i++) {
                        while (true) {
                            System.out.print("Enter semester " + (i + 1) + " percentage (0-100): ");
                            String markInput = sc.nextLine().trim();
                            try {
                                int mark = Integer.parseInt(markInput);
                                if (mark < 0 || mark > 100) {
                                    System.out.println("Mark must be between 0 and 100.");
                                } else {
                                    marks[i] = mark;
                                    break;
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Enter a valid integer mark.");
                            }
                        }
                    }

                    double average = 0.0;
                    for (int mark : marks) average += mark;
                    average /= 6.0;

                    System.out.print("Enter skills separated by commas (example: Java, SQL, HTML): ");
                    String skillLine = sc.nextLine();
                    Set<String> skills = new LinkedHashSet<>();
                    for (String skill : skillLine.split(",")) {
                        String cleaned = skill.trim().toUpperCase(Locale.ROOT);
                        if (!cleaned.isBlank()) skills.add(cleaned);
                    }

                    int generatedStudentId = -1;
                    try {
                        connection.setAutoCommit(false);

                        String studentSql = "INSERT INTO students(student_name, department) VALUES (?, ?)";
                        try (PreparedStatement ps = connection.prepareStatement(studentSql, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, studentName);
                            ps.setString(2, department);
                            ps.executeUpdate();
                            try (ResultSet keys = ps.getGeneratedKeys()) {
                                if (!keys.next()) throw new SQLException("Student ID was not generated.");
                                generatedStudentId = keys.getInt(1);
                            }
                        }

                        String marksSql = "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)";
                        try (PreparedStatement ps = connection.prepareStatement(marksSql)) {
                            for (int i = 0; i < marks.length; i++) {
                                ps.setInt(1, generatedStudentId);
                                ps.setInt(2, i + 1);
                                ps.setInt(3, marks[i]);
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }

                        if (!skills.isEmpty()) {
                            String skillsSql = "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";
                            try (PreparedStatement ps = connection.prepareStatement(skillsSql)) {
                                for (String skill : skills) {
                                    ps.setInt(1, generatedStudentId);
                                    ps.setString(2, skill);
                                    ps.addBatch();
                                }
                                ps.executeBatch();
                            }
                        }

                        connection.commit();
                        System.out.printf(Locale.ROOT, "Registration successful. Student ID: %d | Average: %.2f%%%n",
                                generatedStudentId, average);
                    } catch (SQLException e) {
                        try {
                            connection.rollback();
                        } catch (SQLException rollbackError) {
                            System.out.println("Rollback failed: " + rollbackError.getMessage());
                        }
                        System.out.println("Registration failed. No partial student data was saved: " + e.getMessage());
                    } finally {
                        try {
                            connection.setAutoCommit(true);
                        } catch (SQLException e) {
                            System.out.println("Could not restore auto-commit: " + e.getMessage());
                        }
                    }
                }

                case 2 -> {
                    boolean adminRunning = true;
                    while (adminRunning) {
                        System.out.println("\n---------------- ADMIN MENU ----------------");
                        System.out.println("Admin ID: 0 | Name: College Admin");
                        System.out.println("1. View all students");
                        System.out.println("2. Add a job");
                        System.out.println("3. View all jobs");
                        System.out.println("4. View all applications");
                        System.out.println("5. Update application status");
                        System.out.println("6. View reports");
                        System.out.println("0. Back to main menu");
                        System.out.print("Enter choice: ");
                        String adminInput = sc.nextLine().trim();
                        int adminChoice;
                        try {
                            adminChoice = Integer.parseInt(adminInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid choice. Enter a number.");
                            continue;
                        }

                        switch (adminChoice) {
                            case 1 -> {
                                String sql = "SELECT student_id, student_name, department FROM students ORDER BY student_id";
                                try (PreparedStatement ps = connection.prepareStatement(sql);
                                     ResultSet rs = ps.executeQuery()) {
                                    boolean found = false;
                                    while (rs.next()) {
                                        found = true;
                                        int sid = rs.getInt("student_id");
                                        System.out.println("\nStudent ID: " + sid);
                                        System.out.println("Name: " + rs.getString("student_name"));
                                        System.out.println("Department: " + rs.getString("department"));

                                        try (PreparedStatement marksPs = connection.prepareStatement(
                                                "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id = ? ORDER BY semester_no")) {
                                            marksPs.setInt(1, sid);
                                            try (ResultSet marksRs = marksPs.executeQuery()) {
                                                System.out.print("Semester marks: ");
                                                while (marksRs.next()) {
                                                    System.out.print("S" + marksRs.getInt("semester_no") + "="
                                                            + marksRs.getInt("percentage") + "% ");
                                                }
                                            }
                                        }

                                        double avg = 0;
                                        try (PreparedStatement avgPs = connection.prepareStatement(
                                                "SELECT AVG(percentage) AS average_percentage FROM student_semester_marks WHERE student_id = ?")) {
                                            avgPs.setInt(1, sid);
                                            try (ResultSet avgRs = avgPs.executeQuery()) {
                                                if (avgRs.next()) avg = avgRs.getDouble("average_percentage");
                                            }
                                        }
                                        System.out.printf(Locale.ROOT, "%nAverage: %.2f%%%nSkills: ", avg);

                                        try (PreparedStatement skillsPs = connection.prepareStatement(
                                                "SELECT skill_name FROM student_skills WHERE student_id = ? ORDER BY skill_name")) {
                                            skillsPs.setInt(1, sid);
                                            try (ResultSet skillsRs = skillsPs.executeQuery()) {
                                                boolean hasSkill = false;
                                                while (skillsRs.next()) {
                                                    if (hasSkill) System.out.print(", ");
                                                    System.out.print(skillsRs.getString("skill_name"));
                                                    hasSkill = true;
                                                }
                                                if (!hasSkill) System.out.print("No skills listed");
                                            }
                                        }
                                        System.out.println();
                                    }
                                    if (!found) System.out.println("No records found.");
                                } catch (SQLException e) {
                                    System.out.println("Unable to retrieve students: " + e.getMessage());
                                }
                            }
                            case 2 -> {
                                String company;
                                do {
                                    System.out.print("Enter company name: ");
                                    company = sc.nextLine().trim();
                                    if (company.isBlank()) System.out.println("Company name cannot be blank.");
                                } while (company.isBlank());

                                String title;
                                do {
                                    System.out.print("Enter job title: ");
                                    title = sc.nextLine().trim();
                                    if (title.isBlank()) System.out.println("Job title cannot be blank.");
                                } while (title.isBlank());

                                double minimum;
                                while (true) {
                                    System.out.print("Enter minimum average percentage (0-100): ");
                                    try {
                                        minimum = Double.parseDouble(sc.nextLine().trim());
                                        if (minimum < 0 || minimum > 100) {
                                            System.out.println("Percentage must be between 0 and 100.");
                                        } else break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid numeric percentage.");
                                    }
                                }

                                String sql = "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)";
                                try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                                    ps.setString(1, company);
                                    ps.setString(2, title);
                                    ps.setDouble(3, minimum);
                                    ps.executeUpdate();
                                    try (ResultSet keys = ps.getGeneratedKeys()) {
                                        if (keys.next()) System.out.println("Job added successfully. Job ID: " + keys.getInt(1));
                                        else System.out.println("Job was inserted, but generated ID could not be read.");
                                    }
                                } catch (SQLException e) {
                                    System.out.println("Could not add job: " + e.getMessage());
                                }
                            }
                            case 3 -> {
                                String sql = "SELECT job_id, company_name, job_title, min_percentage FROM jobs ORDER BY job_id";
                                try (PreparedStatement ps = connection.prepareStatement(sql);
                                     ResultSet rs = ps.executeQuery()) {
                                    boolean found = false;
                                    System.out.println("\nJOB LIST");
                                    while (rs.next()) {
                                        found = true;
                                        System.out.printf(Locale.ROOT, "ID: %d | Company: %s | Title: %s | Minimum: %.2f%%%n",
                                                rs.getInt("job_id"), rs.getString("company_name"),
                                                rs.getString("job_title"), rs.getDouble("min_percentage"));
                                    }
                                    if (!found) System.out.println("No records found.");
                                } catch (SQLException e) {
                                    System.out.println("Unable to retrieve jobs: " + e.getMessage());
                                }
                            }
                            case 4 -> {
                                String sql = """
                                        SELECT a.application_id, a.student_id, s.student_name,
                                               a.job_id, j.company_name, j.job_title,
                                               a.application_status, a.applied_at
                                        FROM job_applications a
                                        JOIN students s ON s.student_id = a.student_id
                                        JOIN jobs j ON j.job_id = a.job_id
                                        ORDER BY a.application_id
                                        """;
                                try (PreparedStatement ps = connection.prepareStatement(sql);
                                     ResultSet rs = ps.executeQuery()) {
                                    boolean found = false;
                                    while (rs.next()) {
                                        found = true;
                                        System.out.printf("Application ID: %d | Student: %d - %s | Job: %d - %s, %s | Status: %s | Applied: %s%n",
                                                rs.getInt("application_id"), rs.getInt("student_id"),
                                                rs.getString("student_name"), rs.getInt("job_id"),
                                                rs.getString("company_name"), rs.getString("job_title"),
                                                rs.getString("application_status"), rs.getTimestamp("applied_at"));
                                    }
                                    if (!found) System.out.println("No records found.");
                                } catch (SQLException e) {
                                    System.out.println("Unable to retrieve applications: " + e.getMessage());
                                }
                            }
                            case 5 -> {
                                int applicationId;
                                while (true) {
                                    System.out.print("Enter application ID: ");
                                    try {
                                        applicationId = Integer.parseInt(sc.nextLine().trim());
                                        if (applicationId <= 0) System.out.println("Application ID must be positive.");
                                        else break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid application ID.");
                                    }
                                }

                                String newStatus;
                                while (true) {
                                    System.out.print("Enter new status (SELECTED/REJECTED): ");
                                    newStatus = sc.nextLine().trim().toUpperCase(Locale.ROOT);
                                    if (newStatus.equals("SELECTED") || newStatus.equals("REJECTED")) break;
                                    System.out.println("Status must be SELECTED or REJECTED.");
                                }

                                String sql = "UPDATE job_applications SET application_status = ? WHERE application_id = ? AND application_status = 'PENDING'";
                                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                                    ps.setString(1, newStatus);
                                    ps.setInt(2, applicationId);
                                    int updated = ps.executeUpdate();
                                    if (updated == 1) System.out.println("Application status updated to " + newStatus + ".");
                                    else System.out.println("Application not found or it has already been decided. Only PENDING applications can be updated.");
                                } catch (SQLException e) {
                                    System.out.println("Unable to update application: " + e.getMessage());
                                }
                            }
                            case 6 -> {
                                String totalsSql = """
                                        SELECT
                                            (SELECT COUNT(*) FROM students) AS total_students,
                                            (SELECT COUNT(*) FROM jobs) AS total_jobs,
                                            (SELECT COUNT(*) FROM job_applications) AS total_applications
                                        """;
                                try (PreparedStatement ps = connection.prepareStatement(totalsSql);
                                     ResultSet rs = ps.executeQuery()) {
                                    if (rs.next()) {
                                        System.out.println("\n========== PLACEMENT REPORT ==========");
                                        System.out.println("Total students: " + rs.getInt("total_students"));
                                        System.out.println("Total jobs: " + rs.getInt("total_jobs"));
                                        System.out.println("Total applications: " + rs.getInt("total_applications"));
                                    }
                                } catch (SQLException e) {
                                    System.out.println("Unable to retrieve report totals: " + e.getMessage());
                                }

                                int pending = 0, selected = 0, rejected = 0;
                                String statusSql = "SELECT application_status, COUNT(*) AS application_count FROM job_applications GROUP BY application_status";
                                try (PreparedStatement ps = connection.prepareStatement(statusSql);
                                     ResultSet rs = ps.executeQuery()) {
                                    while (rs.next()) {
                                        String status = rs.getString("application_status");
                                        int count = rs.getInt("application_count");
                                        if ("PENDING".equals(status)) pending = count;
                                        else if ("SELECTED".equals(status)) selected = count;
                                        else if ("REJECTED".equals(status)) rejected = count;
                                    }
                                    System.out.println("PENDING: " + pending);
                                    System.out.println("SELECTED: " + selected);
                                    System.out.println("REJECTED: " + rejected);
                                    System.out.println("Status total: " + (pending + selected + rejected));
                                } catch (SQLException e) {
                                    System.out.println("Unable to retrieve status counts: " + e.getMessage());
                                }
                            }
                            case 0 -> adminRunning = false;
                            default -> System.out.println("Invalid admin menu choice.");
                        }
                    }
                }

                case 3 -> {
                    int studentId;
                    while (true) {
                        System.out.print("Enter your student ID: ");
                        try {
                            studentId = Integer.parseInt(sc.nextLine().trim());
                            if (studentId <= 0) System.out.println("Student ID must be positive.");
                            else break;
                        } catch (NumberFormatException e) {
                            System.out.println("Enter a valid student ID.");
                        }
                    }

                    boolean studentExists = false;
                    try (PreparedStatement ps = connection.prepareStatement(
                            "SELECT student_id, student_name FROM students WHERE student_id = ?")) {
                        ps.setInt(1, studentId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                studentExists = true;
                                System.out.println("Welcome, " + rs.getString("student_name") + " (Student ID: " + studentId + ")");
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println("Unable to verify student: " + e.getMessage());
                    }

                    if (!studentExists) {
                        System.out.println("Student not found. Register first or check the ID.");
                    } else {
                        boolean studentRunning = true;
                        while (studentRunning) {
                            System.out.println("\n---------------- STUDENT MENU ----------------");
                            System.out.println("1. View my profile");
                            System.out.println("2. View jobs");
                            System.out.println("3. Apply for a job");
                            System.out.println("4. View my applications");
                            System.out.println("0. Back to main menu");
                            System.out.print("Enter choice: ");
                            String studentInput = sc.nextLine().trim();
                            int studentChoice;
                            try {
                                studentChoice = Integer.parseInt(studentInput);
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid choice. Enter a number.");
                                continue;
                            }

                            switch (studentChoice) {
                                case 1 -> {
                                    try (PreparedStatement ps = connection.prepareStatement(
                                            "SELECT student_name, department FROM students WHERE student_id = ?")) {
                                        ps.setInt(1, studentId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next()) {
                                                System.out.println("\nStudent ID: " + studentId);
                                                System.out.println("Name: " + rs.getString("student_name"));
                                                System.out.println("Department: " + rs.getString("department"));
                                            }
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to retrieve profile: " + e.getMessage());
                                    }

                                    try (PreparedStatement ps = connection.prepareStatement(
                                            "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id = ? ORDER BY semester_no")) {
                                        ps.setInt(1, studentId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            System.out.print("Semester marks: ");
                                            while (rs.next()) System.out.print("S" + rs.getInt("semester_no") + "=" + rs.getInt("percentage") + "% ");
                                            System.out.println();
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to retrieve marks: " + e.getMessage());
                                    }

                                    try (PreparedStatement ps = connection.prepareStatement(
                                            "SELECT AVG(percentage) AS average_percentage FROM student_semester_marks WHERE student_id = ?")) {
                                        ps.setInt(1, studentId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next()) System.out.printf(Locale.ROOT, "Average: %.2f%%%n", rs.getDouble("average_percentage"));
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to calculate average: " + e.getMessage());
                                    }

                                    try (PreparedStatement ps = connection.prepareStatement(
                                            "SELECT skill_name FROM student_skills WHERE student_id = ? ORDER BY skill_name")) {
                                        ps.setInt(1, studentId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            System.out.print("Skills: ");
                                            boolean found = false;
                                            while (rs.next()) {
                                                if (found) System.out.print(", ");
                                                System.out.print(rs.getString("skill_name"));
                                                found = true;
                                            }
                                            if (!found) System.out.print("No skills listed");
                                            System.out.println();
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to retrieve skills: " + e.getMessage());
                                    }
                                }
                                case 2 -> {
                                    String sql = "SELECT job_id, company_name, job_title, min_percentage FROM jobs ORDER BY job_id";
                                    try (PreparedStatement ps = connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {
                                        boolean found = false;
                                        while (rs.next()) {
                                            found = true;
                                            System.out.printf(Locale.ROOT, "Job ID: %d | %s | %s | Minimum: %.2f%%%n",
                                                    rs.getInt("job_id"), rs.getString("company_name"),
                                                    rs.getString("job_title"), rs.getDouble("min_percentage"));
                                        }
                                        if (!found) System.out.println("No records found.");
                                    } catch (SQLException e) {
                                        System.out.println("Unable to retrieve jobs: " + e.getMessage());
                                    }
                                }
                                case 3 -> {
                                    int jobId;
                                    while (true) {
                                        System.out.print("Enter job ID to apply: ");
                                        try {
                                            jobId = Integer.parseInt(sc.nextLine().trim());
                                            if (jobId <= 0) System.out.println("Job ID must be positive.");
                                            else break;
                                        } catch (NumberFormatException e) {
                                            System.out.println("Enter a valid job ID.");
                                        }
                                    }

                                    boolean jobFound = false;
                                    double minimum = 0.0;
                                    try (PreparedStatement ps = connection.prepareStatement(
                                            "SELECT min_percentage, company_name, job_title FROM jobs WHERE job_id = ?")) {
                                        ps.setInt(1, jobId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next()) {
                                                jobFound = true;
                                                minimum = rs.getDouble("min_percentage");
                                                System.out.println("Applying for: " + rs.getString("company_name") + " - " + rs.getString("job_title"));
                                            }
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to verify job: " + e.getMessage());
                                    }

                                    if (!jobFound) {
                                        System.out.println("Job not found.");
                                    } else {
                                        double studentAverage = 0.0;
                                        boolean marksFound = false;
                                        try (PreparedStatement ps = connection.prepareStatement(
                                                "SELECT AVG(percentage) AS average_percentage, COUNT(*) AS mark_count FROM student_semester_marks WHERE student_id = ?")) {
                                            ps.setInt(1, studentId);
                                            try (ResultSet rs = ps.executeQuery()) {
                                                if (rs.next() && rs.getInt("mark_count") == 6) {
                                                    studentAverage = rs.getDouble("average_percentage");
                                                    marksFound = true;
                                                }
                                            }
                                        } catch (SQLException e) {
                                            System.out.println("Unable to calculate student average: " + e.getMessage());
                                        }

                                        if (marksFound) {
                                            System.out.printf(Locale.ROOT, "Your average: %.2f%% | Required: %.2f%%%n", studentAverage, minimum);
                                            if (studentAverage < minimum) {
                                                System.out.println("Not eligible for this job.");
                                            } else {
                                                boolean duplicate = false;
                                                try (PreparedStatement ps = connection.prepareStatement(
                                                        "SELECT application_id FROM job_applications WHERE student_id = ? AND job_id = ?")) {
                                                    ps.setInt(1, studentId);
                                                    ps.setInt(2, jobId);
                                                    try (ResultSet rs = ps.executeQuery()) {
                                                        duplicate = rs.next();
                                                    }
                                                } catch (SQLException e) {
                                                    System.out.println("Unable to check previous application: " + e.getMessage());
                                                }

                                                if (duplicate) {
                                                    System.out.println("You have already applied for this job.");
                                                } else {
                                                    String insertSql = "INSERT INTO job_applications(student_id, job_id, application_status) VALUES (?, ?, 'PENDING')";
                                                    try (PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                                                        ps.setInt(1, studentId);
                                                        ps.setInt(2, jobId);
                                                        ps.executeUpdate();
                                                        try (ResultSet keys = ps.getGeneratedKeys()) {
                                                            if (keys.next()) System.out.println("Application submitted successfully. Application ID: " + keys.getInt(1) + " | Status: PENDING");
                                                            else System.out.println("Application submitted successfully.");
                                                        }
                                                    } catch (SQLIntegrityConstraintViolationException e) {
                                                        System.out.println("You have already applied for this job.");
                                                    } catch (SQLException e) {
                                                        if (e.getErrorCode() == 1062) System.out.println("You have already applied for this job.");
                                                        else System.out.println("Application failed: " + e.getMessage());
                                                    }
                                                }
                                            }
                                        } else {
                                            System.out.println("Cannot apply: exactly six semester marks are required.");
                                        }
                                    }
                                }
                                case 4 -> {
                                    String sql = """
                                            SELECT a.application_id, j.job_title, j.company_name,
                                                   a.application_status, a.applied_at
                                            FROM job_applications a
                                            JOIN jobs j ON j.job_id = a.job_id
                                            WHERE a.student_id = ?
                                            ORDER BY a.application_id
                                            """;
                                    try (PreparedStatement ps = connection.prepareStatement(sql)) {
                                        ps.setInt(1, studentId);
                                        try (ResultSet rs = ps.executeQuery()) {
                                            boolean found = false;
                                            while (rs.next()) {
                                                found = true;
                                                System.out.printf("Application ID: %d | %s | %s | Status: %s | Applied: %s%n",
                                                        rs.getInt("application_id"), rs.getString("company_name"),
                                                        rs.getString("job_title"), rs.getString("application_status"),
                                                        rs.getTimestamp("applied_at"));
                                            }
                                            if (!found) System.out.println("No records found.");
                                        }
                                    } catch (SQLException e) {
                                        System.out.println("Unable to retrieve your applications: " + e.getMessage());
                                    }
                                }
                                case 0 -> studentRunning = false;
                                default -> System.out.println("Invalid student menu choice.");
                            }
                        }
                    }
                }

                case 0 -> {
                    running = false;
                    System.out.println("Thank you for using Campus Placement Management System.");
                }
                default -> System.out.println("Invalid main menu choice.");
            }
        }

        try {
            connection.close();
        } catch (SQLException e) {
            System.out.println("Error while closing database connection: " + e.getMessage());
        }
        sc.close();
    }
}
