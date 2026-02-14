package exception;

/**
 * Исключение при ошибке аутентификации или регистрации.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
