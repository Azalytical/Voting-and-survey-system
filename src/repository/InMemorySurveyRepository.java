package repository;

import domain.Survey;
import domain.SurveyStatus;
import domain.SurveyVisibility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация репозитория опросов в оперативной памяти.
 * Паттерн Repository — инкапсулирует доступ к данным.
 */
public class InMemorySurveyRepository implements SurveyRepository {
    private final Map<String, Survey> surveys = new HashMap<>();

    @Override
    public void add(Survey survey) {
        surveys.put(survey.getId(), survey);
    }

    @Override
    public Survey findById(String id) {
        return surveys.get(id);
    }

    @Override
    public List<Survey> findAll() {
        return new ArrayList<>(surveys.values());
    }

    @Override
    public boolean update(Survey survey) {
        if (!surveys.containsKey(survey.getId())) {
            return false;
        }
        surveys.put(survey.getId(), survey);
        return true;
    }

    @Override
    public boolean delete(String id) {
        return surveys.remove(id) != null;
    }

    @Override
    public List<Survey> findByCreatorId(String creatorId) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : surveys.values()) {
            if (s.getCreatorId().equals(creatorId)) {
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public List<Survey> findByStatus(SurveyStatus status) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : surveys.values()) {
            if (s.getStatus() == status) {
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public List<Survey> findByVisibility(SurveyVisibility visibility) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : surveys.values()) {
            if (s.getVisibility() == visibility) {
                result.add(s);
            }
        }
        return result;
    }
}
