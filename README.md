# WorkHub

WorkHub is a Java console application for the Ferrovia Industrial Group HR case study. It manages plants, departments, employees, leave, timesheets and reviews in MySQL.

Open [DEMO_GUIDE.md](DEMO_GUIDE.md) for the presentation order and exact menu inputs. On Windows, `START_DEMO.bat` offers MySQL mode and offline practice.

## Run in VS Code on Windows

1. Extract the ZIP. Open the **WorkHub** folder containing `pom.xml` in VS Code.
2. Use **JDK 21** and **MySQL Server 8.0.16 or later**. In the VS Code terminal, check `java -version`. Use Maven when rebuilding or running the tests.
3. In MySQL Workbench, connect to your MySQL server. Open `sql/01_setup.sql` and run the whole file once. If you already have a database named `WorkHubDB`, back it up and use a fresh schema or MySQL instance before running the setup script.
4. Open `db.properties` in VS Code. Enter your MySQL username and password. Change the host or port only if your Workbench connection uses different values.
5. From the WorkHub folder, run:

   ```text
   java -jar workhub.jar
   ```

   Look for **Connected to WorkHubDB.** Then type menu choices in the terminal.

Run from Java source with `mvn compile exec:java`. Run the JUnit tests with `mvn test`. The unit tests use collections and a mocked DAO, so they can run before setting up MySQL. The first Maven run downloads the dependencies.

For a quick offline demonstration, use `java -jar workhub.jar --memory`. This starts with two sample employees. Changes in this mode reset at exit.

## Demo

| Menu | Try this |
| --- | --- |
| 1–6 | Find, list, add, update or delete records. Try Employee → Find → 2. |
| 7 | Domain operations. Try Offline OOP demo, or approve seed leave ID 1 as manager ID 1 in the database demo. |
| 8 | Reports. Try Pending approvals for manager ID 1 or average overtime by department. |
| 9 | Concurrency. Run November 2026 payroll on the SQL sample data, then open the HR dashboard. |
| 0 | Exit. |

`sql/02_verify.sql` shows table definitions, counts and default values. Run its commented invalid inserts individually to observe constraint errors. SQL sample data includes 200 timesheets and 10 rows in each other table.

![WorkHub console sample](demo.png)

## Demo rules

- Leave uses inclusive calendar days and a calendar-year balance. Annual leave has 20 days. Casual and Sick have 10 days each. Only approved leave consumes the balance.
- A performance review cycle is a calendar quarter. Each employee can have one review per cycle.
- Payroll uses monthly salary plus overtime at 1.5 times the hourly rate, using 160 standard hours per month. Demo deductions are zero. The dashboard shows the last payroll run in the current console session.
- Timesheet hours are regular hours, with overtime recorded separately. The sample database uses employee IDs as both reporting manager and reviewer references.

## Files

- `workhub.jar` is the prebuilt Java app. Keep its companion `lib` folder next to it.
- `sprint-history.bundle` contains the Git sprint milestones. Use `git clone sprint-history.bundle WorkHubHistory` to inspect them.
- `sql/` contains the setup and verification scripts.
- `ER_Diagram.pdf` shows the six SQL tables, primary and foreign keys, and relationship cardinalities.
- `src/main/java/workhub/dao/` contains JDBC data access, table mapping and the in-memory store.
- `src/main/java/workhub/service/` contains the service interfaces.
- `src/main/java/workhub/service/implementation/` contains the service classes, reports and concurrency operations.
- `src/main/java/workhub/main/` contains the console entry point. The `entity/`, `exception/` and `util/` folders contain models, exceptions and connection utilities.
- `src/test/java/workhub/WorkHubTest.java` covers the case-study test scenarios and additional boundary checks.
