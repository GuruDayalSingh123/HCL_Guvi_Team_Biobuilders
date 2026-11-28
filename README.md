# HCL_Guvi_Team_Biobuilders
Online Healthcare Management System
# 🏥 Online Healthcare Management System

A centralized, **role-based web platform** that simplifies healthcare appointment scheduling, patient record management, and system administration for **Patients**, **Doctors**, and **Administrators**.

![Status](https://img.shields.io/badge/status-in%20development-yellow)
![License](https://img.shields.io/badge/license-MIT-blue)
![PRs](https://img.shields.io/badge/PRs-welcome-brightgreen)

---

## 📑 Table of Contents

- [About This Project](#-about-this-project)
- [Overview](#-overview)
- [Problem Statement](#-problem-statement)
- [Objectives](#-objectives)
- [User Roles & Features](#-user-roles--features)
- [System Workflow](#-system-workflow)
- [Tech Stack](#-tech-stack)
- [Data Model](#-core-data-model)
- [Security & Reliability](#-security--reliability)
- [Getting Started](#-getting-started)
- [Project Structure](#-project-structure)
- [Future Scope](#-future-scope)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🎓 About This Project

This project was developed as part of the **HCL GUVI** program.

| Detail | Information |
|---|---|
| **Program / Course** | HCL GUVI – *(add course name, e.g. Full Stack Development)* |
| **Project Title** | Online Healthcare Management System |
| **Submitted By** | *(Your Name / Team Members)* |
| **Mentor / Trainer** | *(Mentor name)* |
| **Batch** | *(Batch name / year)* |
| **Duration** | *(Start date – End date)* |

### Learning Outcomes
- Designed a role-based system with separate Patient, Doctor and Admin dashboards
- Built RESTful APIs and connected them to a relational database
- Implemented authentication, password hashing and role-based access control
- Modelled real-world healthcare data (users, appointments, records, feedback)
- Practised version control and documentation using Git and GitHub

### Acknowledgements
Thanks to **HCL GUVI** and my mentors for their guidance and support throughout this project.

---

## 📖 Overview

The Online Healthcare Management System provides a single platform for managing appointments, doctor schedules, patient records, and administration. It improves accessibility, coordination, and operational efficiency, and lays the foundation for future digital healthcare services.

---

## ❗ Problem Statement

- Manual appointment coordination can cause delays
- Doctor availability is difficult to track
- Patient records may be scattered across systems
- Administrators have limited visibility
- Patients need an easy way to manage bookings

## 🎯 Objectives

- Provide a single online healthcare platform
- Automate appointment booking and scheduling
- Give each user a dedicated dashboard
- Centralize patient medical information
- Improve operational visibility and efficiency

---

## 👥 User Roles & Features

### 🧑‍⚕️ Patient
| Feature | Description |
|---|---|
| Appointment Booking | Choose preferred doctor, date and time; book or manage appointments |
| Appointment History | View upcoming and past appointments with status updates |
| Medical History | Access personal medical history and records |
| Profile Management | Update name, email, password and contact details |

### 👨‍⚕️ Doctor
| Feature | Description |
|---|---|
| Schedule Management | Calendar-based view of appointments and availability |
| Appointment Management | Confirm, manage and update patient appointments |
| Appointment Overview | Upcoming and past appointments with patient details and notes |
| Patient Records | View and update relevant patient medical information |
| Patient Feedback | View feedback and ratings submitted by patients |

### 🛠️ Administrator
| Feature | Description |
|---|---|
| User Management | Create, update and delete accounts; assign roles |
| Appointment Management | View all appointments, schedule/reschedule bookings, monitor availability |
| System Settings | Manage system-wide configuration and platform settings |
| Performance Analytics | Reports and graphs for system usage and operational performance |

---

## 🔄 System Workflow

1. **Patient** selects doctor, date and time, and submits a booking
2. **System** checks availability and creates the appointment
3. **Doctor** reviews the appointment and confirms/manages it
4. **Patient** receives status updates and views appointment history
5. **Admin** oversees users, appointments and settings

---

## 🧰 Tech Stack

> Technologies can be adapted to your team's implementation plan.

| Layer | Technologies |
|---|---|
| **Frontend** | HTML, CSS, JavaScript; React / Bootstrap (optional) |
| **Backend** | Node.js + Express *or* Java Spring Boot |
| **Database** | MySQL / PostgreSQL |
| **Security** | Authentication, Role-Based Access Control, Password Hashing, Validation |

---

## 🗄️ Core Data Model

| Entity | Key Fields |
|---|---|
| `USERS` | user_id, name, email, role |
| `DOCTORS` | doctor_id, specialization, availability |
| `PATIENTS` | patient_id, profile & medical details |
| `APPOINTMENTS` | appointment_id, patient, doctor, date, time, status |
| `MEDICAL_RECORDS` | record_id, patient, diagnosis, notes, history |
| `FEEDBACK` | feedback_id, patient, doctor, rating, comments |

---

## 🔒 Security & Reliability

- Role-Based Access Control (RBAC) so users only see authorized features
- Secure authentication with hashed passwords and session/token protection
- Input validation to reduce invalid data and common security risks
- Audit-friendly appointment and record updates
- Database backup and recovery strategy
- Privacy-focused handling of patient medical information

---

## 🚀 Getting Started

> ⚠️ Update the commands below to match your chosen stack.

### Prerequisites
- Node.js (v18+) **or** JDK 17+
- MySQL or PostgreSQL
- Git

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/online-healthcare-management-system.git
cd online-healthcare-management-system

# 2. Install backend dependencies
cd backend
npm install

# 3. Install frontend dependencies
cd ../frontend
npm install
```

### Configuration

Create a `.env` file in the `backend` folder:

```env
PORT=5000
DB_HOST=localhost
DB_USER=your_db_user
DB_PASSWORD=your_db_password
DB_NAME=healthcare_db
JWT_SECRET=your_secret_key
```

### Run the App

```bash
# Start backend
cd backend
npm start

# Start frontend (in a new terminal)
cd frontend
npm start
```

The app will be available at `http://localhost:3000`.

---

## 📂 Project Structure

```
online-healthcare-management-system/
├── backend/
│   ├── controllers/
│   ├── models/
│   ├── routes/
│   ├── middleware/
│   └── server.js
├── frontend/
│   ├── public/
│   └── src/
│       ├── components/
│       ├── pages/
│       │   ├── admin/
│       │   ├── doctor/
│       │   └── patient/
│       └── App.js
├── database/
│   └── schema.sql
├── docs/
│   └── Project_Presentation.pptx
└── README.md
```

---

## 🔮 Future Scope

- 📹 **Online Consultation** – video consultation and secure doctor-patient communication
- 🔔 **Notifications** – email/SMS/app reminders for appointments and updates
- 💊 **Digital Prescriptions** – doctors issue and patients access e-prescriptions
- 🤖 **Analytics & AI** – predictive insights, dashboards and intelligent scheduling
- 📱 **Mobile App** – extend the platform to Android and iOS





---

## 📬 Contacts Guru Dayal Singh 
Ashutosh Tiwari Abhinay Yadav Nakshatra Joshi


**Your Name** – [your.email@example.com](mailto:your.email@example.com)
Project Link: [https://github.com/your-username/online-healthcare-management-system](https://github.com/your-username/online-healthcare-management-system)
