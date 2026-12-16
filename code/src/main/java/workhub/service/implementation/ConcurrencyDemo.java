package workhub.service.implementation;

import workhub.service.ILeaveRequestService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import workhub.entity.*;

public class ConcurrencyDemo {
    public record PayrollInput(int employeeId, BigDecimal regularHours, BigDecimal overtime, BigDecimal netPay) {}
    public record LeaveBalance(int employeeId, long annual, long casual, long sick) {}
    public record Reminder(int managerId, int employeeId) {}
    public record Dashboard(long headcount, long pendingLeave, double reviewCompletion, String payrollStatus) {}

    private static <T> List<T> run(List<Callable<T>> jobs) throws InterruptedException, ExecutionException {
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            List<T> results = new ArrayList<>();
            for (Future<T> future : pool.invokeAll(jobs)) results.add(future.get());
            return results;
        }
    }

    public List<PayrollInput> payroll(List<Employee> employees, List<Timesheet> timesheets, YearMonth month)
            throws InterruptedException, ExecutionException {
        Map<Integer, List<Timesheet>> byEmployee = timesheets.stream()
                .filter(row -> YearMonth.from(row.getWorkDate()).equals(month))
                .collect(Collectors.groupingBy(Timesheet::getEmployeeId));
        List<Callable<PayrollInput>> jobs = new ArrayList<>();
        for (Employee employee : employees) {
            jobs.add(() -> {
                BigDecimal hours = BigDecimal.ZERO;
                BigDecimal overtime = BigDecimal.ZERO;
                for (Timesheet row : byEmployee.getOrDefault(employee.getId(), List.of())) {
                    hours = hours.add(row.getHoursWorked());
                    overtime = overtime.add(row.getOvertimeHours());
                }
                BigDecimal hourly = employee.getSalary().divide(BigDecimal.valueOf(160), 8, RoundingMode.HALF_UP);
                BigDecimal gross = employee.getSalary().add(overtime.multiply(hourly).multiply(new BigDecimal("1.5")))
                        .setScale(2, RoundingMode.HALF_UP);
                PayrollRecord record = new PayrollRecord(0, employee, gross, BigDecimal.ZERO);
                return new PayrollInput(employee.getId(), hours, overtime, record.calculateNetPay());
            });
        }
        return run(jobs);
    }

    public List<LeaveBalance> recalculate(List<Employee> employees, ILeaveRequestService leaves, int departmentId, int year)
            throws InterruptedException, ExecutionException {
        List<Callable<LeaveBalance>> jobs = new ArrayList<>();
        for (Employee employee : employees) {
            int id = employee.getId();
            if (employee.getDepartmentId() == departmentId)
                jobs.add(() -> new LeaveBalance(id, leaves.getRemainingBalance(id, "Annual", year),
                        leaves.getRemainingBalance(id, "Casual", year), leaves.getRemainingBalance(id, "Sick", year)));
        }
        return run(jobs);
    }

    private Set<Integer> reviewed(List<PerformanceReview> reviews, LocalDate date) {
        return reviews.stream().filter(review -> PerformanceReviewService.cycle(review.getReviewDate())
                        .equals(PerformanceReviewService.cycle(date)))
                .map(PerformanceReview::getEmployeeId).collect(Collectors.toSet());
    }

    public Queue<Reminder> reminders(List<Employee> employees, List<PerformanceReview> reviews, LocalDate date)
            throws InterruptedException, ExecutionException {
        Set<Integer> completed = reviewed(reviews, date);
        Queue<Reminder> queue = new ConcurrentLinkedQueue<>();
        List<Callable<Boolean>> jobs = new ArrayList<>();
        for (Employee employee : employees) {
            jobs.add(() -> {
                Integer manager = employee.getManagerId();
                return manager != null && !completed.contains(employee.getId())
                        && queue.add(new Reminder(manager, employee.getId()));
            });
        }
        run(jobs);
        return queue;
    }

    public Dashboard dashboard(List<Employee> employees, List<LeaveRequest> leaves,
                               List<PerformanceReview> reviews, YearMonth payrollRun)
            throws InterruptedException, ExecutionException {
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            Future<Long> headcount = pool.submit(() -> (long) employees.size());
            Future<Long> pending = pool.submit(() -> leaves.stream().filter(leave -> "Pending".equals(leave.getStatus())).count());
            Future<Double> completion = pool.submit(() -> {
                Set<Integer> completed = reviewed(reviews, LocalDate.now());
                long count = employees.stream().filter(employee -> completed.contains(employee.getId())).count();
                return employees.isEmpty() ? 0.0 : 100.0 * count / employees.size();
            });
            Future<String> payrollStatus = pool.submit(() -> payrollRun == null ? "Not run in this session" : "Run for " + payrollRun);
            return new Dashboard(headcount.get(), pending.get(), completion.get(), payrollStatus.get());
        }
    }
}
