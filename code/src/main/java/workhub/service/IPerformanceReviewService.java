package workhub.service;

import java.util.List;
import workhub.entity.PerformanceReview;
import java.time.LocalDate;

public interface IPerformanceReviewService {
    PerformanceReview getPerformanceReviewById(int id);
    List<PerformanceReview> getAllPerformanceReviews();
    PerformanceReview addPerformanceReview(PerformanceReview item);
    void updatePerformanceReview(PerformanceReview item);
    void deletePerformanceReview(int id);
    PerformanceReview submit(PerformanceReview review);
    PerformanceReview conductReview(int employeeId, int reviewerId, LocalDate date, int rating, String comments);
}
