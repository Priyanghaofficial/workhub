package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class PerformanceReviewService extends Service<PerformanceReview> implements IPerformanceReviewService {
    private final IEmployeeService employees;

    public PerformanceReviewService(Store<PerformanceReview> store, IEmployeeService employees) {
        super(store, "PerformanceReview");
        this.employees = employees;
    }

    public PerformanceReview getPerformanceReviewById(int id) {
        return find(id);
    }

    public List<PerformanceReview> getAllPerformanceReviews() {
        return store.all();
    }

    public PerformanceReview addPerformanceReview(PerformanceReview item) {
        item.setId(0);
        return add(item);
    }

    public void updatePerformanceReview(PerformanceReview item) {
        update(item);
    }

    public void deletePerformanceReview(int id) {
        delete(id);
    }

    public PerformanceReview submit(PerformanceReview review) {
        return addPerformanceReview(review);
    }

    public PerformanceReview conductReview(int employeeId, int reviewerId, LocalDate date,
                                           int rating, String comments) {
        Employee employee = employees.getEmployeeById(employeeId);
        employees.getEmployeeById(reviewerId);
        Manager manager = new Manager();
        manager.setId(reviewerId);
        PerformanceReview review = manager.conductReview(employee);
        review.setReviewDate(date);
        review.setRating(rating);
        review.setComments(comments);
        return submit(review);
    }

    @Override
    void validate(PerformanceReview review) {
        review.submit();
        employees.getEmployeeById(review.getEmployeeId());
        employees.getEmployeeById(review.getReviewerId());
        if (store.all().stream().anyMatch(other -> other.getId() != review.getId()
                && other.getEmployeeId() == review.getEmployeeId()
                && cycle(other.getReviewDate()).equals(cycle(review.getReviewDate()))))
            throw new DuplicateReviewException("This employee already has a review in that quarter.");
    }

    public static String cycle(LocalDate date) {
        return date.getYear() + "-Q" + ((date.getMonthValue() - 1) / 3 + 1);
    }
}
