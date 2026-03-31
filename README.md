# Student Records Management System (SRMS) - Chuka University

## 🎓 Overview
This Student Records Management System (SRMS) is a comprehensive Java-based application designed for Chuka University to manage student academic journeys. It covers everything from student registration and course management to academic progression and graduation clearance.

## 🏗️ System Architecture
The application follows a **Layered Architecture** to ensure modularity, maintainability, and scalability:

1.  **Presentation Layer (GUI)**:
    - Built using **Java Swing**.
    - Features a tabbed interface (`MainFrame`) with sections for Students, Courses, Tutors, Enrollments, Examination Results, and Reports.
    - Captures user input and displays real-time data from the system.

2.  **Application Logic Layer (Service Layer)**:
    - Acts as the "brains" of the application.
    - Implements core academic rules (e.g., minimum 3-course registration, 120-credit graduation requirement).
    - Coordinates between the UI and the Data Access Layer.

3.  **Data Access Layer (DAO Layer)**:
    - Uses a **DAO Factory Pattern** to support two persistence modes:
        - **File-based Persistence**: Stores data in plain text files (`.txt`) using Java NIO.2.
        - **Database Persistence**: Stores data in a **MariaDB/MySQL** database using JDBC.
    - This allows switching between file and database modes without changing any UI or business logic.

## 💾 Data Persistence Strategy

-   **File Mode**: Data is stored in the `data/` directory. Each entity (Student, Course, etc.) has its own text file in CSV format.
-   **Database Mode**: 
    - Supports MariaDB and MySQL.
    - Uses optimized SQL queries for high-performance aggregate calculations (like counting passed credits for graduation).
    - Driver-agnostic: Automatically detects and loads either `mysql-connector-j` or `mariadb-java-client`.

## ⚙️ Configuration

### Switching Persistence Mode
The application persistence mode is controlled via a system property. 

- **To run in File mode (default)**:
  ```bash
  java -Dsrms.persistence=FILE -cp "lib/*:classes:src" com.chuka.srms.Main
  ```
- **To run in Database mode**:
  ```bash
  java -Dsrms.persistence=DATABASE -cp "lib/*:classes:src" com.chuka.srms.Main
  ```

### Database Credentials
Database settings are configured in `com.chuka.srms.config.AppConfig` and can be overridden via system properties:
- `-Dsrms.db.url`: JDBC URL (Default: `jdbc:mysql://localhost:3306/chuka_university_db`)
- `-Dsrms.db.user`: DB Username (Default: `root`)
- `-Dsrms.db.password`: DB Password (Default: `Codec@2005.com`)

## 🚀 How to Run

### 1. Compilation
Ensure you have the JDBC driver in the `lib/` directory.
```bash
javac -cp "lib/*:src" $(find src/com/chuka/srms -name "*.java") -d classes
```

### 2. Database Setup (Optional)
If using MariaDB, initialize the database using the provided SQL script:
```bash
mariadb -u root -p < sql/schema.sql
```

### 3. Execution
```bash
java -Dsrms.persistence=DATABASE -cp "lib/*:classes:src" com.chuka.srms.Main
```

## 🧠 Key Features & Rules
- **Academic Progression**: Students must pass at least **3 courses** (Score >= 40) per year to move to the next level.
- **Graduation Clearance**: Automatically checks for **120 total credits** from passed courses before clearance.
- **Robust Reporting**: Generates transcripts, enrollment reports, and graduation eligibility lists.
- **Validation**: Prevents registering for courses a student has already passed.
