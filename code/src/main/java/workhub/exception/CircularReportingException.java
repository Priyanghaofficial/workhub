package workhub.exception;

public class CircularReportingException extends RuntimeException {
    public CircularReportingException(String message) {
        super(message);
    }

    public CircularReportingException(String message, Throwable cause) {
        super(message, cause);
    }
}
