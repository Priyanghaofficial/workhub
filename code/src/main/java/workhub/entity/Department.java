package workhub.entity;

import java.util.ArrayList;
import java.util.List;
public class Department extends Entity {
    private String departmentName;
    private int plantId;

    public Department() {
    }

    public Department(int id, String departmentName, int plantId) {
        setId(id);
        setDepartmentName(departmentName);
        setPlantId(plantId);
    }

    public int getDepartmentId() {
        return getId();
    }

    public void setDepartmentId(int id) {
        setId(id);
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    @Override
    public String toString() {
        return "Department #" + getId() + " | departmentName=" + departmentName + " | plantId=" + plantId;
    }

    private final List<Employee> employees = new ArrayList<>();

    public void addEmployee(Employee employee) {
        employees.add(employee);
    }

    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    }

    public int headcount() {
        return employees.size();
    }
}
