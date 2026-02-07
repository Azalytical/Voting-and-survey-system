package service;

import model.*;
import observer.SurveyEventManager;
import storage.DataStore;

import java.util.List;

// сервис голосования
public class VoteService {
    private final DataStore dataStore;
    private final SurveyEventManager eventManager;

    public VoteService(DataStore dataStore, SurveyEventManager eventManager) {
        this.dataStore = dataStore;
        this.eventManager = eventManager;
    }

    // проголосовать за один вариант (для single choice)
    public String voteSingle(String userId, String surveyId, String optionId) {
        // проверки
        String error = validateVote(userId, surveyId);
        if (error != null) return error;

        Survey survey = dataStore.getSurveyById(surveyId);
        User user = dataStore.getUserById(userId);

        // проверяем тип опроса
        if (survey.getType() != SurveyType.SINGLE_CHOICE) {
            return "Этот опрос с множественным выбором, используйте другой метод.";
        }

        // проверяем не голосовал ли уже
        List<Vote> existing = dataStore.getVotesByUserAndSurvey(userId, surveyId);
        if (!existing.isEmpty()) {
            if (!survey.isAllowChangeVote()) {
                return "Вы уже голосовали в этом опросе.";
            }
            // убираем старые голоса
            removeOldVotes(userId, surveyId);
        }

        // ищем выбранный вариант
        SurveyOption option = findOption(survey, optionId);
        if (option == null) {
            return "Вариант ответа не найден.";
        }

        // создаём голос
        Vote vote = new Vote(dataStore.generateId(), userId, surveyId, optionId);
        dataStore.addVote(vote);
        option.incrementVotes();

        eventManager.notifyVoteCast(survey, userId);
        return null; // всё ок, ошибки нет
    }

    // проголосовать за несколько вариантов (для multiple choice)
    public String voteMultiple(String userId, String surveyId, List<String> optionIds) {
        String error = validateVote(userId, surveyId);
        if (error != null) return error;

        Survey survey = dataStore.getSurveyById(surveyId);

        if (survey.getType() != SurveyType.MULTIPLE_CHOICE) {
            return "Этот опрос с одиночным выбором.";
        }

        if (optionIds.isEmpty()) {
            return "Нужно выбрать хотя бы один вариант.";
        }

        // проверяем не голосовал ли уже
        List<Vote> existing = dataStore.getVotesByUserAndSurvey(userId, surveyId);
        if (!existing.isEmpty()) {
            if (!survey.isAllowChangeVote()) {
                return "Вы уже голосовали в этом опросе.";
            }
            removeOldVotes(userId, surveyId);
        }

        // проверяем все варианты
        for (String optId : optionIds) {
            if (findOption(survey, optId) == null) {
                return "Вариант ответа " + optId + " не найден.";
            }
        }

        // голосуем за все выбранные
        for (String optId : optionIds) {
            Vote vote = new Vote(dataStore.generateId(), userId, surveyId, optId);
            dataStore.addVote(vote);
            findOption(survey, optId).incrementVotes();
        }

        eventManager.notifyVoteCast(survey, userId);
        return null;
    }

    // проверить голосовал ли юзер
    public boolean hasVoted(String userId, String surveyId) {
        return !dataStore.getVotesByUserAndSurvey(userId, surveyId).isEmpty();
    }

    // общие проверки перед голосованием
    private String validateVote(String userId, String surveyId) {
        User user = dataStore.getUserById(userId);
        if (user == null) return "Пользователь не найден.";
        if (!user.isCanVote()) return "У вас нет права голоса.";

        Survey survey = dataStore.getSurveyById(surveyId);
        if (survey == null) return "Опрос не найден.";
        if (survey.getStatus() != SurveyStatus.ACTIVE) return "Опрос неактивен.";
        if (survey.isExpired()) return "Время опроса истекло.";

        return null;
    }

    // удалить старые голоса (при смене выбора)
    private void removeOldVotes(String userId, String surveyId) {
        Survey survey = dataStore.getSurveyById(surveyId);
        List<Vote> removed = dataStore.removeVotesByUserAndSurvey(userId, surveyId);
        for (Vote v : removed) {
            SurveyOption opt = findOption(survey, v.getOptionId());
            if (opt != null) {
                opt.decrementVotes();
            }
        }
    }

    // найти вариант в опросе
    private SurveyOption findOption(Survey survey, String optionId) {
        for (SurveyOption opt : survey.getOptions()) {
            if (opt.getId().equals(optionId)) {
                return opt;
            }
        }
        return null;
    }
}
