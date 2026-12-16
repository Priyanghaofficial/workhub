package workhub.main;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.function.*;
import java.util.stream.Collectors;
import workhub.dao.DatabaseContext;
import workhub.service.implementation.ConcurrencyDemo;
import workhub.service.implementation.ReportGenerator;
import workhub.service.implementation.WorkHubServices;
import workhub.entity.*;
import workhub.exception.WorkHubDataException;

public class MainModule {
    private final Scanner input = new Scanner(System.in);
    private final WorkHubServices services;
    private YearMonth lastPayroll;

    MainModule(WorkHubServices services) {
        this.services = services;
    }

    public static void main(String[] args) {
        DatabaseContext database = Arrays.asList(args).contains("--memory") ? null : new DatabaseContext();
        try {
            if (database != null) {
                database.verifyConnection();
                System.out.println("Connected to WorkHubDB.");
            }
            MainModule app = new MainModule(new WorkHubServices(database));
            if (database == null) app.seedDemo();
            app.menu();
        } catch (WorkHubDataException e) {
            System.out.println(e.getMessage());
            System.out.println("Check db.properties and run sql/01_setup.sql in MySQL Workbench.");
        }
    }

    private String text(String label) {
        System.out.print(label + ": ");
        return input.nextLine().trim();
    }

    private int number(String label) {
        return Integer.parseInt(text(label));
    }

    private Integer managerId() {
        int id = number("Manager ID (0 for none)");
        return id == 0 ? null : id;
    }

    private LocalDate date(String label) {
        return LocalDate.parse(text(label + " (yyyy-mm-dd)"));
    }

    private BigDecimal money(String label) {
        return new BigDecimal(text(label));
    }

    private <T extends Entity> void crud(IntFunction<T> read, Supplier<List<T>> list, IntFunction<T> form,
                                         Function<T, T> add, Consumer<T> update, IntConsumer delete) {
        System.out.println("1. Find  2. List  3. Add  4. Update  5. Delete  0. Back");
        switch (number("Choice")) {
            case 1 -> System.out.println(read.apply(number("ID")));
            case 2 -> printRows(list.get());
            case 3 -> System.out.println("Added " + add.apply(form.apply(0)));
            case 4 -> {
                int id = number("ID");
                read.apply(id);
                update.accept(form.apply(id));
                System.out.println("Updated.");
            }
            case 5 -> {
                delete.accept(number("ID"));
                System.out.println("Deleted.");
            }
            case 0 -> { }
            default -> System.out.println("Invalid choice.");
        }
    }

