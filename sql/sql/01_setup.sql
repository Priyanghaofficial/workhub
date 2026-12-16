-- Run once in a fresh MySQL 8.0.16+ database.

CREATE DATABASE WorkHubDB;
USE WorkHubDB;

-- Create tables

CREATE TABLE plant (
    plantid INT PRIMARY KEY AUTO_INCREMENT,
    plantname VARCHAR(100) NOT NULL,
    city VARCHAR(50)
);

CREATE TABLE department (
    departmentid INT PRIMARY KEY AUTO_INCREMENT,
    departmentname VARCHAR(100) NOT NULL,
    plantid INT NOT NULL,
    FOREIGN KEY (plantid) REFERENCES plant (plantid)
);

CREATE TABLE employee (
    employeeid INT PRIMARY KEY AUTO_INCREMENT,
    firstname VARCHAR(50) NOT NULL,
    lastname VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    departmentid INT NOT NULL,
    managerid INT,
    hiredate DATE NOT NULL,
    salary DECIMAL(12, 2) NOT NULL CHECK (salary >= 0),
    FOREIGN KEY (departmentid) REFERENCES department (departmentid),
    FOREIGN KEY (managerid) REFERENCES employee (employeeid)
);

CREATE TABLE leaverequest (
    leaveid INT PRIMARY KEY AUTO_INCREMENT,
    employeeid INT NOT NULL,
    leavetype VARCHAR(30) NOT NULL,
    startdate DATE NOT NULL,
    enddate DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected')),
    CHECK (enddate >= startdate),
    FOREIGN KEY (employeeid) REFERENCES employee (employeeid)
);

CREATE TABLE timesheet (
    timesheetid INT PRIMARY KEY AUTO_INCREMENT,
    employeeid INT NOT NULL,
    workdate DATE NOT NULL,
    hoursworked DECIMAL(4, 2) NOT NULL CHECK (hoursworked BETWEEN 0 AND 24),
    overtimehours DECIMAL(4, 2) NOT NULL DEFAULT 0 CHECK (overtimehours BETWEEN 0 AND 24),
    UNIQUE (employeeid, workdate),
    FOREIGN KEY (employeeid) REFERENCES employee (employeeid)
);

CREATE TABLE performancereview (
    reviewid INT PRIMARY KEY AUTO_INCREMENT,
    employeeid INT NOT NULL,
    reviewerid INT NOT NULL,
    reviewdate DATE NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comments VARCHAR(500) NOT NULL,
    FOREIGN KEY (employeeid) REFERENCES employee (employeeid),
    FOREIGN KEY (reviewerid) REFERENCES employee (employeeid)
);

-- Insert 10 fictional sample plants

INSERT INTO plant (plantname, city) VALUES
    ('Chennai Plant', 'Chennai'),
    ('Coimbatore Plant', 'Coimbatore'),
    ('Bengaluru Plant', 'Bengaluru'),
    ('Hyderabad Plant', 'Hyderabad'),
    ('Pune Plant', 'Pune'),
    ('Mumbai Plant', 'Mumbai'),
    ('Delhi Plant', 'Delhi'),
    ('Kochi Plant', 'Kochi'),
    ('Madurai Plant', 'Madurai'),
    ('Salem Plant', 'Salem');

-- Insert 10 departments

INSERT INTO department (departmentname, plantid) VALUES
    ('HR', 1),
    ('IT', 1),
    ('Production', 2),
    ('Finance', 3),
    ('Quality', 4),
    ('Sales', 5),
    ('Maintenance', 6),
    ('Purchase', 7),
    ('Logistics', 8),
    ('Administration', 9);

-- Insert the manager first

INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary)
VALUES ('Rahul', 'K', 'rahul@example.com', 1, NULL, '2020-01-10', 80000);

-- Insert the remaining 9 employees

INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary) VALUES
    ('Priyangha', 'G', 'priyangha@example.com', 2, 1, '2026-06-01', 35000),
    ('Arun', 'S', 'arun@example.com', 3, 1, '2022-03-15', 50000),
    ('Divya', 'R', 'divya@example.com', 4, 1, '2021-07-20', 55000),
    ('Kavin', 'M', 'kavin@example.com', 5, 1, '2023-02-10', 40000),
    ('Sneha', 'P', 'sneha@example.com', 6, 1, '2024-04-12', 32000),
    ('Vijay', 'T', 'vijay@example.com', 7, 1, '2022-08-18', 45000),
    ('Meena', 'B', 'meena@example.com', 8, 1, '2023-09-05', 38000),
    ('Surya', 'N', 'surya@example.com', 9, 1, '2024-11-11', 30000),
    ('Anu', 'D', 'anu@example.com', 10, 1, '2025-01-25', 28000);

-- Insert 10 leave requests
-- First 5 requests get the default Pending status

INSERT INTO leaverequest (employeeid, leavetype, startdate, enddate) VALUES
    (2, 'Casual', '2026-12-01', '2026-12-02'),
    (3, 'Sick', '2026-12-03', '2026-12-03'),
    (4, 'Casual', '2026-12-05', '2026-12-06'),
    (5, 'Annual', '2026-12-10', '2026-12-12'),
    (6, 'Sick', '2026-12-15', '2026-12-15');

INSERT INTO leaverequest (employeeid, leavetype, startdate, enddate, status) VALUES
    (7, 'Annual', '2026-11-22', '2026-11-24', 'Approved'),
    (8, 'Casual', '2026-11-10', '2026-11-11', 'Rejected'),
    (9, 'Sick', '2026-11-12', '2026-11-12', 'Approved'),
    (10, 'Annual', '2026-11-15', '2026-11-17', 'Approved'),
    (2, 'Casual', '2026-11-18', '2026-11-18', 'Rejected');

-- Insert 200 timesheets
-- 10 employees x 20 dates
-- Overtimehours gets the default value 0

INSERT INTO timesheet (employeeid, workdate, hoursworked)
SELECT employeeid,
DATE_ADD('2026-11-01', INTERVAL days.dayno DAY),
8
FROM employee
CROSS JOIN (
    SELECT 0 AS dayno UNION ALL
    SELECT 1 UNION ALL
    SELECT 2 UNION ALL
    SELECT 3 UNION ALL
    SELECT 4 UNION ALL
    SELECT 5 UNION ALL
    SELECT 6 UNION ALL
    SELECT 7 UNION ALL
    SELECT 8 UNION ALL
    SELECT 9 UNION ALL
    SELECT 10 UNION ALL
    SELECT 11 UNION ALL
    SELECT 12 UNION ALL
    SELECT 13 UNION ALL
    SELECT 14 UNION ALL
    SELECT 15 UNION ALL
    SELECT 16 UNION ALL
    SELECT 17 UNION ALL
    SELECT 18 UNION ALL
    SELECT 19
) AS days;

-- Insert 10 performance reviews

INSERT INTO performancereview (employeeid, reviewerid, reviewdate, rating, comments) VALUES
    (2, 1, '2026-11-21', 5, 'Excellent work'),
    (3, 1, '2026-11-21', 4, 'Good performance'),
    (4, 1, '2026-11-21', 5, 'Completed all targets'),
    (5, 1, '2026-11-21', 3, 'Needs improvement'),
    (6, 1, '2026-11-21', 4, 'Good teamwork'),
    (7, 1, '2026-11-21', 4, 'Consistent performance'),
    (8, 1, '2026-11-21', 3, 'Improve communication'),
    (9, 1, '2026-11-21', 4, 'Good progress'),
    (10, 1, '2026-11-21', 1, 'Needs support'),
    (2, 1, '2026-08-21', 4, 'Good learning progress');

