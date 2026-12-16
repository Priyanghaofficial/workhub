package workhub.exception;

public class UnauthorizedApprovalException extends RuntimeException {
    public UnauthorizedApprovalException(String message) {
        super(message);
    }

    public UnauthorizedApprovalException(String message, Throwable cause) {
        super(message, cause);
    }
}
