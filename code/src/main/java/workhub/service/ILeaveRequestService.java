package workhub.service;

import java.util.List;
import workhub.entity.LeaveRequest;

public interface ILeaveRequestService {
    LeaveRequest getLeaveRequestById(int id);
    List<LeaveRequest> getAllLeaveRequests();
    LeaveRequest addLeaveRequest(LeaveRequest item);
    void updateLeaveRequest(LeaveRequest item);
    void deleteLeaveRequest(int id);
    LeaveRequest requestLeave(LeaveRequest request);
    void approveLeave(int leaveId, int managerId);
    void rejectLeave(int leaveId, int managerId);
    long getRemainingBalance(int employeeId, String leaveType, int year);
}
