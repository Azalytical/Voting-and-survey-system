package ui;

import model.*;
import service.*;
import strategy.PercentageResultStrategy;
import strategy.ResultStrategy;
import strategy.SimpleResultStrategy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// консольный интерфейс - тут вся работа с пользователем
public class ConsoleUI {
    private final Scanner scanner;
    private final AuthService authService;
    private final SurveyService surveyService;
    private final VoteService voteService;
    private final UserService userService;

    // стратегии подсчёта результатов
    private final List<ResultStrategy> strategies;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public ConsoleUI(AuthService authService, SurveyService surveyService,
                     VoteService voteService, UserService userService) {
        this.scanner = new Scanner(System.in);
        this.authService = authService;
        this.surveyService = surveyService;
        this.voteService = voteService;
        this.userService = userService;

        // регистрируем доступные стратегии
        this.strategies = new ArrayList<>();
        strategies.add(new SimpleResultStrategy());
        strategies.add(new PercentageResultStrategy());
    }

    // запуск главного цикла
    public void run() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Система голосований и опросов      ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();

        while (true) {
            // обновляем истёкшие опросы
            surveyService.checkExpiredSurveys();

            if (!authService.isLoggedIn()) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    // --- меню авторизации ---

    private void showAuthMenu() {
        System.out.println("--- Вход / Регистрация ---");
        System.out.println("1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("0. Выход из программы");
        System.out.print("> ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleRegister();
                break;
            case "0":
                System.out.println("Пока!");
                System.exit(0);
            default:
                System.out.println("Непонятная команда.");
        }
        System.out.println();
    }

    private void handleLogin() {
        System.out.print("Логин: ");
        String username = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();

        User user = authService.login(username, password);
        if (user != null) {
            System.out.println("Добро пожаловать, " + user.getUsername() + "!");
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private void handleRegister() {
        System.out.print("Придумайте логин: ");
        String username = scanner.nextLine().trim();
        System.out.print("Придумайте пароль: ");
        String password = scanner.nextLine().trim();

        User user = authService.register(username, password);
        if (user != null) {
            System.out.println("Регистрация успешна! Теперь войдите в систему.");
        } else {
            System.out.println("Такой логин уже занят или данные некорректны.");
        }
    }

    // --- главное меню ---

    private void showMainMenu() {
        User user = authService.getCurrentUser();
        System.out.println("--- Главное меню (" + user.getUsername() + ") ---");
        System.out.println("1. Создать опрос");
        System.out.println("2. Мои опросы");
        System.out.println("3. Доступные опросы (проголосовать)");
        System.out.println("4. Посмотреть результаты опроса");
        System.out.println("5. Все публичные опросы");
        System.out.println("6. Выйти из аккаунта");
        System.out.println("0. Выход из программы");
        System.out.print("> ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                handleCreateSurvey();
                break;
            case "2":
                handleMySurveys();
                break;
            case "3":
                handleAvailableSurveys();
                break;
            case "4":
                handleViewResults();
                break;
            case "5":
                handlePublicSurveys();
                break;
            case "6":
                authService.logout();
                System.out.println("Вы вышли из аккаунта.");
                break;
            case "0":
                System.out.println("Пока!");
                System.exit(0);
            default:
                System.out.println("Непонятная команда.");
        }
        System.out.println();
    }

    // --- создание опроса ---

    private void handleCreateSurvey() {
        User user = authService.getCurrentUser();

        System.out.print("Вопрос опроса: ");
        String question = scanner.nextLine().trim();
        if (question.isEmpty()) {
            System.out.println("Вопрос не может быть пустым.");
            return;
        }

        System.out.print("Описание (можно оставить пустым): ");
        String description = scanner.nextLine().trim();

        Survey survey = surveyService.createSurvey(question, description, user.getId());

        // тип опроса
        System.out.println("Тип голосования:");
        System.out.println("1. Одиночный выбор");
        System.out.println("2. Множественный выбор");
        System.out.print("> ");
        String typeChoice = scanner.nextLine().trim();
        if ("2".equals(typeChoice)) {
            survey.setType(SurveyType.MULTIPLE_CHOICE);
        }

        // видимость
        System.out.println("Видимость:");
        System.out.println("1. Публичный");
        System.out.println("2. Приватный");
        System.out.print("> ");
        String visChoice = scanner.nextLine().trim();
        if ("2".equals(visChoice)) {
            survey.setVisibility(SurveyVisibility.PRIVATE);
        }

        // можно ли менять голос
        System.out.print("Разрешить менять голос? (да/нет): ");
        String changeChoice = scanner.nextLine().trim().toLowerCase();
        if (changeChoice.equals("да") || changeChoice.equals("д")) {
            survey.setAllowChangeVote(true);
        }

        // дедлайн
        System.out.print("Дедлайн (дд.мм.гггг чч:мм, или пусто если без ограничений): ");
        String deadlineStr = scanner.nextLine().trim();
        if (!deadlineStr.isEmpty()) {
            try {
                LocalDateTime deadline = LocalDateTime.parse(deadlineStr, DATE_FORMAT);
                survey.setEndDate(deadline);
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат даты, дедлайн не установлен.");
            }
        }

        // варианты ответов
        System.out.println("Введите варианты ответов (минимум 2). Пустая строка - конец ввода.");
        int optNum = 1;
        while (true) {
            System.out.print("Вариант " + optNum + ": ");
            String optText = scanner.nextLine().trim();
            if (optText.isEmpty()) {
                if (survey.getOptions().size() < 2) {
                    System.out.println("Нужно минимум 2 варианта!");
                    continue;
                }
                break;
            }
            surveyService.addOption(survey.getId(), optText);
            optNum++;
        }

        System.out.println("Опрос создан! ID: " + survey.getId());
        System.out.print("Запустить опрос сейчас? (да/нет): ");
        String startChoice = scanner.nextLine().trim().toLowerCase();
        if (startChoice.equals("да") || startChoice.equals("д")) {
            if (surveyService.startSurvey(survey.getId(), user.getId())) {
                System.out.println("Опрос запущен!");
            } else {
                System.out.println("Не удалось запустить опрос.");
            }
        }
    }

    // --- мои опросы ---

    private void handleMySurveys() {
        User user = authService.getCurrentUser();
        List<Survey> surveys = surveyService.getSurveysByCreator(user.getId());

        if (surveys.isEmpty()) {
            System.out.println("У вас пока нет опросов.");
            return;
        }

        System.out.println("--- Ваши опросы ---");
        for (int i = 0; i < surveys.size(); i++) {
            Survey s = surveys.get(i);
            System.out.println((i + 1) + ". " + s.getQuestion()
                    + " [" + s.getStatus() + ", " + s.getType() + "]"
                    + " (голосов: " + s.getTotalVotes() + ")");
        }

        System.out.println("\nДействия: (номер) - управление, (0) - назад");
        System.out.print("> ");
        String input = scanner.nextLine().trim();
        if ("0".equals(input)) return;

        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < surveys.size()) {
                manageSurvey(surveys.get(idx));
            } else {
                System.out.println("Неверный номер.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Введите номер.");
        }
    }

    // управление своим опросом
    private void manageSurvey(Survey survey) {
        User user = authService.getCurrentUser();
        System.out.println("\n--- Опрос: " + survey.getQuestion() + " ---");
        System.out.println("Статус: " + survey.getStatus());
        System.out.println("Тип: " + survey.getType());
        System.out.println("Видимость: " + survey.getVisibility());
        System.out.println("Голосов: " + survey.getTotalVotes());
        if (survey.getEndDate() != null) {
            System.out.println("Дедлайн: " + survey.getEndDate().format(DATE_FORMAT));
        }
        System.out.println("Варианты:");
        for (SurveyOption opt : survey.getOptions()) {
            System.out.println("  - " + opt);
        }

        System.out.println("\nДействия:");
        if (survey.getStatus() == SurveyStatus.PENDING) {
            System.out.println("1. Запустить");
            System.out.println("2. Удалить");
        }
        if (survey.getStatus() == SurveyStatus.ACTIVE) {
            System.out.println("3. Завершить");
        }
        System.out.println("4. Посмотреть результаты");
        System.out.println("0. Назад");
        System.out.print("> ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                if (surveyService.startSurvey(survey.getId(), user.getId())) {
                    System.out.println("Опрос запущен!");
                } else {
                    System.out.println("Не удалось запустить.");
                }
                break;
            case "2":
                if (surveyService.deleteSurvey(survey.getId(), user.getId())) {
                    System.out.println("Опрос удалён.");
                } else {
                    System.out.println("Не удалось удалить (может, уже активен?).");
                }
                break;
            case "3":
                if (surveyService.finishSurvey(survey.getId(), user.getId())) {
                    System.out.println("Опрос завершён!");
                } else {
                    System.out.println("Не удалось завершить.");
                }
                break;
            case "4":
                showResultsForSurvey(survey);
                break;
            case "0":
                break;
            default:
                System.out.println("Непонятная команда.");
        }
    }

    // --- доступные опросы (голосование) ---

    private void handleAvailableSurveys() {
        User user = authService.getCurrentUser();
        List<Survey> surveys = surveyService.getAvailableSurveys(user.getId());

        if (surveys.isEmpty()) {
            System.out.println("Нет доступных опросов для голосования.");
            return;
        }

        System.out.println("--- Доступные опросы ---");
        for (int i = 0; i < surveys.size(); i++) {
            Survey s = surveys.get(i);
            String voted = voteService.hasVoted(user.getId(), s.getId()) ? " [вы уже голосовали]" : "";
            System.out.println((i + 1) + ". " + s.getQuestion()
                    + " (" + s.getType() + ")" + voted);
        }

        System.out.println("\nВведите номер опроса для голосования (0 - назад):");
        System.out.print("> ");
        String input = scanner.nextLine().trim();
        if ("0".equals(input)) return;

        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < surveys.size()) {
                handleVoting(surveys.get(idx));
            } else {
                System.out.println("Неверный номер.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Введите номер.");
        }
    }

    // процесс голосования
    private void handleVoting(Survey survey) {
        User user = authService.getCurrentUser();

        System.out.println("\n--- " + survey.getQuestion() + " ---");
        if (!survey.getDescription().isEmpty()) {
            System.out.println(survey.getDescription());
        }
        System.out.println("Тип: " + (survey.getType() == SurveyType.SINGLE_CHOICE
                ? "одиночный выбор" : "множественный выбор"));
        System.out.println();

        List<SurveyOption> options = survey.getOptions();
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i).getText());
        }

        if (survey.getType() == SurveyType.SINGLE_CHOICE) {
            System.out.print("\nВаш выбор (номер): ");
            String input = scanner.nextLine().trim();
            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx >= 0 && idx < options.size()) {
                    String error = voteService.voteSingle(
                            user.getId(), survey.getId(), options.get(idx).getId());
                    if (error == null) {
                        System.out.println("Ваш голос принят!");
                    } else {
                        System.out.println("Ошибка: " + error);
                    }
                } else {
                    System.out.println("Неверный номер.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Введите номер.");
            }
        } else {
            // множественный выбор
            System.out.print("\nВаш выбор (номера через запятую, напр. 1,3): ");
            String input = scanner.nextLine().trim();
            String[] parts = input.split(",");
            List<String> selectedIds = new ArrayList<>();
            boolean valid = true;

            for (String part : parts) {
                try {
                    int idx = Integer.parseInt(part.trim()) - 1;
                    if (idx >= 0 && idx < options.size()) {
                        selectedIds.add(options.get(idx).getId());
                    } else {
                        System.out.println("Неверный номер: " + part.trim());
                        valid = false;
                        break;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Некорректный ввод: " + part.trim());
                    valid = false;
                    break;
                }
            }

            if (valid && !selectedIds.isEmpty()) {
                String error = voteService.voteMultiple(
                        user.getId(), survey.getId(), selectedIds);
                if (error == null) {
                    System.out.println("Ваш голос принят!");
                } else {
                    System.out.println("Ошибка: " + error);
                }
            }
        }
    }

    // --- результаты ---

    private void handleViewResults() {
        System.out.print("Введите ID опроса: ");
        String surveyId = scanner.nextLine().trim();

        Survey survey = surveyService.getById(surveyId);
        if (survey == null) {
            System.out.println("Опрос не найден.");
            return;
        }

        showResultsForSurvey(survey);
    }

    private void showResultsForSurvey(Survey survey) {
        System.out.println("\nСпособ подсчёта:");
        for (int i = 0; i < strategies.size(); i++) {
            System.out.println((i + 1) + ". " + strategies.get(i).getName());
        }
        System.out.print("> ");
        String input = scanner.nextLine().trim();

        int idx;
        try {
            idx = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            idx = 0; // по умолчанию первая стратегия
        }

        if (idx < 0 || idx >= strategies.size()) {
            idx = 0;
        }

        String results = surveyService.getResults(survey.getId(), strategies.get(idx));
        System.out.println();
        System.out.println(results);
    }

    // --- публичные опросы ---

    private void handlePublicSurveys() {
        List<Survey> surveys = surveyService.getPublicSurveys();

        if (surveys.isEmpty()) {
            System.out.println("Публичных опросов пока нет.");
            return;
        }

        System.out.println("--- Все публичные опросы ---");
        for (Survey s : surveys) {
            String statusStr;
            switch (s.getStatus()) {
                case ACTIVE: statusStr = "активен"; break;
                case FINISHED: statusStr = "завершён"; break;
                default: statusStr = "ожидает"; break;
            }
            System.out.println("  ID:" + s.getId() + " | " + s.getQuestion()
                    + " | " + statusStr
                    + " | голосов: " + s.getTotalVotes());
        }
    }
}
