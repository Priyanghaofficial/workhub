package workhub.service.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import workhub.entity.*;

public class ReportGenerator {
    public record Headcount(int departmentId, long count) {}
    public record Rating(int employeeId, double average) {}
    public record Salary(BigDecimal min, BigDecimal max, BigDecimal average) {}

    public List<Headcount> getDepartmentsByHeadcount(List<Employee> employees) {
        return employees.stream().collect(Collectors.groupingBy(Employee::getDepartmentId, Collectors.counting()))
                .entrySet().stream().map(entry -> new Headcount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(Headcount::count).reversed()
                        .thenComparingInt(Headcount::departmentId)).toList();
    }

    public List<LeaveRequest> getEmployeesOnLeaveToday(List<LeaveRequest> requests) {
        LocalDate today = LocalDate.now();
        return requests.stream().filter(leave -> "Approved".equals(leave.getStatus())
                && !today.isBefore(leave.getStartDate()) && !today.isAfter(leave.getEndDate())).toList();
    }

    public Map<Integer, Double> getAverageOvertimeByDepartment(List<Timesheet> timesheets,
                                                               Map<Integer, Integer> departmentLookup) {
        return timesheets.stream().filter(row -> departmentLookup.get(row.getEmployeeId()) != null)
                .collect(Collectors.groupingBy(row -> departmentLookup.get(row.getEmployeeId()),
                        TreeMap::new, Collectors.averagingDouble(row -> row.getOvertimeHours().doubleValue())));
    }

    public List<Rating> getTopRatedEmployees(List<PerformanceReview> reviews, int topN) {
        if (topN <= 0) return List.of();
        return reviews.stream().collect(Collectors.groupingBy(PerformanceReview::getEmployeeId,
                        Collectors.averagingInt(PerformanceReview::getRating)))
                .entrySet().stream().map(entry -> new Rating(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingDouble(Rating::average).reversed()
                        .thenComparingInt(Rating::employeeId)).limit(topN).toList();
    }

    public List<LeaveRequest> getPendingLeaveApprovals(List<LeaveRequest> requests, Manager manager) {
        Set<Integer> ids = manager.getDirectReports().stream().map(Employee::getId).collect(Collectors.toSet());
        return requests.stream().filter(leave -> "Pending".equals(leave.getStatus())
                && ids.contains(leave.getEmployeeId())).toList();
    }

    public Map<Integer, Salary> getSalaryDistributionByDepartment(List<Employee> employees) {
        Map<Integer, List<BigDecimal>> groups = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartmentId, TreeMap::new, Collectors.mapping(Employee::getSalary, Collectors.toList())));
        Map<Integer, Salary> result = new TreeMap<>();
        groups.forEach((department, salaries) -> {
            BigDecimal sum = salaries.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            result.put(department, new Salary(Collections.min(salaries), Collections.max(salaries),
                    sum.divide(BigDecimal.valueOf(salaries.size()), 2, RoundingMode.HALF_UP)));
        });
        return result;
    }
}
