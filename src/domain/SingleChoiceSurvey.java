package domain;

/**
 * Опрос с одиночным выбором — пользователь может выбрать только один вариант.
 * Демонстрирует наследование от абстрактного класса Survey.
 */
public class SingleChoiceSurvey extends Survey {

    public SingleChoiceSurvey(String id, String title, String description, String creatorId) {
        super(id, title, description, creatorId);
    }

    @Override
    public String getTypeName() {
        return "Одиночный выбор";
    }

    @Override
    public boolean isMultipleChoice() {
        return false;
    }
}
