package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import workhub.entity.*;

public class WorkHubServices {
    public final IPlantService plants;
    public final IDepartmentService departments;
    public final IEmployeeService employees;
    public final ILeaveRequestService leaves;
    public final ITimesheetService timesheets;
    public final IPerformanceReviewService reviews;

    public WorkHubServices(DatabaseContext database) {
        Store<Plant> plantsStore = database == null ? new MemoryStore<>() : database.store(Tables.PLANT);
        Store<Department> departmentsStore = database == null ? new MemoryStore<>() : database.store(Tables.DEPARTMENT);
        Store<Employee> employeesStore = database == null ? new MemoryStore<>() : database.store(Tables.EMPLOYEE);
        Store<LeaveRequest> leavesStore = database == null ? new MemoryStore<>() : database.store(Tables.LEAVEREQUEST);
        Store<Timesheet> timesheetsStore = database == null ? new MemoryStore<>() : database.store(Tables.TIMESHEET);
        Store<PerformanceReview> reviewsStore = database == null ? new MemoryStore<>() : database.store(Tables.PERFORMANCEREVIEW);
        plants = new PlantService(plantsStore);
        departments = new DepartmentService(departmentsStore, plants, employeesStore);
        employees = new EmployeeService(employeesStore, departments);
        leaves = new LeaveRequestService(leavesStore, employees);
        timesheets = new TimesheetService(timesheetsStore, employees);
        reviews = new PerformanceReviewService(reviewsStore, employees);
    }
}
