package workhub;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import workhub.dao.Store;
import workhub.service.ILeaveRequestService;
import workhub.service.implementation.*;
import workhub.entity.*;
import workhub.exception.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkHubTest {
    private static final LocalDate DAY = LocalDate.of(2026, 6, 1);
    private WorkHubServices services;
    private final ReportGenerator reports = new ReportGenerator();

    @BeforeEach
    void setup() {
        services = new WorkHubServices(null);
        services.plants.addPlant(new Plant(0, "Chennai", "Chennai"));
        services.departments.addDepartment(new Department(0, "IT", 1));
        services.employees.addEmployee(employee("Manager", null));
        services.employees.addEmployee(employee("Arun", 1));
    }

    private Employee employee(String name, Integer manager) {
        return new Employee(0, name, "S", name + "@example.com", 1, manager, DAY, BigDecimal.valueOf(40000));
    }

    private LeaveRequest leave(LocalDate start, LocalDate end) {
        return new LeaveRequest(0, 2, "Casual", start, end, "Pending");
    }

    private Timesheet timesheet(String hours) {
        return new Timesheet(0, 2, DAY, new BigDecimal(hours), BigDecimal.ONE);
    }

    private PerformanceReview review(LocalDate date, int rating) {
        return new PerformanceReview(0, 2, 1, date, rating, "Good");
    }

    @Test
    void reversedDates() {
        assertThrows(InvalidLeaveRequestException.class, () -> leave(DAY, DAY.minusDays(1)));
    }

    @Test
    void sameDayCountsAsOne() {
        assertEquals(1, leave(DAY, DAY).calculateDays());
    }

    @Test
    void approvedLeaveBlocksOverlap() {
        int id = services.leaves.requestLeave(leave(DAY, DAY.plusDays(1))).getId();
        services.leaves.approveLeave(id, 1);
        assertThrows(InvalidLeaveRequestException.class, () -> services.leaves.requestLeave(leave(DAY.plusDays(1), DAY.plusDays(2))));
        assertDoesNotThrow(() -> services.leaves.requestLeave(leave(DAY.plusDays(2), DAY.plusDays(3))));
    }

    @Test
    void insufficientBalanceIncludesRemainingDays() {
        var error = assertThrows(InsufficientLeaveBalanceException.class,
                () -> services.leaves.requestLeave(leave(DAY, DAY.plusDays(10))));
        assertEquals("Remaining Casual leave: 10 day(s).", error.getMessage());
    }

    @Test
    void exactBalanceIsAccepted() {
        assertDoesNotThrow(() -> services.leaves.requestLeave(leave(DAY, DAY.plusDays(9))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "0", "24", "24.5"})
    void hoursBoundaries(String hours) {
        BigDecimal value = new BigDecimal(hours);
        if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(24)) > 0)
            assertThrows(InvalidTimesheetException.class, () -> timesheet(hours));
        else assertDoesNotThrow(() -> services.timesheets.submit(timesheet(hours)));
    }

    @Test
    void duplicateTimesheetRejected() {
        services.timesheets.submit(timesheet("8"));
        assertThrows(InvalidTimesheetException.class, () -> services.timesheets.submit(timesheet("8")));
    }

    @Test
    void onlyDirectManagerCanApprove() {
        int id = services.leaves.requestLeave(leave(DAY, DAY)).getId();
        assertThrows(UnauthorizedApprovalException.class, () -> services.leaves.approveLeave(id, 2));
        assertEquals("Pending", services.leaves.getLeaveRequestById(id).getStatus());
        assertDoesNotThrow(() -> services.leaves.approveLeave(id, 1));
    }

    @Test
    void rejectLeavesBalanceUnchanged() {
        int id = services.leaves.requestLeave(leave(DAY, DAY)).getId();
        services.leaves.rejectLeave(id, 1);
        assertEquals("Rejected", services.leaves.getLeaveRequestById(id).getStatus());
        assertEquals(10, services.leaves.getRemainingBalance(2, "Casual", 2026));
    }

    @Test
    void pendingRequestsAreRecheckedAtApproval() {
        int first = services.leaves.requestLeave(leave(DAY, DAY)).getId();
        int second = services.leaves.requestLeave(leave(DAY, DAY)).getId();
        services.leaves.approveLeave(first, 1);
        assertThrows(InvalidLeaveRequestException.class, () -> services.leaves.approveLeave(second, 1));
    }

    @Test
    void duplicateQuarterRejected() {
        services.reviews.submit(review(DAY, 5));
        assertThrows(DuplicateReviewException.class, () -> services.reviews.submit(review(DAY.plusDays(10), 4)));
        assertDoesNotThrow(() -> services.reviews.submit(review(DAY.plusMonths(1), 4)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 5, 6})
    void ratingBoundaries(int rating) {
        if (rating < 1 || rating > 5)
            assertThrows(IllegalArgumentException.class, () -> review(DAY, rating));
        else assertDoesNotThrow(() -> review(DAY, rating));
    }

    @Test
    void circularReportingRejected() {
        assertThrows(CircularReportingException.class, () -> services.employees.assignManager(1, 2));
        assertThrows(CircularReportingException.class, () -> services.employees.assignManager(2, 2));
        assertDoesNotThrow(() -> services.employees.assignManager(2, null));
    }

    @Test
    void employeeNotFoundMessage() {
        var error = assertThrows(EmployeeNotFoundException.class, () -> services.employees.getEmployeeById(999));
        assertEquals("Employee 999 was not found.", error.getMessage());
        assertDoesNotThrow(() -> services.employees.getEmployeeById(2));
    }

    @Test
    void todayIncludesOnlyActiveApprovedLeave() {
        LocalDate today = LocalDate.now();
        LeaveRequest approved = leave(today, today);
        approved.approve();
        assertEquals(List.of(approved), reports.getEmployeesOnLeaveToday(List.of(approved, leave(today, today))));
        assertTrue(reports.getEmployeesOnLeaveToday(List.of()).isEmpty());
    }

    @Test
    void pendingApprovalForDirectReport() {
        Manager manager = new Manager();
        manager.addDirectReport(services.employees.getEmployeeById(2));
        LeaveRequest pending = leave(DAY, DAY);
        LeaveRequest other = new LeaveRequest(0, 1, "Casual", DAY, DAY, "Pending");
        assertEquals(List.of(pending), reports.getPendingLeaveApprovals(List.of(other, pending), manager));
        assertTrue(reports.getPendingLeaveApprovals(List.of(), manager).isEmpty());
    }

    @Test
    void averageOvertimeAndEmptyInput() {
        assertEquals(Map.of(7, 1.0), reports.getAverageOvertimeByDepartment(List.of(timesheet("8")), Map.of(2, 7)));
        assertTrue(reports.getAverageOvertimeByDepartment(List.of(), Map.of()).isEmpty());
    }

    @Test
    void headcountCanBeRepeated() {
        assertEquals(2, services.departments.headcount(1));
        assertEquals(2, services.departments.headcount(1));
        assertEquals(List.of(new ReportGenerator.Headcount(1, 2)),
                reports.getDepartmentsByHeadcount(services.employees.getAllEmployees()));
    }

    @Test
    void topRatingReturnsRequestedCount() {
        assertEquals(List.of(new ReportGenerator.Rating(2, 4)),
                reports.getTopRatedEmployees(List.of(review(DAY, 3), review(DAY.plusMonths(1), 5)), 1));
    }

    @Test
    void salaryDistribution() {
        assertEquals(new BigDecimal("40000.00"), reports.getSalaryDistributionByDepartment(
                services.employees.getAllEmployees()).get(1).average());
    }

    @Test
    void payrollIncludesTimesheetOvertime() throws Exception {
        var result = new ConcurrencyDemo().payroll(List.of(services.employees.getEmployeeById(2)),
                List.of(timesheet("8")), YearMonth.from(DAY));
        assertEquals(new BigDecimal("8"), result.getFirst().regularHours());
        assertEquals(new BigDecimal("40375.00"), result.getFirst().netPay());
    }

    @Test
    @SuppressWarnings("unchecked")
    void mockedDaoSavesApprovalOnceAndBalanceChanges() {
        Store<LeaveRequest> dao = mock(Store.class);
        LeaveRequest request = leave(DAY, DAY.plusDays(1));
        request.setId(9);
        List<LeaveRequest> table = new java.util.ArrayList<>(List.of(request));
        when(dao.find(9)).thenAnswer(call -> table.getFirst());
        when(dao.all()).thenReturn(table);
        when(dao.transaction(any())).thenCallRealMethod();
        doAnswer(call -> { table.set(0, call.getArgument(0)); return null; }).when(dao).update(any());
        ILeaveRequestService leaveService = new LeaveRequestService(dao, services.employees);
        leaveService.approveLeave(9, 1);
        assertEquals("Approved", table.getFirst().getStatus());
        assertEquals(8, leaveService.getRemainingBalance(2, "Casual", 2026));
        verify(dao, times(1)).update(any());
    }
}
