package service;

import model.User;
import storage.DataStore;

import java.util.List;

// сервис для работы с пользователями
public class UserService {
    private final DataStore dataStore;

    public UserService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User getById(String id) {
        return dataStore.getUserById(id);
    }

    public User getByUsername(String username) {
        return dataStore.getUserByUsername(username);
    }

    public List<User> getAll() {
        return dataStore.getAllUsers();
    }

    // забанить/разбанить право голосовать
    public void setVotingRight(String userId, boolean canVote) {
        User user = dataStore.getUserById(userId);
        if (user != null) {
            user.setCanVote(canVote);
        }
    }
}
