package workhub.exception;

public class InvalidTimesheetException extends RuntimeException {
    public InvalidTimesheetException(String message) {
        super(message);
    }

    public InvalidTimesheetException(String message, Throwable cause) {
        super(message, cause);
    }
}
