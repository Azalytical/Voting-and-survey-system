package observer;

import domain.Survey;

/**
 * Паттерн Observer — конкретный наблюдатель, выводит уведомления в консоль.
 */
public class ConsoleNotifier implements SurveyObserver {

    @Override
    public void onSurveyFinished(Survey survey) {
        System.out.println("  [Уведомление] Опрос \"" + survey.getTitle() + "\" завершён!");
        System.out.println("  [Уведомление] Всего голосов: " + survey.getTotalVotes());
    }

    @Override
    public void onVoteCast(Survey survey, String userId) {
        System.out.println("  [Уведомление] Новый голос в опросе \"" + survey.getTitle() + "\"");
    }
}
