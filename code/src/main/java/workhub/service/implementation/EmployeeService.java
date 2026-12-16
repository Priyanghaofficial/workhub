package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class EmployeeService extends Service<Employee> implements IEmployeeService {
    private final IDepartmentService departments;

    public EmployeeService(Store<Employee> store, IDepartmentService departments) {
        super(store, "Employee");
        this.departments = departments;
    }

    public Employee getEmployeeById(int id) {
        return find(id);
    }

    public List<Employee> getAllEmployees() {
        return store.all();
    }

    public Employee addEmployee(Employee item) {
        item.setId(0);
        return add(item);
    }

    public void updateEmployee(Employee item) {
        update(item);
    }

    public void deleteEmployee(int id) {
        delete(id);
    }

    @Override
    void validate(Employee employee) {
        departments.getDepartmentById(employee.getDepartmentId());
        if (store.all().stream().anyMatch(other -> other.getId() != employee.getId()
                && other.getEmail().equalsIgnoreCase(employee.getEmail())))
            throw new IllegalArgumentException("Email is already in use.");
        Integer managerId = employee.getManagerId();
        Set<Integer> visited = new HashSet<>();
        visited.add(employee.getId());
        while (managerId != null) {
            if (!visited.add(managerId))
                throw new CircularReportingException("That assignment creates a reporting cycle.");
            managerId = getEmployeeById(managerId).getManagerId();
        }
    }

    public void assignManager(int employeeId, Integer managerId) {
        store.transaction(() -> {
            Employee old = getEmployeeById(employeeId);
            updateEmployee(new Employee(old.getId(), old.getFirstName(), old.getLastName(),
                    old.getEmail(), old.getDepartmentId(), managerId, old.getHireDate(), old.getSalary()));
            return null;
        });
    }

    public List<Employee> getDirectReports(int managerId) {
        getEmployeeById(managerId);
        return store.all().stream().filter(employee -> Objects.equals(employee.getManagerId(), managerId)).toList();
    }
}
