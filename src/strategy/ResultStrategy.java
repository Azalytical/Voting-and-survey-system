package strategy;

import domain.Survey;

/**
 * Паттерн Strategy — интерфейс стратегии подсчёта результатов опроса.
 * ISP: узкий интерфейс с единственной ответственностью.
 */
public interface ResultStrategy {
    String calculateResults(Survey survey);
    String getName();
}
