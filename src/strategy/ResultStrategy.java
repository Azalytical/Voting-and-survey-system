package strategy;

import model.Survey;

// интерфейс стратегии подсчёта результатов
// разные опросы могут считать по-разному
public interface ResultStrategy {

    // подсчитать и вернуть строку с результатами
    String calculateResults(Survey survey);

    // название стратегии для отображения
    String getName();
}
