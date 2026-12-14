# Animal Rescue — Java Swing application

## Run
1. NetBeans → File → Open Project → choose the `AnimalRescueApp` folder (Maven project).
2. Run Project (F6). The login screen opens first.

Test account (temporary, see `dao/InMemoryUserDao.java`): **admin / admin123**

## Structure
| Package | Content |
|---|---|
| `model` | One class per table (Animal, MedicalRecord, Donation, ...) |
| `dao` | `CrudDao` / `UserDao` contracts, `DaoFactory`, and the TEMPORARY in-memory data |
| `db` | (database team) `DBConnection` |
| `ui` | Login, main window, and one GUI Builder panel per table |

## Connecting PostgreSQL (database team)
1. Write one JDBC class per table that implements `CrudDao<T>` (e.g. `AnimalDAO implements CrudDao<Animal>`),
   and one that implements `UserDao` (table suggested in `db-notes/app_user.sql`).
2. In `dao/DaoFactory.java`, replace each `new InMemoryDao<>(...)` / `new InMemoryUserDao()` with the JDBC class.
3. Delete `InMemoryDao`, `InMemoryUserDao` and `SampleData`.

No screen in `ui` needs to change.
