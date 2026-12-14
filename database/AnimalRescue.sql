-- =====================================================================
--  Animal Rescue Organization — PostgreSQL database
--  One file with all DDL (CREATE / ALTER) and DML (INSERT) statements.
--
--  How to run (pgAdmin Query Tool or psql), on an empty database, e.g.:
--      CREATE DATABASE animal_rescue;
--  then connect to animal_rescue and run this whole file.
--  The file can be run again: it drops its own tables first.
-- =====================================================================

SET client_encoding = 'UTF8';

-- ---------------------------------------------------------------------
-- 0. Clean start (children before parents)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS app_user CASCADE;
DROP TABLE IF EXISTS donation CASCADE;
DROP TABLE IF EXISTS donor CASCADE;
DROP TABLE IF EXISTS foster_placement CASCADE;
DROP TABLE IF EXISTS foster_caregiver CASCADE;
DROP TABLE IF EXISTS adoption_application CASCADE;
DROP TABLE IF EXISTS adopter CASCADE;
DROP TABLE IF EXISTS medical_record CASCADE;
DROP TABLE IF EXISTS animal_care CASCADE;
DROP TABLE IF EXISTS animal CASCADE;
DROP TABLE IF EXISTS employee CASCADE;

-- ---------------------------------------------------------------------
-- 1. DDL: tables, primary keys and CHECK constraints
-- ---------------------------------------------------------------------
CREATE TABLE employee (
    employee_id INTEGER CONSTRAINT pk_employee PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    address TEXT NOT NULL,
    role VARCHAR(80) NOT NULL,
    email VARCHAR(254) NOT NULL
);

CREATE TABLE animal (
    animal_id INTEGER CONSTRAINT pk_animal PRIMARY KEY,
    name VARCHAR(100),
    species VARCHAR(50) NOT NULL,
    breed VARCHAR(80),
    sex VARCHAR(10),
    estimated_age_years INTEGER,
    arrival_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    found_location TEXT NOT NULL,
    rescue_reason TEXT NOT NULL,
    CONSTRAINT chk_animal_sex
        CHECK (sex IN ('Male', 'Female', 'Unknown') OR sex IS NULL),
    CONSTRAINT chk_animal_age
        CHECK (estimated_age_years IS NULL OR estimated_age_years >= 0),
    CONSTRAINT chk_animal_status
        CHECK (status IN ('Available', 'Under Treatment', 'In Foster Care', 'Adopted', 'Released'))
);

-- Employee (0..*) ---- cares for / animal_care ---- (0..*) Animal
-- Many-to-many relationship, resolved with an associative table.
CREATE TABLE animal_care (
    animal_id INTEGER NOT NULL,
    employee_id INTEGER NOT NULL,
    CONSTRAINT pk_animal_care PRIMARY KEY (animal_id, employee_id)
);

CREATE TABLE medical_record (
    record_id INTEGER CONSTRAINT pk_medical_record PRIMARY KEY,
    animal_id INTEGER NOT NULL,
    employee_id INTEGER NOT NULL,
    examination_date DATE NOT NULL,
    diagnosis TEXT NOT NULL,
    treatment TEXT NOT NULL,
    notes TEXT
);

CREATE TABLE adopter (
    adopter_id INTEGER CONSTRAINT pk_adopter PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    email VARCHAR(254) NOT NULL,
    address TEXT NOT NULL
);

CREATE TABLE adoption_application (
    application_id INTEGER CONSTRAINT pk_adoption_application PRIMARY KEY,
    adopter_id INTEGER NOT NULL,
    animal_id INTEGER NOT NULL,
    application_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    adoption_date DATE,
    CONSTRAINT chk_application_status
        CHECK (status IN ('Pending', 'Approved', 'Rejected', 'Completed', 'Cancelled')),
    CONSTRAINT chk_application_adoption_date
        CHECK (
            (status = 'Completed' AND adoption_date IS NOT NULL)
            OR
            (status <> 'Completed' AND adoption_date IS NULL)
        )
);

CREATE TABLE foster_caregiver (
    caregiver_id INTEGER CONSTRAINT pk_foster_caregiver PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    address TEXT NOT NULL
);

CREATE TABLE foster_placement (
    placement_id INTEGER CONSTRAINT pk_foster_placement PRIMARY KEY,
    animal_id INTEGER NOT NULL,
    caregiver_id INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    CONSTRAINT chk_foster_dates
        CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE donor (
    donor_id INTEGER CONSTRAINT pk_donor PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30),
    email VARCHAR(254),
    address TEXT
);

