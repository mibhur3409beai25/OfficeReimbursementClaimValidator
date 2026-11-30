package exception;

public class InvalidStatusTransitionException extends ClaimException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
