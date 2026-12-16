package workhub.entity;

import java.time.LocalDate;
public class PerformanceReview extends Entity {
    private int employeeId;
    private int reviewerId;
    private LocalDate reviewDate;
    private int rating;
    private String comments;

    public PerformanceReview() {
    }

    public PerformanceReview(int id, int employeeId, int reviewerId, LocalDate reviewDate, int rating, String comments) {
        setId(id);
        setEmployeeId(employeeId);
        setReviewerId(reviewerId);
        setReviewDate(reviewDate);
        setRating(rating);
        setComments(comments);
    }

    public int getReviewId() {
        return getId();
    }

    public void setReviewId(int id) {
        setId(id);
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public int getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
        this.rating = rating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    @Override
    public String toString() {
        return "PerformanceReview #" + getId() + " | employeeId=" + employeeId + " | reviewerId=" + reviewerId + " | reviewDate=" + reviewDate + " | rating=" + rating + " | comments=" + comments;
    }

    public void submit() {
        setRating(rating);
    }
}
