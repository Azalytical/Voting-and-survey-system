package service;

import domain.User;
import exception.EntityNotFoundException;
import repository.UserRepository;

import java.util.List;

/**
 * Сервис управления пользователями.
 * SRP: отвечает только за операции с пользователями (CRUD, права).
 * DIP: зависит от интерфейса UserRepository.
 */
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getById(String id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new EntityNotFoundException("Пользователь с id=" + id + " не найден.");
        }
        return user;
    }

    public User getByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new EntityNotFoundException("Пользователь '" + username + "' не найден.");
        }
        return user;
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public void updateUsername(String userId, String newUsername) {
        User user = getById(userId);
        user.setUsername(newUsername);
        userRepository.update(user);
    }

    public void setVotingRight(String userId, boolean canVote) {
        User user = getById(userId);
        user.setCanVote(canVote);
        userRepository.update(user);
    }

    public boolean deleteUser(String userId) {
        if (userRepository.findById(userId) == null) {
            throw new EntityNotFoundException("Пользователь с id=" + userId + " не найден.");
        }
        return userRepository.delete(userId);
    }
}
