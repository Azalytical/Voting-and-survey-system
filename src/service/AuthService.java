package service;

import domain.User;
import exception.AuthenticationException;
import repository.UserRepository;
import util.IdGenerator;

/**
 * Сервис аутентификации — регистрация и вход.
 * SRP: отвечает только за аутентификацию.
 * DIP: зависит от интерфейса UserRepository, а не от конкретной реализации.
 */
public class AuthService {
    private final UserRepository userRepository;
    private final IdGenerator idGenerator;

    public AuthService(UserRepository userRepository, IdGenerator idGenerator) {
        this.userRepository = userRepository;
        this.idGenerator = idGenerator;
    }

    public User register(String username, String password) {
        if (username == null || username.isEmpty()) {
            throw new AuthenticationException("Имя пользователя не может быть пустым.");
        }
        if (password == null || password.isEmpty()) {
            throw new AuthenticationException("Пароль не может быть пустым.");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new AuthenticationException("Пользователь с именем '" + username + "' уже существует.");
        }
        String id = idGenerator.next();
        User user = new User(id, username, password);
        userRepository.add(user);
        return user;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new AuthenticationException("Неверный логин или пароль.");
        }
        return user;
    }
}
