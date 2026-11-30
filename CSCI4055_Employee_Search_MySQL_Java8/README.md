# CSCI 4055 Employee Search

## Group Members

- Samir Dhakal
- Tashi Sherpa
- Shreya Sitaula

A Java 8 Swing application that searches for employees in the COMPANY database by department and project.

## Database setup

1. Start the **MySQL** service in XAMPP or your local MySQL server. The application connects to `localhost:3306` using the included MySQL Connector/J 9.1.0.
2. If you already have the course database on that server, enter its exact name in the app. For a fresh setup, run `CREATE DATABASE company;`, then run the included `buildCOMPANYdb.sql` with `USE company;` before its first statement. The SQL script is supplied by Dr. Lon Smith.
3. The source comes with the local XAMPP defaults `DB_USER = "root"` and `DB_PASSWORD = ""`. If your local account differs, edit these constants in `CompanyDirectory.java` before compiling. Keep a copy with personal credentials local.

The interface was built directly in Java Swing using layout managers.

## Run from the extracted project folder

Compile with JDK 8.

```sh
javac -encoding UTF-8 CompanyDirectory.java EmployeeSearchFrame.java
```

On macOS or Linux:

```sh
java -cp ".:lib/mysql-connector-j-9.1.0.jar" EmployeeSearchFrame
```

On Windows PowerShell:

```powershell
java -cp ".;lib/mysql-connector-j-9.1.0.jar" EmployeeSearchFrame
```

## Use the application

Enter your database name if it differs from the default `company`. Click **Fill** to load the department and project lists. For the supplied sample data, select **Research** and **ProductX**, then click **Search**. The result should list **Joyce English** and **John Smith**.

Use Command-click on macOS or Ctrl-click on Windows to select separate items. Multiple selections within a list match any selected item. Department and project filters both apply when both lists have selections. Each **Not** checkbox reverses its own filter. A list with no selections adds no filter. **Clear** resets the search and keeps the loaded lists available.

The Swing window and JDBC access code were implemented for this version. The JDBC driver and its license are included in `lib/`.
