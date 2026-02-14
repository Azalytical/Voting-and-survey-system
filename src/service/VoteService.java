package service;

import domain.*;
import exception.EntityNotFoundException;
import exception.VotingException;
import observer.SurveyEventManager;
import repository.SurveyRepository;
import repository.UserRepository;
import repository.VoteRepository;
import util.IdGenerator;

import java.util.List;

/**
 * Сервис голосования.
 * SRP: отвечает только за операции голосования.
 * DIP: зависит от интерфейсов UserRepository, SurveyRepository, VoteRepository.
 */
public class VoteService {
    private final VoteRepository voteRepository;
    private final SurveyRepository surveyRepository;
    private final UserRepository userRepository;
    private final SurveyEventManager eventManager;
    private final IdGenerator idGenerator;

    public VoteService(VoteRepository voteRepository, SurveyRepository surveyRepository,
                       UserRepository userRepository, SurveyEventManager eventManager,
                       IdGenerator idGenerator) {
        this.voteRepository = voteRepository;
        this.surveyRepository = surveyRepository;
        this.userRepository = userRepository;
        this.eventManager = eventManager;
        this.idGenerator = idGenerator;
    }

    /**
     * Проголосовать за один вариант (для single choice).
     */
    public void voteSingle(String userId, String surveyId, String optionId) {
        validateVote(userId, surveyId);
        Survey survey = surveyRepository.findById(surveyId);

        if (survey.isMultipleChoice()) {
            throw new VotingException("Этот опрос с множественным выбором.");
        }

        handleExistingVotes(userId, surveyId, survey);

        SurveyOption option = findOption(survey, optionId);
        Vote vote = new Vote(idGenerator.next(), userId, surveyId, optionId);
        voteRepository.add(vote);
        option.incrementVotes();

        eventManager.notifyVoteCast(survey, userId);
    }

    /**
     * Проголосовать за несколько вариантов (для multiple choice).
     */
    public void voteMultiple(String userId, String surveyId, List<String> optionIds) {
        validateVote(userId, surveyId);
        Survey survey = surveyRepository.findById(surveyId);

        if (!survey.isMultipleChoice()) {
            throw new VotingException("Этот опрос с одиночным выбором.");
        }
        if (optionIds.isEmpty()) {
            throw new VotingException("Нужно выбрать хотя бы один вариант.");
        }

        handleExistingVotes(userId, surveyId, survey);

        for (String optId : optionIds) {
            findOption(survey, optId);
        }

        for (String optId : optionIds) {
            Vote vote = new Vote(idGenerator.next(), userId, surveyId, optId);
            voteRepository.add(vote);
            findOption(survey, optId).incrementVotes();
        }

        eventManager.notifyVoteCast(survey, userId);
    }

    public boolean hasVoted(String userId, String surveyId) {
        return !voteRepository.findByUserAndSurvey(userId, surveyId).isEmpty();
    }

    private void validateVote(String userId, String surveyId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new EntityNotFoundException("Пользователь с id=" + userId + " не найден.");
        }
        if (!user.isCanVote()) {
            throw new VotingException("У пользователя нет права голоса.");
        }

        Survey survey = surveyRepository.findById(surveyId);
        if (survey == null) {
            throw new EntityNotFoundException("Опрос с id=" + surveyId + " не найден.");
        }
        if (survey.getStatus() != SurveyStatus.ACTIVE) {
            throw new VotingException("Опрос неактивен.");
        }
        if (survey.isExpired()) {
            throw new VotingException("Время опроса истекло.");
        }
    }

    private void handleExistingVotes(String userId, String surveyId, Survey survey) {
        List<Vote> existing = voteRepository.findByUserAndSurvey(userId, surveyId);
        if (!existing.isEmpty()) {
            if (!survey.isAllowChangeVote()) {
                throw new VotingException("Вы уже голосовали в этом опросе.");
            }
            removeOldVotes(userId, surveyId, survey);
        }
    }

    private void removeOldVotes(String userId, String surveyId, Survey survey) {
        List<Vote> removed = voteRepository.removeByUserAndSurvey(userId, surveyId);
        for (Vote v : removed) {
            SurveyOption opt = findOptionOrNull(survey, v.getOptionId());
            if (opt != null) {
                opt.decrementVotes();
            }
        }
    }

    private SurveyOption findOption(Survey survey, String optionId) {
        SurveyOption opt = findOptionOrNull(survey, optionId);
        if (opt == null) {
            throw new EntityNotFoundException("Вариант ответа с id=" + optionId + " не найден.");
        }
        return opt;
    }

    private SurveyOption findOptionOrNull(Survey survey, String optionId) {
        for (SurveyOption opt : survey.getOptions()) {
            if (opt.getId().equals(optionId)) {
                return opt;
            }
        }
        return null;
    }
}
