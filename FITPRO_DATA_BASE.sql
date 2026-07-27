create database fitapp ;
use fitapp;

-- ===================================
-- 1. USERS TABLE
-- ===================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    gender VARCHAR(10),
    age INT,
    username VARCHAR(50),
    password VARCHAR(255),
    height_cm DECIMAL(5,2),
    weight_kg DECIMAL(6,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===================================
-- 2. BMI HISTORY TABLE
-- ===================================
CREATE TABLE bmi_history (
    user_id INT,
    bmi DECIMAL(5,2),
    height_cm DECIMAL(5,2),
    weight_kg DOUBLE,
    recorded_at DATE,
    PRIMARY KEY (user_id, recorded_at),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ===================================
-- 3. BMI SUGGESTIONS TABLE
-- ===================================
CREATE TABLE bmi_suggestions (
    suggestion_id INT AUTO_INCREMENT PRIMARY KEY,
    min_bmi DOUBLE,
    max_bmi DOUBLE,
    suggestion TEXT
);

-- ===================================
-- 4. FOOD ITEMS TABLE
-- ===================================
CREATE TABLE food_items (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    category ENUM('breakfast','lunch','dinner','side'),
    name VARCHAR(100),
    protein_per_100g DECIMAL(6,2),
    calories_per_100g DECIMAL(6,2)
);

-- ===================================
-- 5. WORKOUTS TABLE
-- ===================================
CREATE TABLE workouts (
    workout_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    calories_per_min DECIMAL(6,2)
);

-- ===================================
-- 6. DAILY DATA TABLE
-- ===================================
CREATE TABLE daily_data (
    user_id INT,
    date DATE,
    weight_kg DECIMAL(6,2),
    protein_total_g DECIMAL(8,2),
    calories_gained DECIMAL(8,2),
    calories_burned DECIMAL(8,2),
    net_calorie DECIMAL(8,2),

    PRIMARY KEY (user_id, date),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);


 -- Regular Fitness Workouts
INSERT INTO workouts (name, calories_per_min) VALUES
('Walking', 4.00),
('Jogging', 8.00),
('Cycling', 7.00),
('Yoga', 3.00),
('Skipping Rope', 10.00);

-- Weight Loss Workouts
INSERT INTO workouts (name, calories_per_min) VALUES
('HIIT', 12.00),
('Running', 11.00),
('Aerobics', 9.00),
('Swimming', 10.00),
('Stair Climbing', 8.00);

-- Weight Gain (Strength / Muscle Building) Workouts
INSERT INTO workouts (name, calories_per_min) VALUES
('Weight Lifting', 7.00),
('Push-Ups', 6.00),
('Pull-Ups', 7.00),
('Squats', 6.00),
('Bench Press', 8.00);


INSERT INTO bmi_suggestions (min_bmi, max_bmi, suggestion) VALUES
-- Underweight
(0, 18.4, 'You are underweight. Focus on a calorie surplus diet rich in proteins, complex carbs, and healthy fats. 
Include foods like rice, chapati, paneer, eggs, bananas, peanut butter, and milk. 
Strength training (weight lifting, squats, push-ups) 4–5 times per week will help you build muscle mass.'),

-- Normal / Healthy
(18.5, 24.9, 'You are in a healthy BMI range. Maintain a balanced diet with vegetables, lean proteins, fruits, and whole grains. 
Include 30–45 minutes of regular exercise (walking, jogging, or yoga). 
Stay consistent with hydration and sleep to sustain overall fitness.'),

-- Overweight
(25.0, 29.9, 'You are overweight. Focus on a calorie deficit by avoiding oily, fried, and processed foods. 
Eat more vegetables, salads, pulses, and lean protein like chicken/fish. 
Workouts such as running, swimming, cycling, and HIIT 5–6 days per week will help in fat reduction. 
Track daily calories and protein for sustainable weight loss.'),

-- Obese (Class I & II)
(30.0, 34.9, 'Your BMI is in the obese range. Start with low-impact exercises like brisk walking, yoga, or swimming to avoid joint stress. 
Adopt a calorie-controlled diet with fewer refined carbs and more fiber-rich foods. 
Avoid sugary drinks, fried items, and fast food. 
Work with progressive intensity workouts and consult a trainer or doctor if needed.'),

-- Severe Obesity (Class III)
(35.0, 100.0, 'You are severely obese. Focus strongly on lifestyle changes. 
Begin with gentle activities (walking, yoga, water aerobics) and gradually build stamina. 
Adopt a strict diet with portion control, focusing on fruits, vegetables, whole grains, and lean protein. 
Avoid fast foods, sweets, and high-calorie snacks. 
Seek guidance from a nutritionist or doctor for a structured weight loss plan.');

-- Breakfast items
INSERT INTO food_items (category, name, calories_per_100g, protein_per_100g) VALUES
('Breakfast', 'Idli (2 pcs)', 120, 4.0),
('Breakfast', 'Dosa (1 pc)', 168, 3.0),
('Breakfast', 'Upma (1 cup)', 180, 5.0),
('Breakfast', 'Pongal (1 cup)', 220, 6.0);

-- Lunch items
INSERT INTO food_items (category, name, calories_per_100g, protein_per_100g) VALUES
('Lunch', 'Sambar Rice (1 cup)', 300, 8.0),
('Lunch', 'Curd Rice (1 cup)', 275, 7.0),
('Lunch', 'Lemon Rice (1 cup)', 290, 5.0),
('Lunch', 'Vegetable Biryani (1 cup)', 330, 6.5);

-- Dinner items
INSERT INTO food_items (category, name, calories_per_100g, protein_per_100g) VALUES
('Dinner', 'Chapati (2 pcs)', 200, 6.0),
('Dinner', 'Vegetable Kurma (1 cup)', 250, 7.0),
('Dinner', 'Tomato Rice (1 cup)', 280, 5.0),
('Dinner', 'Rasam Rice (1 cup)', 260, 6.0);
