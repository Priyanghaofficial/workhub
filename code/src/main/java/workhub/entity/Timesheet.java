package workhub.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import workhub.exception.InvalidTimesheetException;
public class Timesheet extends Entity {
    private int employeeId;
    private LocalDate workDate;
    private BigDecimal hoursWorked = BigDecimal.ZERO;
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    public Timesheet() {
    }

    public Timesheet(int id, int employeeId, LocalDate workDate, BigDecimal hoursWorked, BigDecimal overtimeHours) {
        setId(id);
        setEmployeeId(employeeId);
        setWorkDate(workDate);
        setHoursWorked(hoursWorked);
        setOvertimeHours(overtimeHours);
    }

    public int getTimesheetId() {
        return getId();
    }

    public void setTimesheetId(int id) {
        setId(id);
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public BigDecimal getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(BigDecimal hoursWorked) {
        if (hoursWorked.signum() < 0 || hoursWorked.compareTo(BigDecimal.valueOf(24)) > 0)
            throw new InvalidTimesheetException("Hours worked must be between 0 and 24.");
        this.hoursWorked = hoursWorked;
    }

    public BigDecimal getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(BigDecimal overtimeHours) {
        if (overtimeHours.signum() < 0 || overtimeHours.compareTo(BigDecimal.valueOf(24)) > 0)
            throw new InvalidTimesheetException("Overtime must be between 0 and 24.");
        this.overtimeHours = overtimeHours;
    }

    @Override
    public String toString() {
        return "Timesheet #" + getId() + " | employeeId=" + employeeId + " | workDate=" + workDate + " | hoursWorked=" + hoursWorked + " | overtimeHours=" + overtimeHours;
    }

    public void validateHours() {
        setHoursWorked(hoursWorked);
        setOvertimeHours(overtimeHours);
    }
}
