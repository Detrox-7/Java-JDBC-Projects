CREATE DATABASE IF NOT EXISTS jdbc_practice;
USE jdbc_practice;
CREATE TABLE IF NOT EXISTS products(id INT PRIMARY KEY AUTO_INCREMENT,name VARCHAR(100) NOT NULL,price DECIMAL(12,2) NOT NULL,created_date DATE);
CREATE TABLE IF NOT EXISTS students(id INT PRIMARY KEY AUTO_INCREMENT,name VARCHAR(100) NOT NULL,email VARCHAR(120) NOT NULL UNIQUE,age INT NOT NULL,course VARCHAR(60),marks DECIMAL(5,2)) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS accounts(id INT PRIMARY KEY,holder_name VARCHAR(100) NOT NULL,balance DECIMAL(12,2) NOT NULL DEFAULT 0) ENGINE=InnoDB;
INSERT INTO students(name,email,age,course,marks) SELECT 'Asha','asha.seed@mail.com',20,'Java',80 WHERE NOT EXISTS(SELECT 1 FROM students WHERE email='asha.seed@mail.com');
INSERT INTO students(name,email,age,course,marks) SELECT 'Ravi','ravi.seed@mail.com',21,'JDBC',86 WHERE NOT EXISTS(SELECT 1 FROM students WHERE email='ravi.seed@mail.com');
INSERT INTO accounts(id,holder_name,balance) VALUES(1,'Account One',5000),(2,'Account Two',3000) ON DUPLICATE KEY UPDATE holder_name=VALUES(holder_name);
