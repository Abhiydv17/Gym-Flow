-- ============================================
-- GymFlow - Gym Management & Automation System
-- Database setup script (MySQL 8+)
-- Run this file once in MySQL before starting the app:
--   mysql -u root -p < database.sql
-- (or open it in MySQL Workbench and run it)
-- ============================================

CREATE DATABASE IF NOT EXISTS gymflow;
USE gymflow;

-- ---------- Users (owner, trainers and members in one table) ----------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,           -- SHA-256 hash, never plain text
    phone VARCHAR(15),
    role VARCHAR(10) NOT NULL DEFAULT 'MEMBER', -- OWNER / TRAINER / MEMBER
    goal VARCHAR(30),                          -- members: Weight Loss / Weight Gain / Muscle Gain / Maintenance
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------- Membership plans ----------
CREATE TABLE IF NOT EXISTS plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    duration_months INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description VARCHAR(255)
);

-- ---------- Memberships ----------
-- NOTE: there is deliberately NO status column. The app computes
-- ACTIVE / EXPIRING SOON / EXPIRED from start_date and end_date.
CREATE TABLE IF NOT EXISTS memberships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    plan_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    trainer_id INT NULL,                       -- the member's assigned trainer
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (plan_id) REFERENCES plans(id),
    FOREIGN KEY (trainer_id) REFERENCES users(id)
);

-- ---------- Fee schedule (auto-generated, one row per month) ----------
CREATE TABLE IF NOT EXISTS fee_schedule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    membership_id INT NOT NULL,
    member_id INT NOT NULL,
    due_date DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING / VERIFY_PENDING (member paid via UPI, owner to verify) / PAID
    paid_date DATE NULL,
    FOREIGN KEY (membership_id) REFERENCES memberships(id) ON DELETE CASCADE,
    FOREIGN KEY (member_id) REFERENCES users(id)
);

-- Migration for existing installs (safe to re-run): widen status for VERIFY_PENDING.
-- The app also applies this automatically on first use (SchemaMigrator).
ALTER TABLE fee_schedule MODIFY status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

-- ---------- Gym settings (owner's UPI ID for member fee payments) ----------
CREATE TABLE IF NOT EXISTS settings (
    id INT PRIMARY KEY,
    gym_name VARCHAR(100) NOT NULL DEFAULT 'GymFlow (Demo)',  -- payee name in member's UPI app
    upi_id VARCHAR(100) NOT NULL DEFAULT 'gymflow@upi'        -- DEMO placeholder - owner sets real UPI ID in Settings
);
INSERT IGNORE INTO settings (id, gym_name, upi_id) VALUES (1, 'GymFlow (Demo)', 'gymflow@upi');

-- ---------- Payments ----------
CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fee_id INT NOT NULL,
    member_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    method VARCHAR(20) NOT NULL DEFAULT 'Cash',  -- Cash / UPI / Card
    recorded_by VARCHAR(100),
    FOREIGN KEY (fee_id) REFERENCES fee_schedule(id),
    FOREIGN KEY (member_id) REFERENCES users(id)
);

-- ---------- Attendance (one row per member per day) ----------
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    att_date DATE NOT NULL,
    marked_by VARCHAR(100),
    UNIQUE KEY uq_attendance_day (member_id, att_date),
    FOREIGN KEY (member_id) REFERENCES users(id)
);

-- ---------- Workout & diet plans assigned to members ----------
CREATE TABLE IF NOT EXISTS workout_plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    trainer_id INT NULL,
    title VARCHAR(150) NOT NULL,
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (trainer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS diet_plans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    trainer_id INT NULL,
    title VARCHAR(150) NOT NULL,
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (trainer_id) REFERENCES users(id)
);

-- ---------- Plan templates (one per goal, for one-click assign) ----------
CREATE TABLE IF NOT EXISTS plan_templates (
    id INT AUTO_INCREMENT PRIMARY KEY,
    goal VARCHAR(30) NOT NULL UNIQUE,
    workout_title VARCHAR(150) NOT NULL,
    workout_details TEXT,
    diet_title VARCHAR(150) NOT NULL,
    diet_details TEXT
);

-- ---------- Weight progress logs ----------
CREATE TABLE IF NOT EXISTS weight_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    weight_kg DECIMAL(5,2) NOT NULL,
    log_date DATE NOT NULL,
    FOREIGN KEY (member_id) REFERENCES users(id)
);

-- ============================================
-- SEED DATA
-- ============================================

