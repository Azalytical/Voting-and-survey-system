package storage;

import model.Survey;
import model.User;
import model.Vote;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// хранилище данных в памяти
// по-хорошему тут была бы база, но нам и так норм
public class DataStore {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Survey> surveys = new HashMap<>();
    private final List<Vote> votes = new ArrayList<>();
    private int nextId = 1; // простой счётчик для генерации id

    // -- юзеры --

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User getUserById(String id) {
        return users.get(id);
    }

    public User getUserByUsername(String username) {
        for (User u : users.values()) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // -- опросы --

    public void addSurvey(Survey survey) {
        surveys.put(survey.getId(), survey);
    }

    public Survey getSurveyById(String id) {
        return surveys.get(id);
    }

    public List<Survey> getAllSurveys() {
        return new ArrayList<>(surveys.values());
    }

    public boolean removeSurvey(String id) {
        return surveys.remove(id) != null;
    }

    // -- голоса --

    public void addVote(Vote vote) {
        votes.add(vote);
    }

    // найти голоса пользователя в конкретном опросе
    public List<Vote> getVotesByUserAndSurvey(String userId, String surveyId) {
        List<Vote> result = new ArrayList<>();
        for (Vote v : votes) {
            if (v.getUserId().equals(userId) && v.getSurveyId().equals(surveyId)) {
                result.add(v);
            }
        }
        return result;
    }

    // удалить голоса пользователя в опросе (для смены голоса)
    public List<Vote> removeVotesByUserAndSurvey(String userId, String surveyId) {
        List<Vote> removed = new ArrayList<>();
        votes.removeIf(v -> {
            if (v.getUserId().equals(userId) && v.getSurveyId().equals(surveyId)) {
                removed.add(v);
                return true;
            }
            return false;
        });
        return removed;
    }

    public List<Vote> getVotesBySurvey(String surveyId) {
        List<Vote> result = new ArrayList<>();
        for (Vote v : votes) {
            if (v.getSurveyId().equals(surveyId)) {
                result.add(v);
            }
        }
        return result;
    }

    // генерация уникального id
    public String generateId() {
        return String.valueOf(nextId++);
    }
}
