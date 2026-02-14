package observer;

import domain.Survey;

import java.util.ArrayList;
import java.util.List;

/**
 * Паттерн Observer — менеджер событий, рассылает уведомления подписчикам.
 */
public class SurveyEventManager {
    private final List<SurveyObserver> observers = new ArrayList<>();

    public void subscribe(SurveyObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(SurveyObserver observer) {
        observers.remove(observer);
    }

    public void notifySurveyFinished(Survey survey) {
        for (SurveyObserver obs : observers) {
            obs.onSurveyFinished(survey);
        }
    }

    public void notifyVoteCast(Survey survey, String userId) {
        for (SurveyObserver obs : observers) {
            obs.onVoteCast(survey, userId);
        }
    }
}
