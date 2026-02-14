package repository;

import domain.User;

/**
 * Интерфейс репозитория пользователей.
 * Расширяет базовый Repository методом поиска по имени.
 */
public interface UserRepository extends Repository<User> {
    User findByUsername(String username);
}
