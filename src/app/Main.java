package app;

import domain.*;
import exception.AuthenticationException;
import exception.EntityNotFoundException;
import exception.VotingException;
import factory.SurveyFactory;
import observer.ConsoleNotifier;
import observer.SurveyEventManager;
import repository.*;
import service.*;
import strategy.PercentageResultStrategy;
import strategy.ResultStrategy;
import strategy.SimpleResultStrategy;
import util.IdGenerator;

import java.util.Arrays;
import java.util.List;

/**
 * Точка входа приложения.
 * Демонстрирует:
 *   - CRUD-операции через сервисы;
 *   - работу паттернов (Repository, Factory, Strategy, Observer);
 *   - принципы SOLID;
 *   - обработку исключений.
 *
 * Вся логика находится в сервисах — main() только вызывает их и выводит результат.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  Система голосований и опросов — демонстрация CRUD");
        System.out.println("==========================================================");
        System.out.println();

        // --- Инициализация инфраструктуры ---

        // Генератор ID (util)
        IdGenerator idGenerator = new IdGenerator();

        // Репозитории — реализации через интерфейсы (паттерн Repository, DIP)
        UserRepository userRepository = new InMemoryUserRepository();
        SurveyRepository surveyRepository = new InMemorySurveyRepository();
        VoteRepository voteRepository = new InMemoryVoteRepository();

        // Паттерн Observer — менеджер событий + подписчик
        SurveyEventManager eventManager = new SurveyEventManager();
        eventManager.subscribe(new ConsoleNotifier());

        // Паттерн Factory — фабрика создания опросов
        SurveyFactory surveyFactory = new SurveyFactory();

        // Паттерн Strategy — стратегии подсчёта результатов
        ResultStrategy simpleStrategy = new SimpleResultStrategy();
        ResultStrategy percentStrategy = new PercentageResultStrategy();

        // Сервисы (зависят от интерфейсов — DIP)
        AuthService authService = new AuthService(userRepository, idGenerator);
        UserService userService = new UserService(userRepository);
        SurveyService surveyService = new SurveyService(
                surveyRepository, surveyFactory, eventManager, idGenerator);
        VoteService voteService = new VoteService(
                voteRepository, surveyRepository, userRepository, eventManager, idGenerator);

        // ============================================================
        // 1. CREATE — создание пользователей
        // ============================================================
        section("1. CREATE — Регистрация пользователей");

        User admin = authService.register("admin", "admin123");
        User ivan = authService.register("ivan", "pass1");
        User maria = authService.register("maria", "pass2");
        User alex = authService.register("alex", "pass3");

        System.out.println("Зарегистрированы пользователи:");
        for (User u : userService.getAll()) {
            System.out.println("  - " + u);
        }

        // Демонстрация обработки исключений при регистрации
        System.out.println("\nПопытка зарегистрировать дубликат:");
        try {
            authService.register("admin", "other");
        } catch (AuthenticationException e) {
            System.out.println("  Ожидаемая ошибка: " + e.getMessage());
        }

        // ============================================================
        // 2. CREATE — создание опросов (паттерн Factory)
        // ============================================================
        section("2. CREATE — Создание опросов (паттерн Factory)");

        // Одиночный выбор (через Factory создаётся SingleChoiceSurvey)
        Survey survey1 = surveyService.createSurvey(
                "Лучший язык программирования?",
                "Выберите один язык",
                admin.getId(), false);
        surveyService.addOption(survey1.getId(), "Java");
        surveyService.addOption(survey1.getId(), "Python");
        surveyService.addOption(survey1.getId(), "C++");
        surveyService.addOption(survey1.getId(), "JavaScript");
        System.out.println("Создан опрос: " + survey1);
        System.out.println("  Тип объекта: " + survey1.getClass().getSimpleName());

        // Множественный выбор (через Factory создаётся MultipleChoiceSurvey)
        Survey survey2 = surveyService.createSurvey(
                "Какие IDE вы используете?",
                "Можно выбрать несколько",
                admin.getId(), true);
        surveyService.addOption(survey2.getId(), "IntelliJ IDEA");
        surveyService.addOption(survey2.getId(), "Eclipse");
        surveyService.addOption(survey2.getId(), "VS Code");
        surveyService.addOption(survey2.getId(), "NetBeans");
        System.out.println("Создан опрос: " + survey2);
        System.out.println("  Тип объекта: " + survey2.getClass().getSimpleName());

        // Демонстрация композиции: Survey → Category
        Category techCategory = new Category(idGenerator.next(), "Технологии",
                "Опросы на тему IT и технологий");
        survey1.setCategory(techCategory);
        survey2.setCategory(techCategory);
        System.out.println("\nКатегория опросов: " + survey1.getCategory());

        // Третий опрос — для демонстрации удаления
        Survey survey3 = surveyService.createSurvey(
                "Временный опрос",
                "Этот опрос будет удалён",
                admin.getId(), false);
        surveyService.addOption(survey3.getId(), "Вариант А");
        surveyService.addOption(survey3.getId(), "Вариант Б");
        System.out.println("Создан временный опрос: " + survey3);

        // ============================================================
        // 3. READ — чтение данных
        // ============================================================
        section("3. READ — Чтение опросов и пользователей");

        System.out.println("Все опросы в системе:");
        for (Survey s : surveyService.getAllSurveys()) {
            System.out.println("  " + s);
        }

        System.out.println("\nОпросы создателя admin:");
        for (Survey s : surveyService.getSurveysByCreator(admin.getId())) {
            System.out.println("  " + s);
        }

        System.out.println("\nПолучение опроса по ID:");
        Survey found = surveyService.getById(survey1.getId());
        System.out.println("  Найден: " + found.getTitle());
        System.out.println("  Описание: " + found.getDescription());
        System.out.println("  Варианты:");
        for (SurveyOption opt : found.getOptions()) {
            System.out.println("    - " + opt.getText() + " (id=" + opt.getId() + ")");
        }

        System.out.println("\nПолучение пользователя по имени:");
        User foundUser = userService.getByUsername("ivan");
        System.out.println("  Найден: " + foundUser);

        // Демонстрация обработки исключений при чтении
        System.out.println("\nПопытка найти несуществующий опрос:");
        try {
            surveyService.getById("999");
        } catch (EntityNotFoundException e) {
            System.out.println("  Ожидаемая ошибка: " + e.getMessage());
        }

        // ============================================================
        // 4. UPDATE — обновление данных
        // ============================================================
        section("4. UPDATE — Обновление данных");

        System.out.println("Обновление заголовка опроса:");
        System.out.println("  До: " + survey1.getTitle());
        surveyService.updateSurvey(survey1.getId(), admin.getId(),
                "Лучший язык программирования в 2026?",
                "Выберите один вариант ответа");
        System.out.println("  После: " + surveyService.getById(survey1.getId()).getTitle());

        System.out.println("\nОбновление имени пользователя:");
        System.out.println("  До: " + alex.getUsername());
        userService.updateUsername(alex.getId(), "alexander");
        System.out.println("  После: " + userService.getById(alex.getId()).getUsername());

        System.out.println("\nЗабанить право голоса пользователя alexander:");
        userService.setVotingRight(alex.getId(), false);
        System.out.println("  canVote = " + userService.getById(alex.getId()).isCanVote());

        // ============================================================
        // 5. DELETE — удаление данных
        // ============================================================
        section("5. DELETE — Удаление данных");

        System.out.println("Удаление временного опроса (id=" + survey3.getId() + "):");
        System.out.println("  Опросов до удаления: " + surveyService.getAllSurveys().size());
        surveyService.deleteSurvey(survey3.getId(), admin.getId());
        System.out.println("  Опросов после удаления: " + surveyService.getAllSurveys().size());

        // Демонстрация исключения при удалении активного опроса
        surveyService.startSurvey(survey1.getId(), admin.getId());
        System.out.println("\nПопытка удалить активный опрос:");
        try {
            surveyService.deleteSurvey(survey1.getId(), admin.getId());
        } catch (VotingException e) {
            System.out.println("  Ожидаемая ошибка: " + e.getMessage());
        }

        // ============================================================
        // 6. Бизнес-операции — голосование (паттерн Observer)
        // ============================================================
        section("6. Бизнес-операции — Голосование");

        // Запускаем второй опрос
        surveyService.startSurvey(survey2.getId(), admin.getId());

        // Голосование в одиночном опросе
        System.out.println("Голосование в опросе: " + survey1.getTitle());
        List<SurveyOption> opts1 = survey1.getOptions();
        voteService.voteSingle(ivan.getId(), survey1.getId(), opts1.get(0).getId());   // Java
        voteService.voteSingle(maria.getId(), survey1.getId(), opts1.get(0).getId());  // Java

        // Попытка забаненного пользователя проголосовать
        System.out.println("\nПопытка голосования забаненного пользователя:");
        try {
            voteService.voteSingle(alex.getId(), survey1.getId(), opts1.get(1).getId());
        } catch (VotingException e) {
            System.out.println("  Ожидаемая ошибка: " + e.getMessage());
        }

        // Разбанить и проголосовать
        userService.setVotingRight(alex.getId(), true);
        voteService.voteSingle(alex.getId(), survey1.getId(), opts1.get(1).getId());  // Python

        // Голосование в множественном опросе
        System.out.println("\nГолосование в опросе: " + survey2.getTitle());
        List<SurveyOption> opts2 = survey2.getOptions();
        voteService.voteMultiple(ivan.getId(), survey2.getId(),
                Arrays.asList(opts2.get(0).getId(), opts2.get(2).getId())); // IDEA + VS Code
        voteService.voteMultiple(maria.getId(), survey2.getId(),
                Arrays.asList(opts2.get(0).getId()));  // IDEA
        voteService.voteMultiple(alex.getId(), survey2.getId(),
                Arrays.asList(opts2.get(2).getId(), opts2.get(3).getId())); // VS Code + NetBeans

        // Попытка повторного голосования
        System.out.println("\nПопытка повторного голосования:");
        try {
            voteService.voteSingle(ivan.getId(), survey1.getId(), opts1.get(2).getId());
        } catch (VotingException e) {
            System.out.println("  Ожидаемая ошибка: " + e.getMessage());
        }

        // ============================================================
        // 7. Результаты (паттерн Strategy)
        // ============================================================
        section("7. Результаты — паттерн Strategy");

        System.out.println("--- Стратегия: " + simpleStrategy.getName() + " ---");
        System.out.println(surveyService.getResults(survey1.getId(), simpleStrategy));

        System.out.println("--- Стратегия: " + percentStrategy.getName() + " ---");
        System.out.println(surveyService.getResults(survey1.getId(), percentStrategy));

        System.out.println("--- Результаты множественного опроса ---");
        System.out.println(surveyService.getResults(survey2.getId(), percentStrategy));

        // ============================================================
        // 8. Завершение опроса (Observer уведомления)
        // ============================================================
        section("8. Завершение опроса (паттерн Observer)");

        System.out.println("Завершение опроса: " + survey1.getTitle());
        surveyService.finishSurvey(survey1.getId(), admin.getId());
        System.out.println("Статус после завершения: " + surveyService.getById(survey1.getId()).getStatus());

        // ============================================================
        // 9. Демонстрация LSP
        // ============================================================
        section("9. Демонстрация LSP (Liskov Substitution Principle)");

        System.out.println("Оба типа опросов работают через базовый тип Survey:");
        List<Survey> allSurveys = surveyService.getAllSurveys();
        for (Survey s : allSurveys) {
            System.out.println("  " + s.getTitle());
            System.out.println("    Тип: " + s.getTypeName());
            System.out.println("    Множественный выбор: " + s.isMultipleChoice());
            System.out.println("    Класс: " + s.getClass().getSimpleName());
            System.out.println("    Голосов: " + s.getTotalVotes());
        }

        // ============================================================
        // 10. Итоговая статистика
        // ============================================================
        section("10. Итоговая статистика");

        System.out.println("Пользователей в системе: " + userService.getAll().size());
        System.out.println("Опросов в системе: " + surveyService.getAllSurveys().size());
        System.out.println();
        System.out.println("Программа завершена.");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("----------------------------------------------------------");
        System.out.println("  " + title);
        System.out.println("----------------------------------------------------------");
    }
}
