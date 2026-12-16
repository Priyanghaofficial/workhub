package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class DepartmentService extends Service<Department> implements IDepartmentService {
    private final IPlantService plants;
    private final Store<Employee> employees;

    public DepartmentService(Store<Department> store, IPlantService plants, Store<Employee> employees) {
        super(store, "Department");
        this.plants = plants;
        this.employees = employees;
    }

    public Department getDepartmentById(int id) {
        return find(id);
    }

    public List<Department> getAllDepartments() {
        return store.all();
    }

    public Department addDepartment(Department item) {
        item.setId(0);
        return add(item);
    }

    public void updateDepartment(Department item) {
        update(item);
    }

    public void deleteDepartment(int id) {
        delete(id);
    }

    @Override
    void validate(Department department) {
        plants.getPlantById(department.getPlantId());
    }

    public void addEmployeeToDepartment(int departmentId, int employeeId) {
        store.transaction(() -> {
            getDepartmentById(departmentId);
            Employee old = employees.find(employeeId);
            if (old == null) throw new EmployeeNotFoundException("Employee " + employeeId + " was not found.");
            employees.update(new Employee(old.getId(), old.getFirstName(), old.getLastName(),
                    old.getEmail(), departmentId, old.getManagerId(), old.getHireDate(), old.getSalary()));
            return null;
        });
    }

    public int headcount(int departmentId) {
        Department saved = getDepartmentById(departmentId);
        Department department = new Department(saved.getId(), saved.getDepartmentName(), saved.getPlantId());
        employees.all().stream().filter(employee -> employee.getDepartmentId() == departmentId)
                .forEach(department::addEmployee);
        return department.headcount();
    }
}
