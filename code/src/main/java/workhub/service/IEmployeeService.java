package workhub.service;

import java.util.List;
import workhub.entity.Employee;

public interface IEmployeeService {
    Employee getEmployeeById(int id);
    List<Employee> getAllEmployees();
    Employee addEmployee(Employee item);
    void updateEmployee(Employee item);
    void deleteEmployee(int id);
    void assignManager(int employeeId, Integer managerId);
    List<Employee> getDirectReports(int managerId);
}
