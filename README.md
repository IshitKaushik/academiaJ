# Student Marksheet Management System - Java Swing

A GUI-based Java application for maintaining student marksheets.

## Features

- GUI built with Java Swing
- Editable student roll number, name, and marks directly inside the table
- Manually editable subject/marks columns
- Manually editable maximum marks for each subject
- Auto calculation of total marks
- Auto calculation of percentage
- Auto grade assignment from configurable grade constraints
- Editable grade rules such as A+, A, B, C, F
- Add/remove students
- Save/load complete marksheet data using CSV
- No external library required

## Requirements

- JDK 8 or above

## Compile and Run

### Windows

```bat
build.bat
run.bat
```

### Linux/macOS

```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

### Manual compile

```bash
mkdir -p out
javac -d out src/marksheet/*.java
java -cp out marksheet.App
```

## How to Use

1. Open the application.
2. Edit marks directly in the table.
3. Total, percentage, and grade update automatically.
4. Click **Edit Columns** to add/remove subjects and change maximum marks.
5. Click **Edit Grade Rules** to define your grading constraints.
6. Use **Save CSV** and **Load CSV** for persistence.

## Important Limitation

This is a desktop GUI application, not a database-backed institutional ERP system. For a real college-level deployment, add authentication, database storage, audit logs, role permissions, and report generation.
