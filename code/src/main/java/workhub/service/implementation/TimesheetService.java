package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class TimesheetService extends Service<Timesheet> implements ITimesheetService {
    private final IEmployeeService employees;

    public TimesheetService(Store<Timesheet> store, IEmployeeService employees) {
        super(store, "Timesheet");
        this.employees = employees;
    }

    public Timesheet getTimesheetById(int id) {
        return find(id);
    }

    public List<Timesheet> getAllTimesheets() {
        return store.all();
    }

    public Timesheet addTimesheet(Timesheet item) {
        item.setId(0);
        return add(item);
    }

    public void updateTimesheet(Timesheet item) {
        update(item);
    }

    public void deleteTimesheet(int id) {
        delete(id);
    }

    public Timesheet submit(Timesheet timesheet) {
        return addTimesheet(timesheet);
    }

    @Override
    void validate(Timesheet timesheet) {
        timesheet.validateHours();
        employees.getEmployeeById(timesheet.getEmployeeId());
        if (store.all().stream().anyMatch(other -> other.getId() != timesheet.getId()
                && other.getEmployeeId() == timesheet.getEmployeeId()
                && other.getWorkDate().equals(timesheet.getWorkDate())))
            throw new InvalidTimesheetException("A timesheet already exists for this employee and day.");
    }
}
