package repository;

import domain.Vote;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация репозитория голосов в оперативной памяти.
 * Паттерн Repository — инкапсулирует доступ к данным.
 */
public class InMemoryVoteRepository implements VoteRepository {
    private final Map<String, Vote> votes = new HashMap<>();

    @Override
    public void add(Vote vote) {
        votes.put(vote.getId(), vote);
    }

    @Override
    public Vote findById(String id) {
        return votes.get(id);
    }

    @Override
    public List<Vote> findAll() {
        return new ArrayList<>(votes.values());
    }

    @Override
    public boolean update(Vote vote) {
        if (!votes.containsKey(vote.getId())) {
            return false;
        }
        votes.put(vote.getId(), vote);
        return true;
    }

    @Override
    public boolean delete(String id) {
        return votes.remove(id) != null;
    }

    @Override
    public List<Vote> findByUserAndSurvey(String userId, String surveyId) {
        List<Vote> result = new ArrayList<>();
        for (Vote v : votes.values()) {
            if (v.getUserId().equals(userId) && v.getSurveyId().equals(surveyId)) {
                result.add(v);
            }
        }
        return result;
    }

    @Override
    public List<Vote> findBySurvey(String surveyId) {
        List<Vote> result = new ArrayList<>();
        for (Vote v : votes.values()) {
            if (v.getSurveyId().equals(surveyId)) {
                result.add(v);
            }
        }
        return result;
    }

    @Override
    public List<Vote> removeByUserAndSurvey(String userId, String surveyId) {
        List<Vote> removed = new ArrayList<>();
        List<String> keysToRemove = new ArrayList<>();
        for (Map.Entry<String, Vote> entry : votes.entrySet()) {
            Vote v = entry.getValue();
            if (v.getUserId().equals(userId) && v.getSurveyId().equals(surveyId)) {
                removed.add(v);
                keysToRemove.add(entry.getKey());
            }
        }
        for (String key : keysToRemove) {
            votes.remove(key);
        }
        return removed;
    }
}
