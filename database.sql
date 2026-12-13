-- AgriSync database (run this in phpMyAdmin > SQL tab)
CREATE DATABASE IF NOT EXISTS agrisync;
USE agrisync;

CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    exp_date VARCHAR(12),
    crop VARCHAR(30),
    category VARCHAR(30),
    details VARCHAR(100),
    amount DOUBLE
);
