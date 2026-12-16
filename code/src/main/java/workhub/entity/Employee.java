package workhub.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import workhub.exception.CircularReportingException;
import workhub.exception.InvalidLeaveRequestException;
public class Employee extends Entity {
    private String firstName;
    private String lastName;
    private String email;
    private int departmentId;
    private Integer managerId;
    private LocalDate hireDate;
    private BigDecimal salary = BigDecimal.ZERO;

    public Employee() {
    }

    public Employee(int id, String firstName, String lastName, String email, int departmentId, Integer managerId, LocalDate hireDate, BigDecimal salary) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setDepartmentId(departmentId);
        setManagerId(managerId);
        setHireDate(hireDate);
        setSalary(salary);
    }

    public int getEmployeeId() {
        return getId();
    }

    public void setEmployeeId(int id) {
        setId(id);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getManagerId() {
        return managerId;
    }

    public void setManagerId(Integer managerId) {
        if (managerId != null && managerId == getId()) throw new CircularReportingException("An employee cannot manage themselves.");
        this.managerId = managerId;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        if (salary.signum() < 0) throw new IllegalArgumentException("Salary cannot be negative.");
        this.salary = salary;
    }

    @Override
    public String toString() {
        return "Employee #" + getId() + " | firstName=" + firstName + " | lastName=" + lastName + " | email=" + email + " | departmentId=" + departmentId + " | managerId=" + managerId + " | hireDate=" + hireDate + " | salary=" + salary;
    }

    private final List<Employee> directReports = new ArrayList<>();

    public void addDirectReport(Employee employee) {
        directReports.add(employee);
    }

    public List<Employee> getDirectReports() {
        return List.copyOf(directReports);
    }

    public LeaveRequest requestLeave(LeaveRequest request) {
        if (request.getEmployeeId() != getId())
            throw new InvalidLeaveRequestException("Leave must belong to the employee.");
        request.calculateDays();
        return request;
    }

    public String role() {
        return "Employee";
    }
}
