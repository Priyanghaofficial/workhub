package workhub.service;

import java.util.List;
import workhub.entity.Timesheet;

public interface ITimesheetService {
    Timesheet getTimesheetById(int id);
    List<Timesheet> getAllTimesheets();
    Timesheet addTimesheet(Timesheet item);
    void updateTimesheet(Timesheet item);
    void deleteTimesheet(int id);
    Timesheet submit(Timesheet timesheet);
}
