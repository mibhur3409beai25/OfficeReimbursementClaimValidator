package exception;

public class DuplicateClaimException extends ClaimException {
    public DuplicateClaimException(String message) {
        super(message);
    }
}
