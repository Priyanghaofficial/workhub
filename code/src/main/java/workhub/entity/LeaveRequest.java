package workhub.entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.exception.InvalidLeaveRequestException;
public class LeaveRequest extends Entity {
    private int employeeId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status = "Pending";

    public LeaveRequest() {
    }

    public LeaveRequest(int id, int employeeId, String leaveType, LocalDate startDate, LocalDate endDate, String status) {
        setId(id);
        setEmployeeId(employeeId);
        setLeaveType(leaveType);
        setStartDate(startDate);
        setEndDate(endDate);
        setStatus(status);
        calculateDays();
    }

    public int getLeaveId() {
        return getId();
    }

    public void setLeaveId(int id) {
        setId(id);
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "LeaveRequest #" + getId() + " | employeeId=" + employeeId + " | leaveType=" + leaveType + " | startDate=" + startDate + " | endDate=" + endDate + " | status=" + status;
    }

    public void approve() {
        setStatus("Approved");
    }

    public void reject() {
        setStatus("Rejected");
    }

    public long calculateDays() {
        if (startDate == null || endDate == null || endDate.isBefore(startDate))
            throw new InvalidLeaveRequestException("End date must be on or after start date.");
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public boolean overlaps(LeaveRequest other) {
        return !startDate.isAfter(other.endDate) && !endDate.isBefore(other.startDate);
    }
}
