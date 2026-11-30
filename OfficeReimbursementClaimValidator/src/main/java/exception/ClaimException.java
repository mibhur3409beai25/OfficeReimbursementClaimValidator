package exception;

/** Parent exception for all expected claim-rule failures. */
public class ClaimException extends Exception {
    public ClaimException(String message) {
        super(message);
    }
}
