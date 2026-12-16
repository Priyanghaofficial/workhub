package workhub.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import workhub.exception.UnauthorizedApprovalException;

public class Manager extends Employee {
    public Manager() {
    }

    public Manager(int id, String firstName, String lastName, String email,
                   int departmentId, Integer managerId, LocalDate hireDate, BigDecimal salary) {
        super(id, firstName, lastName, email, departmentId, managerId, hireDate, salary);
    }

    public void approveLeave(LeaveRequest request) {
        if (getDirectReports().stream().noneMatch(employee -> employee.getId() == request.getEmployeeId()))
            throw new UnauthorizedApprovalException("Only the direct manager can approve leave.");
        request.approve();
    }

    public PerformanceReview conductReview(Employee employee) {
        return new PerformanceReview(0, employee.getId(), getId(), LocalDate.now(), 3, "");
    }

    @Override
    public String role() {
        return "Manager";
    }
}