CREATE TABLE donation (
    donation_id INTEGER CONSTRAINT pk_donation PRIMARY KEY,
    donor_id INTEGER,
    donation_date DATE NOT NULL,
    donation_type VARCHAR(20) NOT NULL,
    amount_or_estimated_value NUMERIC(12,2) NOT NULL,
    description TEXT,
    CONSTRAINT chk_donation_type
        CHECK (donation_type IN ('Cash', 'Food', 'Medicine', 'Supplies', 'Other')),
    CONSTRAINT chk_donation_value
        CHECK (amount_or_estimated_value > 0)
);

-- ---------------------------------------------------------------------
-- 2. DDL: foreign keys
-- ---------------------------------------------------------------------

ALTER TABLE animal_care
    ADD CONSTRAINT fk_animal_care_employee
    FOREIGN KEY (employee_id)
    REFERENCES employee (employee_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

ALTER TABLE animal_care
    ADD CONSTRAINT fk_animal_care_animal
    FOREIGN KEY (animal_id)
    REFERENCES animal (animal_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

ALTER TABLE medical_record
    ADD CONSTRAINT fk_medical_record_animal
    FOREIGN KEY (animal_id)
    REFERENCES animal (animal_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE medical_record
    ADD CONSTRAINT fk_medical_record_employee
    FOREIGN KEY (employee_id)
    REFERENCES employee (employee_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE adoption_application
    ADD CONSTRAINT fk_application_adopter
    FOREIGN KEY (adopter_id)
    REFERENCES adopter (adopter_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE adoption_application
    ADD CONSTRAINT fk_application_animal
    FOREIGN KEY (animal_id)
    REFERENCES animal (animal_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE foster_placement
    ADD CONSTRAINT fk_foster_placement_animal
    FOREIGN KEY (animal_id)
    REFERENCES animal (animal_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE foster_placement
    ADD CONSTRAINT fk_foster_placement_caregiver
    FOREIGN KEY (caregiver_id)
    REFERENCES foster_caregiver (caregiver_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE donation
    ADD CONSTRAINT fk_donation_donor
    FOREIGN KEY (donor_id)
    REFERENCES donor (donor_id)
    ON UPDATE CASCADE
    ON DELETE SET NULL;

-- ---------------------------------------------------------------------
-- 3. DML: sample data
-- ---------------------------------------------------------------------

BEGIN;

INSERT INTO employee
    (employee_id, full_name, phone_number, address, role, email)
VALUES
    (1, 'Sarah Ahmad', '0599000001', 'Qalqilya, Palestine', 'Animal Caretaker', 'sarah.ahmad@example.org'),
    (2, 'Omar Khalil', '0599000002', 'Nablus, Palestine', 'Veterinarian', 'omar.khalil@example.org'),
    (3, 'Lina Nasser', '0599000003', 'Tulkarm, Palestine', 'Adoption Officer', 'lina.nasser@example.org'),
    (4, 'Yazan Saleh', '0599000004', 'Jenin, Palestine', 'Shelter Assistant (Volunteer)', 'yazan.saleh@example.org'),
    (5, 'Noor Hamdan', '0599000005', 'Ramallah, Palestine', 'Foster Coordinator (Volunteer)', 'noor.hamdan@example.org');

INSERT INTO animal
    (animal_id, name, species, breed, sex,
     estimated_age_years, arrival_date, status, found_location, rescue_reason)
VALUES
    (1, 'Bella', 'Dog', 'German Shepherd', 'Female', 2, '2026-10-01', 'Available', 'Qalqilya city center', 'Abandoned near the market'),
    (2, 'Milo', 'Cat', 'Persian', 'Male', 1, '2026-10-02', 'Under Treatment', 'Nablus old town', 'Found sick and dehydrated'),
    (3, 'Luna', 'Cat', 'Siamese', 'Female', 3, '2026-10-03', 'In Foster Care', 'Tulkarm residential area', 'Injured after a road accident'),
    (4, 'Rocky', 'Dog', 'Labrador', 'Male', 4, '2026-10-04', 'Adopted', 'Jenin bus station', 'Abandoned by previous owner'),
    (5, 'Coco', 'Bird', 'Parrot', 'Unknown', 1, '2026-10-05', 'Available', 'Ramallah park', 'Found with an injured wing');

-- Employee <-> Animal (many-to-many)
-- One employee can care for several animals, and one animal can be cared for by several employees.
-- Animal 5 has no responsible employee yet (0..*), and employee 3 cares for no animal (0..*).
INSERT INTO animal_care
    (animal_id, employee_id)
VALUES
    (1, 1),
    (4, 1),
    (1, 2),
    (2, 2),
    (3, 4),
    (3, 5);

INSERT INTO medical_record
    (record_id, animal_id, employee_id, examination_date, diagnosis, treatment, notes)
VALUES
    (1, 1, 2, '2026-10-02', 'General checkup', 'Vaccination and vitamins', 'Animal is in good condition'),
    (2, 2, 2, '2026-10-03', 'Dehydration and fever', 'Fluids and prescribed medication', 'Follow-up examination required'),
    (3, 3, 2, '2026-10-04', 'Leg injury', 'Wound cleaning and bandage', 'Limit movement during recovery'),
    (4, 4, 2, '2026-10-05', 'Minor skin infection', 'Topical treatment', 'Condition improved after treatment'),
    (5, 5, 2, '2026-10-06', 'Wing injury', 'Wound care and rest', 'Recheck the wing after one week');

INSERT INTO adopter
    (adopter_id, full_name, phone_number, email, address)
VALUES
    (1, 'Ahmad Mansour', '0569000001', 'ahmad.mansour@example.com', 'Qalqilya, Palestine'),
    (2, 'Rana Odeh', '0569000002', 'rana.odeh@example.com', 'Nablus, Palestine'),
    (3, 'Khaled Darwish', '0569000003', 'khaled.darwish@example.com', 'Tulkarm, Palestine'),
    (4, 'Maya Salim', '0569000004', 'maya.salim@example.com', 'Jenin, Palestine'),
    (5, 'Huda Barakat', '0569000005', 'huda.barakat@example.com', 'Ramallah, Palestine');

INSERT INTO adoption_application
    (application_id, adopter_id, animal_id, application_date, status, adoption_date)
VALUES
    (1, 1, 1, '2026-10-10', 'Pending', NULL),
    (2, 2, 2, '2026-10-11', 'Approved', NULL),
    (3, 3, 3, '2026-10-12', 'Rejected', NULL),
    (4, 4, 4, '2026-10-13', 'Completed', '2026-11-01'),
    (5, 5, 5, '2026-10-14', 'Pending', NULL);

INSERT INTO foster_caregiver
    (caregiver_id, full_name, phone_number, address)
VALUES
    (1, 'Dina Khalil', '0568000001', 'Qalqilya, Palestine'),
    (2, 'Sami Younis', '0568000002', 'Nablus, Palestine'),
    (3, 'Ruba Issa', '0568000003', 'Tulkarm, Palestine'),
    (4, 'Fadi Zaid', '0568000004', 'Jenin, Palestine'),
    (5, 'Mariam Saad', '0568000005', 'Ramallah, Palestine');

INSERT INTO foster_placement
    (placement_id, animal_id, caregiver_id, start_date, end_date)
VALUES
    (1, 3, 1, '2026-10-04', NULL),
    (2, 1, 2, '2026-10-05', '2026-10-20'),
    (3, 2, 3, '2026-10-07', '2026-10-15'),
    (4, 4, 4, '2026-10-09', '2026-10-30'),
    (5, 5, 5, '2026-10-11', '2026-10-25');

INSERT INTO donor
    (donor_id, name, phone_number, email, address)
VALUES
    (1, 'Maha Ibrahim', '0567000001', 'maha.ibrahim@example.com', 'Qalqilya, Palestine'),
    (2, 'Tareq Hamdan', '0567000002', 'tareq.hamdan@example.com', 'Nablus, Palestine'),
    (3, 'Salma Naji', '0567000003', NULL, 'Tulkarm, Palestine'),
    (4, 'Bilal Shami', NULL, 'bilal.shami@example.com', 'Jenin, Palestine'),
    (5, 'Reem Awad', '0567000005', NULL, NULL);

INSERT INTO donation
    (donation_id, donor_id, donation_date, donation_type,
     amount_or_estimated_value, description)
VALUES
    (1, 1, '2026-10-15', 'Cash', 100.00, 'Financial support for animal food'),
    (2, 2, '2026-10-16', 'Food', 50.00, 'Dry food for dogs and cats'),
    (3, 3, '2026-10-17', 'Medicine', 75.00, 'Medical supplies and medicines'),
    (4, 4, '2026-10-18', 'Supplies', 40.00, 'Blankets and cleaning materials'),
    (5, NULL, '2026-10-19', 'Cash', 25.00, 'Anonymous cash donation');

COMMIT;


-- ---------------------------------------------------------------------
-- 4. Program login (used by the Java application)
--    Passwords are stored as salted bcrypt hashes with pgcrypto's crypt().
-- ---------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_user (
    user_id       INTEGER CONSTRAINT pk_app_user PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL CONSTRAINT uq_app_user_username UNIQUE,
    password_hash TEXT         NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_app_user_role CHECK (role IN ('Admin', 'Staff'))
);

-- Test account: admin / admin123
INSERT INTO app_user (user_id, username, password_hash, full_name, role)
VALUES (1, 'admin', crypt('admin123', gen_salt('bf')), 'مدير النظام', 'Admin');
