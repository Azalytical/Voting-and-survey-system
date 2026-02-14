package repository;

import java.util.List;

/**
 * Базовый интерфейс репозитория с операциями CRUD.
 * Демонстрирует ISP — узкий, специализированный интерфейс.
 * Демонстрирует DIP — сервисы зависят от этого интерфейса, а не от реализации.
 *
 * @param <T> тип сущности
 */
public interface Repository<T> {
    void add(T entity);
    T findById(String id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(String id);
}
