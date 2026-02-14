package observer;

import domain.Survey;

/**
 * Паттерн Observer — интерфейс наблюдателя за событиями опроса.
 */
public interface SurveyObserver {
    void onSurveyFinished(Survey survey);
    void onVoteCast(Survey survey, String userId);
}
