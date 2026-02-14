package service;

import domain.*;
import exception.EntityNotFoundException;
import exception.VotingException;
import factory.SurveyFactory;
import observer.SurveyEventManager;
import repository.SurveyRepository;
import strategy.ResultStrategy;
import util.IdGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис управления опросами.
 * SRP: отвечает только за жизненный цикл опросов (создание, запуск, завершение, удаление).
 * DIP: зависит от интерфейсов SurveyRepository, а не от конкретных реализаций.
 */
public class SurveyService {
    private final SurveyRepository surveyRepository;
    private final SurveyFactory surveyFactory;
    private final SurveyEventManager eventManager;
    private final IdGenerator idGenerator;

    public SurveyService(SurveyRepository surveyRepository, SurveyFactory surveyFactory,
                         SurveyEventManager eventManager, IdGenerator idGenerator) {
        this.surveyRepository = surveyRepository;
        this.surveyFactory = surveyFactory;
        this.eventManager = eventManager;
        this.idGenerator = idGenerator;
    }

    /**
     * Создать новый опрос через фабрику.
     */
    public Survey createSurvey(String title, String description,
                                String creatorId, boolean multipleChoice) {
        String id = idGenerator.next();
        Survey survey = surveyFactory.create(id, title, description, creatorId, multipleChoice);
        surveyRepository.add(survey);
        return survey;
    }

    /**
     * Добавить вариант ответа к опросу (только пока PENDING).
     */
    public SurveyOption addOption(String surveyId, String text) {
        Survey survey = getById(surveyId);
        if (survey.getStatus() != SurveyStatus.PENDING) {
            throw new VotingException("Нельзя добавлять варианты к активному или завершённому опросу.");
        }
        String optId = idGenerator.next();
        SurveyOption option = new SurveyOption(optId, text);
        survey.addOption(option);
        surveyRepository.update(survey);
        return option;
    }

    /**
     * Запустить опрос.
     */
    public void startSurvey(String surveyId, String userId) {
        Survey survey = getById(surveyId);
        if (!survey.getCreatorId().equals(userId)) {
            throw new VotingException("Только создатель может запустить опрос.");
        }
        if (survey.getOptions().size() < 2) {
            throw new VotingException("Для запуска нужно минимум 2 варианта ответа.");
        }
        if (survey.getStatus() != SurveyStatus.PENDING) {
            throw new VotingException("Опрос уже запущен или завершён.");
        }
        survey.setStatus(SurveyStatus.ACTIVE);
        if (survey.getStartDate() == null) {
            survey.setStartDate(LocalDateTime.now());
        }
        surveyRepository.update(survey);
    }

    /**
     * Завершить опрос вручную.
     */
    public void finishSurvey(String surveyId, String userId) {
        Survey survey = getById(surveyId);
        if (!survey.getCreatorId().equals(userId)) {
            throw new VotingException("Только создатель может завершить опрос.");
        }
        if (survey.getStatus() != SurveyStatus.ACTIVE) {
            throw new VotingException("Опрос не активен.");
        }
        survey.setStatus(SurveyStatus.FINISHED);
        survey.setEndDate(LocalDateTime.now());
        surveyRepository.update(survey);
        eventManager.notifySurveyFinished(survey);
    }

    /**
     * Обновить заголовок и описание опроса (только пока PENDING).
     */
    public void updateSurvey(String surveyId, String userId, String newTitle, String newDescription) {
        Survey survey = getById(surveyId);
        if (!survey.getCreatorId().equals(userId)) {
            throw new VotingException("Только создатель может редактировать опрос.");
        }
        if (survey.getStatus() != SurveyStatus.PENDING) {
            throw new VotingException("Нельзя редактировать активный или завершённый опрос.");
        }
        survey.setTitle(newTitle);
        survey.setDescription(newDescription);
        surveyRepository.update(survey);
    }

    /**
     * Удалить опрос (нельзя удалить активный).
     */
    public void deleteSurvey(String surveyId, String userId) {
        Survey survey = getById(surveyId);
        if (!survey.getCreatorId().equals(userId)) {
            throw new VotingException("Только создатель может удалить опрос.");
        }
        if (survey.getStatus() == SurveyStatus.ACTIVE) {
            throw new VotingException("Нельзя удалить активный опрос. Сначала завершите его.");
        }
        surveyRepository.delete(surveyId);
    }

    /**
     * Получить результаты опроса с применением стратегии подсчёта.
     */
    public String getResults(String surveyId, ResultStrategy strategy) {
        Survey survey = getById(surveyId);
        return strategy.calculateResults(survey);
    }

    public Survey getById(String id) {
        Survey survey = surveyRepository.findById(id);
        if (survey == null) {
            throw new EntityNotFoundException("Опрос с id=" + id + " не найден.");
        }
        return survey;
    }

    public List<Survey> getPublicSurveys() {
        return surveyRepository.findByVisibility(SurveyVisibility.PUBLIC);
    }

    public List<Survey> getSurveysByCreator(String creatorId) {
        return surveyRepository.findByCreatorId(creatorId);
    }

    public List<Survey> getAvailableSurveys(String userId) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : surveyRepository.findAll()) {
            if (s.getStatus() == SurveyStatus.ACTIVE) {
                if (s.getVisibility() == SurveyVisibility.PUBLIC
                        || s.getCreatorId().equals(userId)) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    public List<Survey> getAllSurveys() {
        return surveyRepository.findAll();
    }
}
