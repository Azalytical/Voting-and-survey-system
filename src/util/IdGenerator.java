package util;

/**
 * Генератор уникальных идентификаторов.
 * Используется репозиториями и сервисами для создания ID сущностей.
 */
public class IdGenerator {
    private int counter = 0;

    public String next() {
        counter++;
        return String.valueOf(counter);
    }
}
