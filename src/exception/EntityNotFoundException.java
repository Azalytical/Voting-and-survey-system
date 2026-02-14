package exception;

/**
 * Исключение при попытке обратиться к несуществующей сущности.
 */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
