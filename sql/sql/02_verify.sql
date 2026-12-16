USE WorkHubDB;

-- View tables and structures

SHOW TABLES;
DESCRIBE plant;
DESCRIBE department;
DESCRIBE employee;
DESCRIBE leaverequest;
DESCRIBE timesheet;
DESCRIBE performancereview;

-- View records

SELECT * FROM plant;
SELECT * FROM department;
SELECT * FROM employee;
SELECT * FROM leaverequest;
SELECT * FROM timesheet;
SELECT * FROM performancereview;

-- Check record counts

SELECT COUNT(*) AS totalplants FROM plant;
SELECT COUNT(*) AS totaldepartments FROM department;
SELECT COUNT(*) AS totalemployees FROM employee;
SELECT COUNT(*) AS totalleaves FROM leaverequest;
SELECT COUNT(*) AS totaltimesheets FROM timesheet;
SELECT COUNT(*) AS totalreviews FROM performancereview;

-- Valid sample inserts above demonstrate accepted values
-- Check default Pending status

SELECT leaveid, status
FROM leaverequest
WHERE leaveid <= 5;

-- Check default zero overtime

SELECT timesheetid, overtimehours
FROM timesheet
LIMIT 5;

-- Invalid constraint checks
-- Remove -- and run ONE statement at a time
-- Each statement should produce an error

-- Duplicate primary key
-- INSERT INTO plant (plantid, plantname, city)
-- VALUES (1, 'Duplicate Plant', 'Chennai');

-- Duplicate email
-- INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary)
-- VALUES ('Test', 'X', 'rahul@example.com', 1, NULL, '2026-01-01', 30000);

-- Negative salary
-- INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary)
-- VALUES ('Test', 'X', 'negative@example.com', 1, NULL, '2026-01-01', -1000);

-- Negative working hours
-- INSERT INTO timesheet (employeeid, workdate, hoursworked)
-- VALUES (2, '2027-01-01', -1);

-- Rating below 1
-- INSERT INTO performancereview (employeeid, reviewerid, reviewdate, rating, comments)
-- VALUES (2, 1, '2027-01-01', 0, 'Constraint test');

-- Rating above 5
-- INSERT INTO performancereview (employeeid, reviewerid, reviewdate, rating, comments)
-- VALUES (2, 1, '2027-01-01', 6, 'Constraint test');

-- Plant does not exist
-- INSERT INTO department (departmentname, plantid)
-- VALUES ('Test Department', 999);

-- Department does not exist
-- INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary)
-- VALUES ('Test', 'X', 'baddept@example.com', 999, NULL, '2026-01-01', 30000);

-- Manager does not exist
-- INSERT INTO employee (firstname, lastname, email, departmentid, managerid, hiredate, salary)
-- VALUES ('Test', 'X', 'badmanager@example.com', 1, 999, '2026-01-01', 30000);

-- Employee in leave request does not exist
-- INSERT INTO leaverequest (employeeid, leavetype, startdate, enddate)
-- VALUES (999, 'Casual', '2027-01-01', '2027-01-01');

-- Employee in timesheet does not exist
-- INSERT INTO timesheet (employeeid, workdate, hoursworked)
-- VALUES (999, '2027-01-01', 8);

-- Employee receiving the review does not exist
-- INSERT INTO performancereview (employeeid, reviewerid, reviewdate, rating, comments)
-- VALUES (999, 1, '2027-01-01', 4, 'Constraint test');

-- Reviewer does not exist
-- INSERT INTO performancereview (employeeid, reviewerid, reviewdate, rating, comments)
-- VALUES (2, 999, '2027-01-01', 4, 'Constraint test');

-- Hours worked above 24
-- INSERT INTO timesheet (employeeid, workdate, hoursworked) VALUES (2, '2027-01-01', 25);

-- Overtime outside 0 to 24
-- INSERT INTO timesheet (employeeid, workdate, hoursworked, overtimehours) VALUES (2, '2027-01-01', 8, -1);

-- Duplicate day for the same employee
-- INSERT INTO timesheet (employeeid, workdate, hoursworked) VALUES (2, '2026-11-01', 8);

-- Invalid leave status
-- INSERT INTO leaverequest (employeeid, leavetype, startdate, enddate, status)
-- VALUES (2, 'Casual', '2027-01-01', '2027-01-01', 'Unknown');

-- Reversed leave dates
-- INSERT INTO leaverequest (employeeid, leavetype, startdate, enddate)
-- VALUES (2, 'Casual', '2027-01-02', '2027-01-01');
