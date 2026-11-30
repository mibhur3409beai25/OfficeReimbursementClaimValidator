package exception;

public class InvalidExpenseDateException extends ClaimException {
    public InvalidExpenseDateException(String message) {
        super(message);
    }
}
