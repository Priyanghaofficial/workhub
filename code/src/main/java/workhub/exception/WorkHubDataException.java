package workhub.exception;

public class WorkHubDataException extends RuntimeException {
    public WorkHubDataException(String message) {
        super(message);
    }

    public WorkHubDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
