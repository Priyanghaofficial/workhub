package workhub.main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import workhub.entity.*;
import workhub.exception.CircularReportingException;

public class DomainDemo {
    public static void main(String[] args) {
        Manager manager = new Manager(1, "Rahul", "K", "rahul@example.com", 1, null, LocalDate.now(), BigDecimal.valueOf(80000));
        Employee employee = new Employee(2, "Arun", "S", "arun@example.com", 1, 1, LocalDate.now(), BigDecimal.valueOf(45000));
        Department department = new Department(1, "IT", 1);
        for (Employee member : List.of(manager, employee)) {
            department.addEmployee(member);
            System.out.println(member.getFirstName() + " works as " + member.role());
        }
        manager.addDirectReport(employee);
        LeaveRequest leave = employee.requestLeave(new LeaveRequest(1, 2, "Casual", LocalDate.now(), LocalDate.now(), "Pending"));
        manager.approveLeave(leave);
        System.out.println("Headcount: " + department.headcount() + ", leave: " + leave.getStatus()
                + ", days: " + leave.calculateDays());
        System.out.println(manager.conductReview(employee));
        try {
            employee.setManagerId(employee.getId());
        } catch (CircularReportingException e) {
            System.out.println("Rule check: " + e.getMessage());
        }
    }
}
