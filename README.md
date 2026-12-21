<div align="center">

# 🏋️ GymFlow

### Gym Management & Automation System

A full-stack web application for **gym owners, trainers and members** — where fee schedules,
membership statuses, payment alerts and plan suggestions are generated **automatically by the
system**, not typed in by hand.

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Servlets](https://img.shields.io/badge/Jakarta_Servlets-6.0-blue)](https://jakarta.ee/specifications/servlet/)
[![JSP](https://img.shields.io/badge/JSP-JSTL-red)](https://jakarta.ee/specifications/pages/)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5-7952B3?logo=bootstrap&logoColor=white)](https://getbootstrap.com/)
[![Maven](https://img.shields.io/badge/Maven-WAR-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Tomcat](https://img.shields.io/badge/Tomcat-10.1-F8DC75?logo=apachetomcat&logoColor=black)](https://tomcat.apache.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

</div>

---

## 📖 Overview

GymFlow replaces the register-and-Excel workflow of a typical gym with one system that keeps
itself up to date. Create a membership and the monthly fee schedule appears on its own. Let a
fee go overdue and it surfaces on the owner's Alerts page with a one-click WhatsApp reminder.
Membership status is never stored — it is computed from dates on every screen, so it can never
go stale.

Three role-based areas (**Owner / Trainer / Member**) share one codebase, enforced by servlet
filters, with passwords stored as SHA-256 hashes.

## ✨ Features

### 👑 Gym Owner (Admin)
- Live dashboard — total members, active memberships, today's check-ins, today's and this
  month's collections, overdue-fee count
- CRUD for membership plans (name, duration in months, price)
- CRUD for trainers and members
- Create / renew memberships and assign trainers to members
- Fee desk — full fee schedule + payment history; record a payment in one click (Cash / UPI / Card)
- **UPI verification** — members pay fees from their own dashboard via QR/UPI link; the fee waits as VERIFYING until the owner checks their UPI account and approves (no gateway, no commission)
- **Settings** — set the gym name + UPI ID members pay to
- Attendance overview for any date
- **Alerts page** with one-click WhatsApp reminders

### 🏃 Trainer
- Sees only the members assigned to them, with live membership status
- Marks today's attendance from a checklist (double-marking is impossible)
- Creates workout and diet plans per member, or assigns a ready-made template in one click
- Views each member's weight-progress log

### 🙋 Member
- Membership status, expiry date, fee schedule and payment history
- **Pay fees online** — "Pay via UPI" on any pending fee: scan the QR (amount pre-filled) or tap to open GPay/PhonePe/Paytm, then "I have paid" for owner verification
- Assigned workout and diet plans
- Own attendance history
- Weight logging to build a progress record

### 🔐 Accounts & Security
- Three roles (OWNER / TRAINER / MEMBER), each with its own area, enforced by servlet filters
- Passwords stored as SHA-256 hashes, never plain text
- Database credentials kept out of the repo (placeholder in `DBConnection.java`)

## 🤖 Automation — the heart of this project

1. **Automatic membership status** — there is no status column in the database. Every screen
   computes `ACTIVE`, `EXPIRING SOON` (≤ 7 days left) or `EXPIRED` from the membership dates.
2. **Automatic fee schedule** — creating or renewing a membership generates one fee row per
   month (plan price ÷ duration) with due dates and `PENDING` status, inside the same database
   transaction. Recording a payment flips the row to `PAID` and writes the payment record.
3. **Automatic alerts + WhatsApp reminders** — the Alerts page rebuilds itself on every visit
   from live data: overdue fees, fees due within 3 days, memberships in their last 5 days.
   Every row carries a ready-made `wa.me` link with the message (amount + date) pre-filled.
4. **One-click plan templates** — seeded workout + diet templates for each goal (Weight Loss,
   Weight Gain, Muscle Gain, Maintenance); the trainer assigns the matching template in one click.
5. **Automatic dashboard numbers** — check-ins, collections and overdue counts computed with
   SQL date functions at page load.

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend | Jakarta Servlets 6, JSP, JDBC |
| Database | MySQL 8 |
| Frontend | JSP + JSTL, Bootstrap 5 (CDN) |
| Build | Maven (WAR packaging, wrapper included) |
| Server | Apache Tomcat 10.1+ |
| Auth | Session-based, role filters, SHA-256 password hashing |

## 🏗️ Architecture

Classic MVC with a DAO layer — servlets act as controllers, JSPs as views, and all SQL lives
in DAOs behind plain model classes.

```mermaid
flowchart LR
    Browser -->|HTTP| Filters[Role Filters<br/>Admin / Trainer / Member]
    Filters --> Servlets[Servlets<br/>Controllers]
    Servlets --> DAO[DAO Layer<br/>JDBC + PreparedStatements]
    DAO --> DB[(MySQL 8<br/>gymflow)]
    Servlets --> JSP[JSP Views<br/>Bootstrap 5]
    JSP --> Browser
```

- **Filters** guard each role area (`/admin/*`, `/trainer/*`, `/member/*`) before any servlet runs.
- **Servlets** read requests, call DAOs, and forward to JSPs — no SQL in servlets or pages.
- **DAOs** own all queries; multi-step writes (membership + fee schedule) run in one transaction.
- **Models** are plain Java classes mirroring tables, plus computed views like `Alert`.

## 📂 Folder Structure

```
Gym-Flow/
├── pom.xml                       Maven build (WAR)
├── mvnw / mvnw.cmd               Maven wrapper
├── database.sql                  Schema + demo seed data (run first)
├── docs/screenshots/             UI screenshots
└── src/main/
    ├── java/com/gymflow/
    │   ├── model/                User, Plan, Membership, FeeSchedule, Payment,
    │   │                         Attendance, AssignedPlan, PlanTemplate, WeightLog, Alert
    │   ├── dao/                  UserDAO, PlanDAO, MembershipDAO, FeeDAO, AttendanceDAO,
    │   │                         AssignedPlanDAO, TemplateDAO, WeightDAO, StatsDAO
    │   ├── servlet/              Register, Login, Logout
    │   ├── servlet/admin/        Dashboard, Plans, Members, Trainers, Membership,
    │   │                         AssignTrainer, Fees, PayFee, Attendance, Alerts (+ deletes)
    │   ├── servlet/trainer/      Dashboard, MarkAttendance, MemberPlans
    │   ├── servlet/member/       MemberHome, LogWeight
    │   ├── filter/               RoleFilter + Admin/Trainer/Member filters
    │   └── util/                 DBConnection, PasswordUtil (SHA-256)
    └── webapp/
        ├── index.jsp             Landing page
        ├── login.jsp / register.jsp
        ├── admin/                Owner pages
        ├── trainer/              Trainer pages
        ├── member/               Member home
        └── includes/             header.jsp, footer.jsp
```

## 🧩 Modules / Routes

| Area | Route | Purpose |
|---|---|---|
| Public | `/register`, `/login`, `/logout` | Account creation and session handling |
| Owner | `/admin/dashboard` | Live gym statistics |
| Owner | `/admin/plans`, `/admin/members`, `/admin/trainers` | CRUD management |
| Owner | `/admin/membership`, `/admin/assigntrainer` | Memberships and trainer assignment |
| Owner | `/admin/fees`, `/admin/payfee` | Fee schedule and payment recording |
| Owner | `/admin/verifyfee`, `/admin/settings` | Approve/reject member UPI payments; gym UPI ID settings |
| Owner | `/admin/attendance` | Attendance overview by date |
| Owner | `/admin/alerts` | Overdue / due-soon / expiring alerts with WhatsApp links |
| Trainer | `/trainer/dashboard` | Assigned members with live status |
| Trainer | `/trainer/attendance` | Mark today's attendance |
| Trainer | `/trainer/memberplans` | Workout/diet plans and templates |
| Member | `/member/home` | Status, fees, plans, attendance |
| Member | `/member/payfee` | Pay a pending fee via UPI QR / UPI app link |
| Member | `/member/logweight` | Weight-progress logging |

## 🗄️ Database

`database.sql` creates the `gymflow` database with tables for `users` (owner/trainers/members),
`plans`, `memberships`, `fee_schedule`, `payments`, `attendance`, assigned plans, plan
templates and weight logs — plus demo seed data. Note the deliberate design choice:
**`memberships` has no status column**; status is derived from `start_date` / `end_date`.

## 🚀 Getting Started

### Prerequisites
- JDK 17+
- MySQL 8 (server running)
- Apache Tomcat 10.1+
- Maven is **not** required — the wrapper (`mvnw`) is included

### 1. Clone
```bash
git clone https://github.com/Abhiydv17/Gym-Flow.git
cd Gym-Flow
```

### 2. Create the database
```bash
mysql -u root -p < database.sql
```
(or open `database.sql` in MySQL Workbench and run it.) This creates the schema and demo data:
1 owner, 2 trainers, 6 members in different states (one expired, one expiring soon, one with an
overdue fee), attendance, payments and 4 plan templates.

### 3. Configure database credentials
Open `src/main/java/com/gymflow/util/DBConnection.java` and replace the placeholder
`YOUR_MYSQL_PASSWORD` with your own MySQL root password. The placeholder is deliberate —
a real password should never be committed.

### 4. Build
```bash
./mvnw clean package        # Windows: mvnw.cmd clean package
```
Produces `target/GymFlow.war`.

### 5. Deploy on Tomcat
Copy `target/GymFlow.war` into Tomcat's `webapps/` folder, start Tomcat, and open:

**http://localhost:8080/GymFlow**

## 🔑 Demo Logins

| Role | Email | Password |
|---|---|---|
| Gym Owner | admin@gymflow.com | admin123 |
| Trainer | trainer1@gymflow.com | trainer123 |
| Trainer | trainer2@gymflow.com | trainer123 |
| Member (Rohit) | rohit@gymflow.com | member123 |
| Member (Priya) | priya@gymflow.com | member123 |
| Member (Amit, expired) | amit@gymflow.com | member123 |
| Member (Sneha, fee overdue) | sneha@gymflow.com | member123 |
| Member (Vikram) | vikram@gymflow.com | member123 |
| Member (Anjali, no trainer yet) | anjali@gymflow.com | member123 |

## 🎬 2-Minute Demo Script

1. Log in as the **owner** → dashboard shows live counts, including today's collections.
2. Open **Alerts** → overdue fee, fee due in 2 days, expiring membership — click a **WhatsApp**
   button to see the pre-written reminder.
3. **Members** → create a membership for Anjali → **Fees** shows her 3 monthly rows, auto-generated.
4. Log in as **trainer1** → mark attendance, assign Rohit the suggested Weight Loss template.
5. Log in as **rohit** → see the new plans, fee status and weight progress (86.5 → 84.0 kg).

## 📸 Screenshots

> Screenshots coming soon — see [`docs/screenshots/`](docs/screenshots/) for the planned set
> (owner dashboard, alerts, fee desk, trainer and member views).

<!--
![Owner Dashboard](docs/screenshots/dashboard.png)
![Alerts](docs/screenshots/alerts.png)
![Fee Desk](docs/screenshots/fees.png)
-->

## 🔭 Future Scope

- Online fee payments (UPI / Razorpay) with automatic receipts
- Email/SMS reminders alongside WhatsApp
- Member mobile app or PWA with QR check-in
- Diet/workout progress charts and BMI tracking
- Multi-branch support and trainer commission reports
- Migration to Spring Boot + REST APIs

## 👨‍💻 Author

**Abhishek Yadav** — BCA student & aspiring software engineer, Delhi, India

- GitHub: [@Abhiydv17](https://github.com/Abhiydv17)
- LinkedIn: [abhishekyadav170406](https://www.linkedin.com/in/abhishekyadav170406/)
- Portfolio: [abhishek-portfolio-three-ashen.vercel.app](https://abhishek-portfolio-three-ashen.vercel.app/)

## 📄 License

This project is licensed under the [MIT License](LICENSE).
