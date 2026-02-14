package domain;

/**
 * Опрос с множественным выбором — пользователь может выбрать несколько вариантов.
 * Демонстрирует наследование от абстрактного класса Survey.
 */
public class MultipleChoiceSurvey extends Survey {
    private int maxChoices;

    public MultipleChoiceSurvey(String id, String title, String description, String creatorId) {
        super(id, title, description, creatorId);
        this.maxChoices = Integer.MAX_VALUE;
    }

    @Override
    public String getTypeName() {
        return "Множественный выбор";
    }

    @Override
    public boolean isMultipleChoice() {
        return true;
    }

    public int getMaxChoices() {
        return maxChoices;
    }

    public void setMaxChoices(int maxChoices) {
        this.maxChoices = maxChoices;
    }
}