    private void menu() {
        while (true) {
            System.out.println("\nWorkHub\n1. Employee  2. Department  3. Plant  4. Leave  5. Timesheet\n"
                    + "6. Review  7. Domain operations  8. Reports  9. Concurrency  0. Exit");
            try {
                switch (number("Choice")) {
                    case 1 -> crud(services.employees::getEmployeeById, services.employees::getAllEmployees,
                            this::employeeForm, services.employees::addEmployee, services.employees::updateEmployee,
                            services.employees::deleteEmployee);
                    case 2 -> crud(services.departments::getDepartmentById, services.departments::getAllDepartments,
                            id -> new Department(id, text("Department name"), number("Plant ID")),
                            services.departments::addDepartment, services.departments::updateDepartment, services.departments::deleteDepartment);
                    case 3 -> crud(services.plants::getPlantById, services.plants::getAllPlants,
                            id -> new Plant(id, text("Plant name"), text("City")),
                            services.plants::addPlant, services.plants::updatePlant, services.plants::deletePlant);
                    case 4 -> crud(services.leaves::getLeaveRequestById, services.leaves::getAllLeaveRequests,
                            this::leaveForm, services.leaves::addLeaveRequest, services.leaves::updateLeaveRequest,
                            services.leaves::deleteLeaveRequest);
                    case 5 -> crud(services.timesheets::getTimesheetById, services.timesheets::getAllTimesheets,
                            this::timesheetForm, services.timesheets::addTimesheet, services.timesheets::updateTimesheet,
                            services.timesheets::deleteTimesheet);
                    case 6 -> crud(services.reviews::getPerformanceReviewById, services.reviews::getAllPerformanceReviews,
                            this::reviewForm, services.reviews::addPerformanceReview, services.reviews::updatePerformanceReview,
                            services.reviews::deletePerformanceReview);
                    case 7 -> domain();
                    case 8 -> reports();
                    case 9 -> concurrency();
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException e) {
                System.out.println("Task failed: " + e.getCause().getMessage());
            } catch (RuntimeException e) {
                System.out.println("Could not complete operation: " + e.getMessage());
            }
        }
    }

    private Employee employeeForm(int id) {
        return new Employee(id, text("First name"), text("Last name"), text("Email"), number("Department ID"),
                managerId(), date("Hire date"), money("Monthly salary"));
    }

    private LeaveRequest leaveForm(int id) {
        return new LeaveRequest(id, number("Employee ID"), text("Leave type (Annual/Casual/Sick)"),
                date("Start date"), date("End date"), "Pending");
    }

    private Timesheet timesheetForm(int id) {
        return new Timesheet(id, number("Employee ID"), date("Work date"), money("Hours worked"), money("Overtime hours"));
    }

    private PerformanceReview reviewForm(int id) {
        return new PerformanceReview(id, number("Employee ID"), number("Reviewer ID"), date("Review date"),
                number("Rating (1-5)"), text("Comments"));
    }

    private void domain() {
        System.out.println("1. Request leave  2. Approve  3. Reject  4. Leave balance  5. Direct reports\n"
                + "6. Assign manager  7. Move employee  8. Department headcount  9. Submit timesheet\n"
                + "10. Conduct review  11. Net pay  12. Offline OOP demo");
        switch (number("Choice")) {
            case 1 -> System.out.println(services.leaves.requestLeave(leaveForm(0)));
            case 2 -> { services.leaves.approveLeave(number("Leave ID"), number("Manager ID")); System.out.println("Approved."); }
            case 3 -> { services.leaves.rejectLeave(number("Leave ID"), number("Manager ID")); System.out.println("Rejected."); }
            case 4 -> System.out.println("Remaining days: " + services.leaves.getRemainingBalance(
                    number("Employee ID"), text("Leave type"), number("Year")));
            case 5 -> printRows(services.employees.getDirectReports(number("Manager ID")));
            case 6 -> { services.employees.assignManager(number("Employee ID"), managerId()); System.out.println("Manager assigned."); }
            case 7 -> { services.departments.addEmployeeToDepartment(number("Department ID"), number("Employee ID")); System.out.println("Employee moved."); }
            case 8 -> System.out.println("Headcount: " + services.departments.headcount(number("Department ID")));
            case 9 -> System.out.println(services.timesheets.submit(timesheetForm(0)));
            case 10 -> System.out.println(services.reviews.conductReview(number("Employee ID"), number("Reviewer ID"),
                    date("Review date"), number("Rating"), text("Comments")));
            case 11 -> {
                Employee employee = services.employees.getEmployeeById(number("Employee ID"));
                System.out.println("Net pay: " + new PayrollRecord(0, employee, money("Gross pay"),
                        money("Deductions")).calculateNetPay());
            }
            case 12 -> DomainDemo.main(new String[0]);
            default -> System.out.println("Invalid choice.");
        }
    }

    private void reports() {
        ReportGenerator report = new ReportGenerator();
        System.out.println("1. Headcount  2. On leave today  3. Average overtime\n"
                + "4. Top rated  5. Pending approvals  6. Salary distribution");
        switch (number("Choice")) {
            case 1 -> printRows(report.getDepartmentsByHeadcount(services.employees.getAllEmployees()));
            case 2 -> printRows(report.getEmployeesOnLeaveToday(services.leaves.getAllLeaveRequests()));
            case 3 -> {
                Map<Integer, Integer> departments = services.employees.getAllEmployees().stream()
                        .collect(Collectors.toMap(Employee::getId, Employee::getDepartmentId));
                printRows(report.getAverageOvertimeByDepartment(services.timesheets.getAllTimesheets(), departments).entrySet());
            }
            case 4 -> printRows(report.getTopRatedEmployees(services.reviews.getAllPerformanceReviews(), number("How many")));
            case 5 -> {
                int id = number("Manager ID");
                Manager manager = new Manager();
                manager.setId(id);
                services.employees.getDirectReports(id).forEach(manager::addDirectReport);
                printRows(report.getPendingLeaveApprovals(services.leaves.getAllLeaveRequests(), manager));
            }
            case 6 -> printRows(report.getSalaryDistributionByDepartment(services.employees.getAllEmployees()).entrySet());
            default -> System.out.println("Invalid choice.");
        }
    }

    private void concurrency() throws InterruptedException, ExecutionException {
        ConcurrencyDemo demo = new ConcurrencyDemo();
        System.out.println("1. Payroll  2. Leave balances  3. Review reminders  4. HR dashboard");
        int choice = number("Choice");
        List<Employee> employees = services.employees.getAllEmployees();
        System.out.println("Started: " + LocalDateTime.now());
        switch (choice) {
            case 1 -> {
                YearMonth month = YearMonth.parse(text("Month (yyyy-mm)"));
                var rows = demo.payroll(employees, services.timesheets.getAllTimesheets(), month);
                printRows(rows);
                System.out.println("Total net pay: " + rows.stream().map(ConcurrencyDemo.PayrollInput::netPay)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                lastPayroll = month;
            }
            case 2 -> printRows(demo.recalculate(employees, services.leaves, number("Department ID"), number("Year")));
            case 3 -> printRows(demo.reminders(employees, services.reviews.getAllPerformanceReviews(), LocalDate.now()));
            case 4 -> System.out.println(demo.dashboard(employees, services.leaves.getAllLeaveRequests(),
                    services.reviews.getAllPerformanceReviews(), lastPayroll));
            default -> System.out.println("Invalid choice.");
        }
        System.out.println("Finished: " + LocalDateTime.now());
    }

    private static void printRows(Collection<?> rows) {
        if (rows.isEmpty()) System.out.println("No records found.");
        else rows.forEach(System.out::println);
    }

    private void seedDemo() {
        System.out.println("In-memory demo. Changes reset at exit.");
        services.plants.addPlant(new Plant(0, "Chennai Plant", "Chennai"));
        services.departments.addDepartment(new Department(0, "IT", 1));
        services.employees.addEmployee(new Employee(0, "Rahul", "K", "rahul@example.com", 1, null, LocalDate.now(), BigDecimal.valueOf(80000)));
        services.employees.addEmployee(new Employee(0, "Arun", "S", "arun@example.com", 1, 1, LocalDate.now(), BigDecimal.valueOf(45000)));
        services.leaves.requestLeave(new LeaveRequest(0, 2, "Casual", LocalDate.now(), LocalDate.now(), "Pending"));
        services.timesheets.submit(new Timesheet(0, 2, LocalDate.now(), BigDecimal.valueOf(8), BigDecimal.ONE));
    }
}
