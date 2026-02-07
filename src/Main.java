import observer.ConsoleNotifier;
import observer.SurveyEventManager;
import service.*;
import storage.DataStore;
import ui.ConsoleUI;

// точка входа - тут собираем всё вместе
public class Main {
    public static void main(String[] args) {
        // создаём хранилище
        DataStore dataStore = new DataStore();

        // менеджер событий + подписчик для уведомлений
        SurveyEventManager eventManager = new SurveyEventManager();
        eventManager.subscribe(new ConsoleNotifier());

        // сервисы
        AuthService authService = new AuthService(dataStore);
        UserService userService = new UserService(dataStore);
        SurveyService surveyService = new SurveyService(dataStore, eventManager);
        VoteService voteService = new VoteService(dataStore, eventManager);

        // добавляем тестовых юзеров чтобы не заморачиваться каждый раз
        authService.register("admin", "admin");
        authService.register("user1", "123");
        authService.register("user2", "123");

        // поехали
        ConsoleUI ui = new ConsoleUI(authService, surveyService, voteService, userService);
        ui.run();
    }
}
