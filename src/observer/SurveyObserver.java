package observer;

import model.Survey;

// наблюдатель за событиями опроса
public interface SurveyObserver {

    // вызывается когда опрос завершён
    void onSurveyFinished(Survey survey);

    // вызывается когда кто-то проголосовал
    void onVoteCast(Survey survey, String userId);
}
