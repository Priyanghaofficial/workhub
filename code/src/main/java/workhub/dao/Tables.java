package workhub.dao;

import workhub.entity.*;
import java.time.LocalDate;

public final class Tables {
    public static final Table<Plant> PLANT = new Table<>(
            "plant", "plantid", "plantname, city",
            row -> new Plant(row.getInt("plantid"),
                    row.getString("plantname"),
                    row.getString("city")),
            item -> new Object[] {item.getPlantName(), item.getCity()});

    public static final Table<Department> DEPARTMENT = new Table<>(
            "department", "departmentid", "departmentname, plantid",
            row -> new Department(row.getInt("departmentid"),
                    row.getString("departmentname"),
                    row.getInt("plantid")),
            item -> new Object[] {item.getDepartmentName(), item.getPlantId()});

    public static final Table<Employee> EMPLOYEE = new Table<>(
            "employee", "employeeid", "firstname, lastname, email, departmentid, managerid, hiredate, salary",
            row -> new Employee(row.getInt("employeeid"),
                    row.getString("firstname"),
                    row.getString("lastname"),
                    row.getString("email"),
                    row.getInt("departmentid"),
                    row.getObject("managerid", Integer.class),
                    row.getObject("hiredate", LocalDate.class),
                    row.getBigDecimal("salary")),
            item -> new Object[] {item.getFirstName(), item.getLastName(), item.getEmail(), item.getDepartmentId(), item.getManagerId(), item.getHireDate(), item.getSalary()});

    public static final Table<LeaveRequest> LEAVEREQUEST = new Table<>(
            "leaverequest", "leaveid", "employeeid, leavetype, startdate, enddate, status",
            row -> new LeaveRequest(row.getInt("leaveid"),
                    row.getInt("employeeid"),
                    row.getString("leavetype"),
                    row.getObject("startdate", LocalDate.class),
                    row.getObject("enddate", LocalDate.class),
                    row.getString("status")),
            item -> new Object[] {item.getEmployeeId(), item.getLeaveType(), item.getStartDate(), item.getEndDate(), item.getStatus()});

    public static final Table<Timesheet> TIMESHEET = new Table<>(
            "timesheet", "timesheetid", "employeeid, workdate, hoursworked, overtimehours",
            row -> new Timesheet(row.getInt("timesheetid"),
                    row.getInt("employeeid"),
                    row.getObject("workdate", LocalDate.class),
                    row.getBigDecimal("hoursworked"),
                    row.getBigDecimal("overtimehours")),
            item -> new Object[] {item.getEmployeeId(), item.getWorkDate(), item.getHoursWorked(), item.getOvertimeHours()});

    public static final Table<PerformanceReview> PERFORMANCEREVIEW = new Table<>(
            "performancereview", "reviewid", "employeeid, reviewerid, reviewdate, rating, comments",
            row -> new PerformanceReview(row.getInt("reviewid"),
                    row.getInt("employeeid"),
                    row.getInt("reviewerid"),
                    row.getObject("reviewdate", LocalDate.class),
                    row.getInt("rating"),
                    row.getString("comments")),
            item -> new Object[] {item.getEmployeeId(), item.getReviewerId(), item.getReviewDate(), item.getRating(), item.getComments()});

}