-- ---------- Owner ----------
-- Email: admin@gymflow.com   Password: admin123  (SHA-256 hashed below)
INSERT INTO users (id, name, email, password, phone, role) VALUES
(1, 'Admin', 'admin@gymflow.com',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '9999999999', 'OWNER')
ON DUPLICATE KEY UPDATE email = email;

-- ---------- Trainers (password: trainer123) ----------
INSERT INTO users (id, name, email, password, phone, role) VALUES
(2, 'Rajesh Khanna', 'trainer1@gymflow.com',
 '5b3d264e4cdc2c39ca6708b3e1e21f082722be12e63ee21484bdbe15735ab066', '9811111111', 'TRAINER'),
(3, 'Kavita Rao', 'trainer2@gymflow.com',
 '5b3d264e4cdc2c39ca6708b3e1e21f082722be12e63ee21484bdbe15735ab066', '9822222222', 'TRAINER')
ON DUPLICATE KEY UPDATE email = email;

-- ---------- Members (password: member123) ----------
INSERT INTO users (id, name, email, password, phone, role, goal) VALUES
(4, 'Rohit Sharma',  'rohit@gymflow.com',  '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000001', 'MEMBER', 'Weight Loss'),
(5, 'Priya Singh',   'priya@gymflow.com',  '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000002', 'MEMBER', 'Muscle Gain'),
(6, 'Amit Kumar',    'amit@gymflow.com',   '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000003', 'MEMBER', 'Weight Gain'),
(7, 'Sneha Patel',   'sneha@gymflow.com',  '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000004', 'MEMBER', 'Maintenance'),
(8, 'Vikram Mehta',  'vikram@gymflow.com', '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000005', 'MEMBER', 'Weight Loss'),
(9, 'Anjali Gupta',  'anjali@gymflow.com', '5600376e863d2f57a053518f324ad3840b0bc2348b573af281a7b7cbe7a228c6', '9810000006', 'MEMBER', 'Muscle Gain')
ON DUPLICATE KEY UPDATE email = email;

-- ---------- Plans ----------
INSERT INTO plans (id, name, duration_months, price, description) VALUES
(1, 'Monthly',    1,  1000.00, 'Full gym access for 1 month'),
(2, 'Quarterly',  3,  2500.00, 'Full gym access for 3 months - most popular'),
(3, 'Half-Yearly', 6, 4500.00, 'Full gym access for 6 months'),
(4, 'Annual',     12, 8000.00, 'Full gym access for 12 months - best value')
ON DUPLICATE KEY UPDATE name = name;

-- ---------- Memberships ----------
-- Dates are relative to today so the demo states are always visible:
--   Rohit  - ACTIVE, next fee due in 2 days (fee-due-soon alert)
--   Priya  - EXPIRING SOON (ends in about 3 days)
--   Amit   - EXPIRED, fee never paid (overdue alert)
--   Sneha  - ACTIVE, but this month's fee is a few days overdue
--   Vikram - ACTIVE, fully regular
--   Anjali - ACTIVE, no trainer assigned yet
INSERT INTO memberships (id, member_id, plan_id, start_date, end_date, trainer_id) VALUES
(1, 4, 2, CURDATE() - INTERVAL 58 DAY, CURDATE() - INTERVAL 58 DAY + INTERVAL 3 MONTH - INTERVAL 1 DAY, 2),
(2, 5, 1, CURDATE() - INTERVAL 26 DAY, CURDATE() - INTERVAL 26 DAY + INTERVAL 1 MONTH - INTERVAL 1 DAY, 2),
(3, 6, 1, CURDATE() - INTERVAL 45 DAY, CURDATE() - INTERVAL 45 DAY + INTERVAL 1 MONTH - INTERVAL 1 DAY, 3),
(4, 7, 2, CURDATE() - INTERVAL 35 DAY, CURDATE() - INTERVAL 35 DAY + INTERVAL 3 MONTH - INTERVAL 1 DAY, 3),
(5, 8, 4, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 20 DAY + INTERVAL 12 MONTH - INTERVAL 1 DAY, 2),
(6, 9, 2, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 10 DAY + INTERVAL 3 MONTH - INTERVAL 1 DAY, NULL)
ON DUPLICATE KEY UPDATE member_id = member_id;

