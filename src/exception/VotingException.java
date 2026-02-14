package exception;

/**
 * Исключение при нарушении правил голосования.
 */
public class VotingException extends RuntimeException {

    public VotingException(String message) {
        super(message);
    }
}
