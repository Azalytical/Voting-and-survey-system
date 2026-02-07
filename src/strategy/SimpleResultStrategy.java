package strategy;

import model.Survey;
import model.SurveyOption;

// простая стратегия - кто набрал больше голосов, тот и победил
public class SimpleResultStrategy implements ResultStrategy {

    @Override
    public String calculateResults(Survey survey) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Результаты: ").append(survey.getQuestion()).append(" ===\n");

        int totalVotes = survey.getTotalVotes();
        if (totalVotes == 0) {
            sb.append("Никто не проголосовал.\n");
            return sb.toString();
        }

        // находим победителя
        SurveyOption winner = null;
        for (SurveyOption opt : survey.getOptions()) {
            if (winner == null || opt.getVoteCount() > winner.getVoteCount()) {
                winner = opt;
            }
        }

        for (SurveyOption opt : survey.getOptions()) {
            sb.append("  ").append(opt.getText())
              .append(": ").append(opt.getVoteCount()).append(" гол.");
            if (opt == winner) {
                sb.append(" <-- лидер");
            }
            sb.append("\n");
        }

        sb.append("Всего голосов: ").append(totalVotes).append("\n");
        return sb.toString();
    }

    @Override
    public String getName() {
        return "Простой подсчёт (максимум голосов)";
    }
}
