# Animal Rescue — Java Swing application

## 1. Prepare the database (PostgreSQL)
In pgAdmin or psql, create a database (e.g. `animal_rescue`) and run, in this order:
1. `mapping/Animal.C/Creat_code.txt`  (tables)
2. `mapping/Animal.C/insert_code.txt` (sample rows)
3. `AnimalRescueApp/db-notes/app_user.sql` (login table + test account)

## 2. Connect the program
Copy `db.properties.example` to `db.properties` (same folder) and write your own
database name, user and password. `db.properties` is in `.gitignore`, so it is never uploaded.

## 3. Run
NetBeans → File → Open Project → `AnimalRescueApp` → Run Project (F6).

Test account: **admin / admin123**

The status bar at the bottom of the main window shows the mode:
- **متصل بقاعدة بيانات PostgreSQL** — `db.properties` was found, all screens use the database.
- **وضع تجريبي** — no `db.properties`: the program runs on temporary sample data (lost on exit).

## Structure
| Package | Content |
|---|---|
| `model` | One class per table (Animal, MedicalRecord, Donation, ...) and AppUser |
| `db` | `DBConnection` (reads db.properties), `JdbcUtils` (NULL-safe helpers) |
| `dao` | `CrudDao` / `UserDao` contracts, one JDBC class per table (`AnimalDAO`, ...), `AppUserDAO`, `DaoFactory`, and the in-memory sample-data mode |
| `ui` | Login, main window, and one GUI Builder panel per table |

All SQL uses `PreparedStatement` parameters (no string concatenation of user input),
and every connection is closed with try-with-resources.
