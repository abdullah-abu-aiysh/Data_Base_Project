-- Suggested table for the login screen (database team).
-- Passwords are never stored as plain text: pgcrypto's crypt() stores a salted bcrypt hash.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_user (
    user_id       INTEGER CONSTRAINT pk_app_user PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL CONSTRAINT uq_app_user_username UNIQUE,
    password_hash TEXT         NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_app_user_role CHECK (role IN ('Admin', 'Staff'))
);

-- Test account (change the password before a real deployment)
INSERT INTO app_user (user_id, username, password_hash, full_name, role)
VALUES (1, 'admin', crypt('admin123', gen_salt('bf')), 'مدير النظام', 'Admin');

-- The query the JDBC UserDao.login(...) should run
-- (returns one row when the username and password are right):
-- SELECT user_id, username, full_name, role
-- FROM app_user
-- WHERE username = ? AND password_hash = crypt(?, password_hash);