-- ---------- Fee schedules (what the app would have auto-generated) ----------
-- Rohit (membership 1, Quarterly = Rs. 833.33/month): months 1-2 paid, month 3 due in 2 days
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date) VALUES
(1, 4, CURDATE() - INTERVAL 58 DAY, 833.33, 'PAID', CURDATE() - INTERVAL 58 DAY),
(1, 4, CURDATE() - INTERVAL 58 DAY + INTERVAL 1 MONTH, 833.33, 'PAID', CURDATE()),
(1, 4, CURDATE() - INTERVAL 58 DAY + INTERVAL 2 MONTH, 833.33, 'PENDING', NULL);
-- Priya (membership 2, Monthly = Rs. 1000): paid
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date) VALUES
(2, 5, CURDATE() - INTERVAL 26 DAY, 1000.00, 'PAID', CURDATE() - INTERVAL 26 DAY);
-- Amit (membership 3, Monthly = Rs. 1000): never paid -> overdue
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date) VALUES
(3, 6, CURDATE() - INTERVAL 45 DAY, 1000.00, 'PENDING', NULL);
-- Sneha (membership 4, Quarterly = Rs. 833.33/month): month 1 paid, month 2 overdue, month 3 upcoming
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date) VALUES
(4, 7, CURDATE() - INTERVAL 35 DAY, 833.33, 'PAID', CURDATE() - INTERVAL 35 DAY),
(4, 7, CURDATE() - INTERVAL 35 DAY + INTERVAL 1 MONTH, 833.33, 'PENDING', NULL),
(4, 7, CURDATE() - INTERVAL 35 DAY + INTERVAL 2 MONTH, 833.33, 'PENDING', NULL);
-- Vikram (membership 5, Annual = Rs. 666.67/month): month 1 paid, rest pending
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date)
SELECT 5, 8, DATE_ADD(CURDATE() - INTERVAL 20 DAY, INTERVAL n MONTH), 666.67,
       CASE WHEN n = 0 THEN 'PAID' ELSE 'PENDING' END,
       CASE WHEN n = 0 THEN CURDATE() - INTERVAL 20 DAY ELSE NULL END
FROM (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
      UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11) numbers;
-- Anjali (membership 6, Quarterly = Rs. 833.33/month): month 1 paid, rest pending
INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status, paid_date) VALUES
(6, 9, CURDATE() - INTERVAL 10 DAY, 833.33, 'PAID', CURDATE() - INTERVAL 10 DAY),
(6, 9, CURDATE() - INTERVAL 10 DAY + INTERVAL 1 MONTH, 833.33, 'PENDING', NULL),
(6, 9, CURDATE() - INTERVAL 10 DAY + INTERVAL 2 MONTH, 833.33, 'PENDING', NULL);

-- ---------- Payments (mirror the PAID fee rows; look fee ids up, never assume them) ----------
INSERT INTO payments (fee_id, member_id, amount, payment_date, method, recorded_by)
SELECT id, member_id, amount, paid_date,
       CASE member_id WHEN 4 THEN 'UPI' WHEN 5 THEN 'Card' WHEN 7 THEN 'UPI' ELSE 'Cash' END,
       'Admin'
FROM fee_schedule WHERE status = 'PAID';

-- ---------- Attendance ----------
INSERT INTO attendance (member_id, att_date, marked_by) VALUES
(4, CURDATE(), 'Rajesh Khanna'),
(5, CURDATE(), 'Rajesh Khanna'),
(8, CURDATE(), 'Rajesh Khanna'),
(4, CURDATE() - INTERVAL 1 DAY, 'Rajesh Khanna'),
(7, CURDATE() - INTERVAL 1 DAY, 'Kavita Rao'),
(5, CURDATE() - INTERVAL 2 DAY, 'Rajesh Khanna');

