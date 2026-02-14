package repository;

import domain.Vote;

import java.util.List;

/**
 * Интерфейс репозитория голосов.
 * Расширяет базовый Repository методами выборки по пользователю и опросу.
 */
public interface VoteRepository extends Repository<Vote> {
    List<Vote> findByUserAndSurvey(String userId, String surveyId);
    List<Vote> findBySurvey(String surveyId);
    List<Vote> removeByUserAndSurvey(String userId, String surveyId);
}
