package repository;

import domain.Survey;
import domain.SurveyStatus;
import domain.SurveyVisibility;

import java.util.List;

/**
 * Интерфейс репозитория опросов.
 * Расширяет базовый Repository методами фильтрации.
 */
public interface SurveyRepository extends Repository<Survey> {
    List<Survey> findByCreatorId(String creatorId);
    List<Survey> findByStatus(SurveyStatus status);
    List<Survey> findByVisibility(SurveyVisibility visibility);
}
