package strategy;

import domain.Survey;
import domain.SurveyOption;

/**
 * Паттерн Strategy — процентный подсчёт с визуальным графиком.
 */
public class PercentageResultStrategy implements ResultStrategy {

    @Override
    public String calculateResults(Survey survey) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Результаты: ").append(survey.getTitle()).append(" ===\n");

        int totalVotes = survey.getTotalVotes();
        if (totalVotes == 0) {
            sb.append("Никто не проголосовал.\n");
            return sb.toString();
        }

        for (SurveyOption opt : survey.getOptions()) {
            double percent = (opt.getVoteCount() * 100.0) / totalVotes;
            int barLen = (int) (percent / 5);
            StringBuilder bar = new StringBuilder("[");
            for (int i = 0; i < 20; i++) {
                bar.append(i < barLen ? "#" : ".");
            }
            bar.append("]");

            sb.append("  ").append(opt.getText())
              .append(": ").append(String.format("%.1f%%", percent))
              .append(" (").append(opt.getVoteCount()).append(") ")
              .append(bar)
              .append("\n");
        }

        sb.append("Всего голосов: ").append(totalVotes).append("\n");
        return sb.toString();
    }

    @Override
    public String getName() {
        return "Процентный подсчёт с графиком";
    }
}
