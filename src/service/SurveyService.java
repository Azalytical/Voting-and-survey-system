package service;

import model.*;
import observer.SurveyEventManager;
import storage.DataStore;
import strategy.ResultStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// сервис для управления опросами
public class SurveyService {
    private final DataStore dataStore;
    private final SurveyEventManager eventManager;

    public SurveyService(DataStore dataStore, SurveyEventManager eventManager) {
        this.dataStore = dataStore;
        this.eventManager = eventManager;
    }

    // создать новый опрос
    public Survey createSurvey(String question, String description, String creatorId) {
        String id = dataStore.generateId();
        Survey survey = new Survey(id, question, description, creatorId);
        dataStore.addSurvey(survey);
        return survey;
    }

    // добавить вариант ответа
    public SurveyOption addOption(String surveyId, String text) {
        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null || survey.getStatus() != SurveyStatus.PENDING) {
            return null;
        }
        String optId = dataStore.generateId();
        SurveyOption option = new SurveyOption(optId, text);
        survey.addOption(option);
        return option;
    }

    // запустить опрос
    public boolean startSurvey(String surveyId, String userId) {
        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null) return false;
        if (!survey.getCreatorId().equals(userId)) return false; // только создатель может
        if (survey.getOptions().size() < 2) return false; // минимум 2 варианта нужно
        if (survey.getStatus() != SurveyStatus.PENDING) return false;

        survey.setStatus(SurveyStatus.ACTIVE);
        if (survey.getStartDate() == null) {
            survey.setStartDate(LocalDateTime.now());
        }
        return true;
    }

    // завершить опрос вручную
    public boolean finishSurvey(String surveyId, String userId) {
        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null) return false;
        if (!survey.getCreatorId().equals(userId)) return false;
        if (survey.getStatus() != SurveyStatus.ACTIVE) return false;

        survey.setStatus(SurveyStatus.FINISHED);
        survey.setEndDate(LocalDateTime.now());
        eventManager.notifySurveyFinished(survey);
        return true;
    }

    // проверить и обновить статусы опросов (вдруг время вышло)
    public void checkExpiredSurveys() {
        for (Survey survey : dataStore.getAllSurveys()) {
            if (survey.getStatus() == SurveyStatus.ACTIVE && survey.isExpired()) {
                survey.setStatus(SurveyStatus.FINISHED);
                eventManager.notifySurveyFinished(survey);
            }
        }
    }

    // получить результаты опроса
    public String getResults(String surveyId, ResultStrategy strategy) {
        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null) return "Опрос не найден.";
        return strategy.calculateResults(survey);
    }

    public Survey getById(String id) {
        return dataStore.getSurveyById(id);
    }

    // получить все публичные опросы
    public List<Survey> getPublicSurveys() {
        List<Survey> result = new ArrayList<>();
        for (Survey s : dataStore.getAllSurveys()) {
            if (s.getVisibility() == SurveyVisibility.PUBLIC) {
                result.add(s);
            }
        }
        return result;
    }

    // получить опросы пользователя (которые он создал)
    public List<Survey> getSurveysByCreator(String creatorId) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : dataStore.getAllSurveys()) {
            if (s.getCreatorId().equals(creatorId)) {
                result.add(s);
            }
        }
        return result;
    }

    // получить доступные для голосования опросы
    public List<Survey> getAvailableSurveys(String userId) {
        List<Survey> result = new ArrayList<>();
        for (Survey s : dataStore.getAllSurveys()) {
            if (s.getStatus() == SurveyStatus.ACTIVE) {
                if (s.getVisibility() == SurveyVisibility.PUBLIC
                        || s.getCreatorId().equals(userId)) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    // удалить опрос (только создатель и только пока не активен)
    public boolean deleteSurvey(String surveyId, String userId) {
        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null) return false;
        if (!survey.getCreatorId().equals(userId)) return false;
        if (survey.getStatus() == SurveyStatus.ACTIVE) return false;
        return dataStore.removeSurvey(surveyId);
    }
}
