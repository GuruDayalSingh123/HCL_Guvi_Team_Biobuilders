-- =====================================================================
-- CarePoint - Online Healthcare Management System
-- MySQL 8.0.16 or newer (needed for CHECK constraints).
-- Open in MySQL Workbench and run the whole script once.
--
-- The script never deletes anything. If you already ran the OLD
-- healthcare.sql, its tables have a different layout. Back up anything
-- you need, then run:  DROP DATABASE healthcare_db;
-- and run this script again.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS healthcare_db;
USE healthcare_db;

CREATE TABLE users (
  user_id       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  phone         VARCHAR(20),
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('ADMIN','DOCTOR','PATIENT') NOT NULL,
  is_active     BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE doctors (
  doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT NOT NULL UNIQUE,
  specialization VARCHAR(100) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE patients (
  patient_id    INT AUTO_INCREMENT PRIMARY KEY,
  user_id       INT NOT NULL UNIQUE,
  date_of_birth DATE NOT NULL,
  gender        VARCHAR(10) NOT NULL,
  blood_group   VARCHAR(5),
  address       VARCHAR(255),
  CHECK (gender IN ('Female','Male','Other')),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE doctor_schedules (
  schedule_id   INT AUTO_INCREMENT PRIMARY KEY,
  doctor_id     INT NOT NULL,
  schedule_date DATE NOT NULL,
  start_time    TIME NOT NULL,
  end_time      TIME NOT NULL,
  is_available  BOOLEAN NOT NULL DEFAULT TRUE,
  UNIQUE (doctor_id, schedule_date, start_time),
  CHECK (end_time > start_time),
  FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE CASCADE
);

CREATE TABLE appointments (
  appointment_id   INT AUTO_INCREMENT PRIMARY KEY,
  patient_id       INT NOT NULL,
  doctor_id        INT NOT NULL,
  appointment_date DATE NOT NULL,
  appointment_time TIME NOT NULL,
  reason           VARCHAR(255) NOT NULL,
  status           ENUM('PENDING','CONFIRMED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  -- NULL for cancelled rows, so a cancelled slot can be booked again.
  active_slot      TINYINT GENERATED ALWAYS AS (CASE WHEN status = 'CANCELLED' THEN NULL ELSE 1 END) STORED,
  -- The database itself prevents two bookings of one doctor's time slot.
  UNIQUE (doctor_id, appointment_date, appointment_time, active_slot),
  FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
  FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)
);

CREATE TABLE medical_records (
  record_id    INT AUTO_INCREMENT PRIMARY KEY,
  patient_id   INT NOT NULL,
  doctor_id    INT NOT NULL,
  record_date  DATE NOT NULL,
  diagnosis    TEXT NOT NULL,
  prescription TEXT,
  notes        TEXT,
  FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
  FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)
);

-- Kept from the original schema. The application has no feedback screen yet.
CREATE TABLE feedback (
  feedback_id    INT AUTO_INCREMENT PRIMARY KEY,
  appointment_id INT NOT NULL,
  rating         INT NOT NULL,
  comments       TEXT,
  created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CHECK (rating BETWEEN 1 AND 5),
  FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
);

-- =====================================================================
-- Demo data (fictional). Passwords are stored only as salted hashes.
--   admin / Admin@123
--   dr.mehta, dr.verma, dr.rao / Doctor@123
--   riya, arjun, neha, vikram, sana / Patient@123
-- =====================================================================
INSERT INTO users (user_id, username, full_name, email, phone, password_hash, role) VALUES
(1,'admin','Administrator','admin@carepoint.example','9000000001','120000:JURDF0XEb3MHQaxsL/Fbgw==:leNj/HFK6JBrzeZbll5lBqyv0yKSKk8d005JqW7980g=','ADMIN'),
(2,'dr.mehta','Dr. A. Mehta','mehta@carepoint.example','9000000002','120000:QJAomC69KIGAD2PdnJ1a9Q==:cu6s69XtjlR9ZtxgVQ97Ex1j6c8Xabgil6apFThxvO4=','DOCTOR'),
(3,'dr.verma','Dr. S. Verma','verma@carepoint.example','9000000003','120000:QJAomC69KIGAD2PdnJ1a9Q==:cu6s69XtjlR9ZtxgVQ97Ex1j6c8Xabgil6apFThxvO4=','DOCTOR'),
(4,'dr.rao','Dr. P. Rao','rao@carepoint.example','9000000004','120000:QJAomC69KIGAD2PdnJ1a9Q==:cu6s69XtjlR9ZtxgVQ97Ex1j6c8Xabgil6apFThxvO4=','DOCTOR'),
(5,'riya','Riya Sharma','riya@example.com','9000000005','120000:T923S5XZSzNsN7v4MCh7EA==:OmjomlKDTm4z5Bzjh9C7DspwYUAbExsxss4A5BNTztM=','PATIENT'),
(6,'arjun','Arjun Kumar','arjun@example.com','9000000006','120000:T923S5XZSzNsN7v4MCh7EA==:OmjomlKDTm4z5Bzjh9C7DspwYUAbExsxss4A5BNTztM=','PATIENT'),
(7,'neha','Neha Gupta','neha@example.com','9000000007','120000:T923S5XZSzNsN7v4MCh7EA==:OmjomlKDTm4z5Bzjh9C7DspwYUAbExsxss4A5BNTztM=','PATIENT'),
(8,'vikram','Vikram Singh','vikram@example.com','9000000008','120000:T923S5XZSzNsN7v4MCh7EA==:OmjomlKDTm4z5Bzjh9C7DspwYUAbExsxss4A5BNTztM=','PATIENT'),
(9,'sana','Sana Patel','sana@example.com','9000000009','120000:T923S5XZSzNsN7v4MCh7EA==:OmjomlKDTm4z5Bzjh9C7DspwYUAbExsxss4A5BNTztM=','PATIENT');

INSERT INTO doctors (doctor_id, user_id, specialization) VALUES
(1,2,'Cardiology'), (2,3,'General'), (3,4,'Dermatology');

INSERT INTO patients (patient_id, user_id, date_of_birth, gender, blood_group, address) VALUES
(1,5,'1996-04-12','Female','B+','Pune'),
(2,6,'1988-09-30','Male','O+','Delhi'),
(3,7,'2000-01-18','Female','A+','Jaipur'),
(4,8,'1975-11-05','Male','AB+','Lucknow'),
(5,9,'1993-07-22','Female','O-','Mumbai');

-- Every demo doctor works 09:00-17:00 from today for the next two weeks.
INSERT INTO doctor_schedules (doctor_id, schedule_date, start_time, end_time)
SELECT d.doctor_id, DATE_ADD(CURDATE(), INTERVAL n.day_no DAY), '09:00:00', '17:00:00'
FROM doctors d CROSS JOIN (
  SELECT 0 AS day_no UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
  UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
  UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12 UNION ALL SELECT 13
) n;

INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) VALUES
(1,1,CURDATE(),'10:30:00','Heart check-up','CONFIRMED'),
(2,2,CURDATE(),'11:00:00','Fever and cough','PENDING'),
(3,3,CURDATE(),'12:30:00','Skin rash','CONFIRMED'),
(4,1,DATE_ADD(CURDATE(), INTERVAL 1 DAY),'09:00:00','Follow-up','CANCELLED'),
(5,2,DATE_ADD(CURDATE(), INTERVAL 1 DAY),'14:00:00','General consultation','PENDING'),
(1,2,DATE_ADD(CURDATE(), INTERVAL -7 DAY),'10:00:00','Headache','COMPLETED');

INSERT INTO medical_records (patient_id, doctor_id, record_date, diagnosis, prescription, notes) VALUES
(1,2,DATE_ADD(CURDATE(), INTERVAL -7 DAY),'Tension headache (demo entry)','Rest and fluids (demo entry)','Fictional sample record');
