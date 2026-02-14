package factory;

import domain.MultipleChoiceSurvey;
import domain.SingleChoiceSurvey;
import domain.Survey;

/**
 * Паттерн Factory — создание объектов Survey нужного типа.
 * OCP: для добавления нового типа опроса достаточно добавить новый case,
 * не изменяя существующую логику создания.
 */
public class SurveyFactory {

    /**
     * Создаёт опрос нужного типа.
     *
     * @param id           идентификатор
     * @param title        заголовок опроса
     * @param description  описание
     * @param creatorId    ID создателя
     * @param multipleChoice true — множественный выбор, false — одиночный
     * @return экземпляр Survey соответствующего типа
     */
    public Survey create(String id, String title, String description,
                         String creatorId, boolean multipleChoice) {
        if (multipleChoice) {
            return new MultipleChoiceSurvey(id, title, description, creatorId);
        }
        return new SingleChoiceSurvey(id, title, description, creatorId);
    }
}
