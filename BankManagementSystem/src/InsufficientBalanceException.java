/**
 * Business exception thrown when an account has insufficient funds.
 */
public class InsufficientBalanceException extends Exception {

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
