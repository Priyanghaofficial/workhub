package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class LeaveRequestService extends Service<LeaveRequest> implements ILeaveRequestService {
    private final IEmployeeService employees;

    public LeaveRequestService(Store<LeaveRequest> store, IEmployeeService employees) {
        super(store, "LeaveRequest");
        this.employees = employees;
    }

    public LeaveRequest getLeaveRequestById(int id) {
        return find(id);
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        return store.all();
    }

    public LeaveRequest addLeaveRequest(LeaveRequest item) {
        item.setId(0);
        return add(item);
    }

    public void updateLeaveRequest(LeaveRequest item) {
        update(item);
    }

    public void deleteLeaveRequest(int id) {
        delete(id);
    }

    public LeaveRequest requestLeave(LeaveRequest request) {
        return addLeaveRequest(request);
    }

    @Override
    void validate(LeaveRequest request) {
        if (!"Pending".equals(request.getStatus()))
            throw new InvalidLeaveRequestException("New or edited leave must be pending.");
        validateRequest(request);
    }

    @Override
    void validateUpdate(LeaveRequest request, LeaveRequest previous) {
        requirePending(previous);
        validate(request);
    }

    private void validateRequest(LeaveRequest request) {
        employees.getEmployeeById(request.getEmployeeId()).requestLeave(request);
        int year = request.getStartDate().getYear();
        if (request.getEndDate().getYear() != year)
            throw new InvalidLeaveRequestException("Enter separate leave requests for each calendar year.");
        List<LeaveRequest> approved = approvedLeave(request.getEmployeeId()).stream()
                .filter(other -> other.getId() != request.getId()).toList();
        if (approved.stream().anyMatch(request::overlaps))
            throw new InvalidLeaveRequestException("Request overlaps approved leave.");
        long remaining = remaining(approved, request.getLeaveType(), year);
        if (request.calculateDays() > remaining)
            throw new InsufficientLeaveBalanceException("Remaining " + request.getLeaveType() + " leave: " + remaining + " day(s).");
    }

    private List<LeaveRequest> approvedLeave(int employeeId) {
        return store.all().stream().filter(item -> item.getEmployeeId() == employeeId
                && "Approved".equals(item.getStatus())).toList();
    }

    private long remaining(List<LeaveRequest> approved, String type, int year) {
        int allowance = switch (type) {
            case "Annual" -> 20;
            case "Casual", "Sick" -> 10;
            default -> throw new InvalidLeaveRequestException("Use Annual, Casual or Sick.");
        };
        LocalDate first = LocalDate.of(year, 1, 1);
        LocalDate last = first.plusYears(1).minusDays(1);
        long used = 0;
        for (LeaveRequest leave : approved) {
            if (!type.equals(leave.getLeaveType()) || leave.getEndDate().isBefore(first)
                    || leave.getStartDate().isAfter(last)) continue;
            LocalDate start = leave.getStartDate().isBefore(first) ? first : leave.getStartDate();
            LocalDate end = leave.getEndDate().isAfter(last) ? last : leave.getEndDate();
            used += ChronoUnit.DAYS.between(start, end) + 1;
        }
        return Math.max(0, allowance - used);
    }

    public long getRemainingBalance(int employeeId, String leaveType, int year) {
        employees.getEmployeeById(employeeId);
        return remaining(approvedLeave(employeeId), leaveType, year);
    }

    private void requirePending(LeaveRequest request) {
        if (!"Pending".equals(request.getStatus()))
            throw new InvalidLeaveRequestException("Only a pending request can be changed.");
    }

    public void approveLeave(int leaveId, int managerId) {
        decide(leaveId, managerId, true);
    }

    public void rejectLeave(int leaveId, int managerId) {
        decide(leaveId, managerId, false);
    }

    private void decide(int leaveId, int managerId, boolean approve) {
        store.transaction(() -> {
            LeaveRequest current = getLeaveRequestById(leaveId);
            requirePending(current);
            Employee employee = employees.getEmployeeById(current.getEmployeeId());
            if (!Objects.equals(employee.getManagerId(), managerId))
                throw new UnauthorizedApprovalException("Only the direct manager can decide leave.");
            LeaveRequest request = new LeaveRequest(current.getId(), current.getEmployeeId(),
                    current.getLeaveType(), current.getStartDate(), current.getEndDate(), current.getStatus());
            if (approve) {
                validateRequest(request);
                Manager manager = new Manager();
                manager.setId(managerId);
                manager.addDirectReport(employee);
                manager.approveLeave(request);
            } else {
                request.reject();
            }
            store.update(request);
            return null;
        });
    }
}