-- ---------- Plan templates: one per goal ----------
INSERT INTO plan_templates (goal, workout_title, workout_details, diet_title, diet_details) VALUES
('Weight Loss', 'Fat-Burn Full Body (5 days/week)',
 'Mon: Full-body circuit (squats, push-ups, rows) 3 rounds + 20 min treadmill incline walk
Tue: 30 min cycling + core (plank, crunches, leg raises)
Wed: Upper body (bench press, lat pulldown, shoulder press) + 15 min HIIT
Thu: Rest or light yoga
Fri: Lower body (leg press, lunges, light deadlift) + 20 min cross-trainer
Sat: 40 min steady cardio + stretching
Sun: Rest',
 'Weight Loss Diet (approx. 1800 kcal)',
 'Breakfast: Oats with skim milk + 1 banana, green tea
Mid-morning: 1 fruit (apple/orange) + handful of nuts
Lunch: 2 rotis, dal, sabzi, salad, curd
Evening: Sprouts or roasted chana + black coffee
Dinner: Grilled paneer/chicken, soup, salad (light, before 8 pm)
Rules: 3 litres water daily, no sugar in tea/coffee, one cheat meal per week'),
('Weight Gain', 'Strength + Volume (5 days/week)',
 'Mon: Chest and triceps (bench press, incline dumbbell press, dips)
Tue: Back and biceps (deadlift, barbell rows, pull-ups, curls)
Wed: Rest
Thu: Legs (squats, leg press, calf raises)
Fri: Shoulders and arms (overhead press, lateral raises, tricep extensions)
Sat: Full-body compound session (light)
Sun: Rest
Focus: progressive overload - add weight every week, 8-12 reps',
 'Weight Gain Diet (approx. 3000 kcal)',
 'Breakfast: 4 eggs, 2 bananas, milk with oats and peanut butter
Mid-morning: Paneer sandwich + lassi
Lunch: Rice, dal, sabzi, curd, salad
Evening: Protein shake + banana + handful of dry fruits
Dinner: 3 rotis, paneer/chicken curry, sabzi
Before bed: 1 glass warm milk
Rules: eat every 3 hours, never train on an empty stomach'),
('Muscle Gain', 'Push-Pull-Legs (6 days/week)',
 'Mon: Push - bench press, incline press, overhead press, tricep pushdowns
Tue: Pull - deadlift, pull-ups, barbell rows, face pulls, bicep curls
Wed: Legs - squats, Romanian deadlift, leg press, calf raises
Thu: Push (volume day, lighter weights, more reps)
Fri: Pull (volume day)
Sat: Legs + arms finisher
Sun: Rest
Protein target and progressive overload are tracked weekly by the trainer.',
 'Muscle Gain Diet (approx. 2800 kcal)',
 'Breakfast: 3 eggs + egg whites, oats with milk and whey
Mid-morning: Greek yogurt/curd + fruit
Lunch: Rice or rotis, chicken/paneer curry, dal, salad
Evening: Whey protein shake + banana (post-workout)
Dinner: Rotis, soya/paneer/chicken, sabzi
Before bed: Casein or a glass of milk
Target: 1.6-2 g protein per kg body weight, every day'),
('Maintenance', 'Balanced Fitness (4 days/week)',
 'Mon: Upper body (bench press, rows, shoulder press)
Tue: 25 min cardio of choice + core
Wed: Rest
Thu: Lower body (squats, lunges, leg curls)
Fri: Rest or light activity
Sat: Full-body light session + mobility and stretching
Sun: Rest
Goal: maintain current strength, weight and flexibility.',
 'Maintenance Diet (approx. 2200 kcal)',
 'Breakfast: Poha/upma or oats + milk, 1 fruit
Mid-morning: Buttermilk or coconut water
Lunch: 2 rotis, dal, sabzi, salad, curd
Evening: Tea + roasted makhana or fruit
Dinner: Khichdi or roti-sabzi with paneer/dal
Rules: balanced plate - half vegetables, quarter protein, quarter grains; 2.5 litres water daily')
ON DUPLICATE KEY UPDATE goal = goal;

-- ---------- Sample assigned plans ----------
INSERT INTO workout_plans (member_id, trainer_id, title, details) VALUES
(4, 2, 'Fat-Burn Full Body (5 days/week)',
 'Mon: Full-body circuit 3 rounds + 20 min incline walk
Tue: Cycling 30 min + core
Wed: Upper body + 15 min HIIT
Thu: Rest
Fri: Lower body + cross-trainer
Sat: 40 min steady cardio
Sun: Rest'),
(5, 2, 'Priya - Strength Block Week 1-4',
 'Mon: Squats 4x8, bench press 4x8, rows 4x10
Wed: Deadlift 4x6, overhead press 4x8, pull-ups 4x max
Fri: Leg press 4x10, incline dumbbell press 4x10, curls 3x12
Add 2.5 kg to main lifts every week.');
INSERT INTO diet_plans (member_id, trainer_id, title, details) VALUES
(4, 2, 'Weight Loss Diet (approx. 1800 kcal)',
 'Breakfast: Oats + skim milk + banana
Lunch: 2 rotis, dal, sabzi, salad, curd
Evening: Sprouts + black coffee
Dinner: Grilled paneer, soup, salad
3 litres water daily, no sugar.');

-- ---------- Weight logs ----------
INSERT INTO weight_logs (member_id, weight_kg, log_date) VALUES
(4, 86.5, CURDATE() - INTERVAL 30 DAY),
(4, 85.2, CURDATE() - INTERVAL 15 DAY),
(4, 84.0, CURDATE() - INTERVAL 2 DAY),
(5, 58.0, CURDATE() - INTERVAL 20 DAY),
(5, 59.1, CURDATE() - INTERVAL 5 DAY);
