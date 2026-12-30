# Campus Placement Management System

A menu-driven Java 21 + JDBC + MySQL console application.

## Project structure

```text
CampusPlacementManagementSystem/
├── pom.xml
├── schema.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── codegnan/
                    └── app/
                        └── cpms/
                            └── Main.java
```

## 1. Create the database

1. Start MySQL Server.
2. Open MySQL Workbench or the MySQL command line.
3. Run the complete `schema.sql` file.
4. Confirm that `campus_placement_db` and its five tables were created.

## 2. Configure the connection

Open `Main.java` and change:

```java
final String URL = "jdbc:mysql://localhost:3306/campus_placement_db";
final String DB_USER = "root";
final String DB_PASSWORD = "your_mysql_password";
```

Use your own MySQL username and password. Do not share your real database password publicly.

## 3. Run in IntelliJ IDEA

1. Open the folder as a Maven project.
2. Set the Project SDK to JDK 21.
3. Wait for Maven to download MySQL Connector/J.
4. Run `com.codegnan.app.cpms.Main`.

## 4. Run in Eclipse

1. Choose **File > Import > Existing Maven Projects**.
2. Select this project folder.
3. Set the project JRE to JDK 21.
4. Update the Maven project if necessary.
5. Run `Main.java` as a Java Application.

## 5. Run with Maven

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.codegnan.app.cpms.Main"
```

If your Maven setup does not have the exec plugin configured, run the `Main` class directly from the IDE.

## Features

- Student registration with exactly six semester marks.
- Average percentage calculation.
- Uppercase, de-duplicated student skills.
- Student profile and job listing.
- Eligibility check and duplicate application prevention.
- Admin job management and application decisions.
- Reports with totals and all three application statuses.
- Transactional student registration: student, marks and skills are committed together or rolled back.
- Generated IDs, prepared statements, batch inserts and foreign-key constraints.

## Important classroom-version notes

- The admin is selected through the Admin menu and has the fixed display identity `0 / College Admin`. This is not password authentication.
- Student access uses the generated student ID, as specified in the project brief. It is not secure authentication.
- The one-class / one-main-method constraint is followed: all application flow and SQL operations are inside `Main.main`.
- The six-mark requirement is enforced by Java registration validation. The database schema enforces valid semester numbers, valid percentages, and no duplicate semester row. A direct SQL client could still insert fewer than six rows; the Java application prevents that through its registration flow.
- The JDBC dependency in this Maven project is MySQL Connector/J 9.5.0. Maven resolves the driver automatically. If your instructor requires a different approved Connector/J release, change the dependency version in `pom.xml`.

## Load sample records (optional)

After running `schema.sql`, run `sample_data.sql` in MySQL Workbench. It inserts 5 students, 30 semester-mark rows (6 per student), 5 skill rows, 5 jobs, and 5 applications. The script deletes existing rows from these five tables before inserting fixed sample IDs. Do not run it if you need to preserve existing project data.
