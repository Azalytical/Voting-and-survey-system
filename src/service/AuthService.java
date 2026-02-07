package service;

import model.User;
import storage.DataStore;

// сервис авторизации - регистрация и вход
public class AuthService {
    private final DataStore dataStore;
    private User currentUser; // текущий залогиненный юзер

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
        this.currentUser = null;
    }

    // регистрация нового пользователя
    public User register(String username, String password) {
        // проверяем что логин не занят
        if (dataStore.getUserByUsername(username) != null) {
            return null; // уже есть такой
        }
        if (username.isEmpty() || password.isEmpty()) {
            return null;
        }
        String id = dataStore.generateId();
        User user = new User(id, username, password);
        dataStore.addUser(user);
        return user;
    }

    // вход в систему
    public User login(String username, String password) {
        User user = dataStore.getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            return user;
        }
        return null;
    }

    // выход
    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
