package workhub.service;

import java.util.List;
import workhub.entity.Department;

public interface IDepartmentService {
    Department getDepartmentById(int id);
    List<Department> getAllDepartments();
    Department addDepartment(Department item);
    void updateDepartment(Department item);
    void deleteDepartment(int id);
    void addEmployeeToDepartment(int departmentId, int employeeId);
    int headcount(int departmentId);
}
