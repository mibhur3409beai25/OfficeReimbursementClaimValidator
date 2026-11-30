package exception;

public class LimitExceededException extends ClaimException {
    public LimitExceededException(String message) {
        super(message);
    }
}
