# Animal Rescue — Java Swing application

## 1. Prepare the database (PostgreSQL)
In pgAdmin create a database named `animal_rescue`, open the Query Tool on it and run
`database/AnimalRescue.sql` (tables, constraints, sample rows and the login table). It can be run again.

## 2. Connect the program
Copy `db.properties.example` to `db.properties` (same folder) and write your own
database name, user and password. `db.properties` is in `.gitignore`, so it is never uploaded.

## 3. Run
NetBeans → File → Open Project → `AnimalRescueApp` → Run Project (F6).
Maven downloads the libraries the first time (PostgreSQL JDBC driver, JasperReports).

Test account: **admin / admin123**

The status bar at the bottom of the main window shows the mode:
- **متصل بقاعدة بيانات PostgreSQL** — `db.properties` was found, all screens use the database.
- **وضع تجريبي** — no `db.properties`: the program runs on temporary sample data (lost on exit).

## What the program does
- One screen per table, plus **رعاية الموظفين للحيوانات** (`animal_care`, employee ⇄ animal, many-to-many).
- Dates are picked from a small Arabic calendar (`DateField`), never typed; future dates cannot be chosen.
- The animal's status follows the other tables automatically (package `service`, one transaction per save):
  - adoption application becomes *Completed* → animal *Adopted*, other open applications for it *Rejected*;
    cancelled / deleted → *Available* again;
  - foster placement without end date → animal *In Foster Care*; end date entered / deleted → *Available*;
  - the adoption screen lists only *Available* animals, the foster screen only *Available* or *Under Treatment*;
  - *Adopted* and *In Foster Care* cannot be set by hand; an adopted animal that comes back is set to *Available*.
- **التقارير**: three JasperReports reports (`src/main/resources/reports/*.jrxml`), shown in a viewer or saved as PDF
  (Arabic text, DejaVu font embedded). With PostgreSQL the SQL query inside each .jrxml is used.

## Structure
| Package | Content |
|---|---|
| `model` | One class per table (Animal, MedicalRecord, AnimalCare, ...) and AppUser |
| `db` | `DBConnection` (reads db.properties), `Transaction` (commit / rollback of several DAO calls), `JdbcUtils` |
| `dao` | `CrudDao` / `UserDao` / `CareDao` contracts, one JDBC class per table (`AnimalDAO`, ...), `DaoFactory`, in-memory sample-data mode |
| `service` | The status rules: `AdoptionService`, `FosterService`, `AnimalService` |
| `report` | `ReportService`: fills the Jasper reports and exports PDF |
| `ui` | Login, main window, one GUI Builder panel per table, `DateField` (calendar) |

All SQL uses `PreparedStatement` parameters (no string concatenation of user input),
and every connection is closed with try-with-resources.
