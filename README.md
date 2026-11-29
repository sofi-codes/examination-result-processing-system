# Examination Result Processing System

A Java-based desktop application that takes student details and subject-wise marks as input, calculates the total, percentage and grade, and generates a marksheet.

## Features
- Student details entry
- Subject-wise marks entry
- Automatic result calculation
- Grade calculation
- Marksheet generation
- MySQL database integration using JDBC

## Technologies Used
- Java
- Java Swing
- JDBC
- MySQL

## Database
The project uses three MySQL tables:
- `students`
- `subjects`
- `results`

The database export is available in the `database` folder.

## How to Run
1. Clone or download this repository.
2. Import `result_db.sql` into MySQL.
3. Configure your MySQL username and password in the environment variables.
4. Make sure the MySQL JDBC Connector is added to the project.
5. Run `StudentDetailsFrame.java` from the `src` folder. It contains the main method.

## Author
Sofia