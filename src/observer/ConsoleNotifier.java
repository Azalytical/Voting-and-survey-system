package observer;

import model.Survey;

// уведомления в консоль - просто выводит что произошло
public class ConsoleNotifier implements SurveyObserver {

    @Override
    public void onSurveyFinished(Survey survey) {
        System.out.println("[Уведомление] Опрос \"" + survey.getQuestion() + "\" завершён!");
        System.out.println("[Уведомление] Всего голосов: " + survey.getTotalVotes());
    }

    @Override
    public void onVoteCast(Survey survey, String userId) {
        System.out.println("[Уведомление] Новый голос в опросе \"" + survey.getQuestion() + "\"");
    }
}
