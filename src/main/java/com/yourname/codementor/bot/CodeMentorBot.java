package com.yourname.codementor.bot;

import com.yourname.codementor.entity.Attempt;
import com.yourname.codementor.entity.Task;
import com.yourname.codementor.entity.User;
import com.yourname.codementor.repository.AttemptRepository;
import com.yourname.codementor.repository.UserRepository;
import com.yourname.codementor.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class CodeMentorBot extends TelegramLongPollingBot {


    private final Map<String, Long> userCurrentTask = new ConcurrentHashMap<>();
    @Autowired
    private TaskService taskService;

    @Autowired
    private UserRepository userRepository;

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Value("${telegram.bot.token}")
    private String botToken;
    @Autowired
    private AttemptRepository attemptRepository;

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();
            String telegramId = update.getMessage().getFrom().getId().toString();
            String username = update.getMessage().getFrom().getUserName();
            String firstName = update.getMessage().getFrom().getFirstName();

            // Обрабатываем команды
            if (messageText.equals("/start")) {
                handleStartCommand(chatId, telegramId, username, firstName);
            } else if (messageText.equals("/task")) {
                handleTaskCommand(chatId, telegramId);
            } else if (messageText.startsWith("/submit")) {
                handleSubmitCommand(chatId, telegramId, messageText);
            } else if (messageText.equals("/stats")) {
                handleStatsCommand(chatId, telegramId);
            } else if (messageText.equals("/leaderboard")) {  // ✅ ДОБАВЛЯЕМ ЭТУ СТРОЧКУ!
                handleLeaderboardCommand(chatId);
            }  else if (messageText.equals("/check")) {
            handleCheckCommand(chatId, telegramId);
        } else if (messageText.equals("/help")) {
            handleHelpCommand(chatId);
        }
        }
    }

    private void handleHelpCommand(Long chatId) {
        String helpMessage = """
        🤖 *CodeMentor Bot - Помощь*
        
        📝 *Основные команды:*
        /start - Начать работу с ботом
        /help - Показать это сообщение
        /task - Получить случайную задачу
        
        📊 *Статистика:*
        /stats - Моя статистика
       
        🎯 *Примеры использования:*
        1. Напиши `/start` чтобы начать
        2. Напиши `/task` чтобы получить задачу
        3. Напиши `/submit 15` чтобы отправить ответ
        4. Напиши `/stats` чтобы посмотреть прогресс
        
        💡 *Советы:*
        • Отвечай точно как просят в задаче
        • Числа пиши без лишних пробелов
        • Для текстовых ответов регистр не важен
        
        🚀 *Удачи в обучении!*""";

        sendMessage(chatId, helpMessage);
    }

    private void handleCheckCommand(Long chatId, String telegramId) {
        Long currentTaskId = userCurrentTask.get(telegramId);
        if (currentTaskId != null) {
            Optional<Task> taskOpt = taskService.getTaskById(currentTaskId);
            if (taskOpt.isPresent()) {
                Task task = taskOpt.get();
                sendMessage(chatId, "Текущая задача: " + task.getTitle() +
                        "\nID: " + task.getId() +
                        "\nОжидаемый ответ: '" + task.getExpectedAnswer() + "'");
            }
        } else {
            sendMessage(chatId, "Нет текущей задачи");
        }
    }

    private void handleStatsCommand(Long chatId, String telegramId) {
        Optional<User> userOpt = userRepository.findByTelegramId(telegramId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // получаю статистику попыток
            List<Attempt> userAttempts = attemptRepository.findByUser(user);
            long totalAttempts = userAttempts.size();
            long correctAttempts = userAttempts.stream().filter(Attempt::isCorrect).count();

            double accuracy = totalAttempts > 0 ?
                    (double) correctAttempts / totalAttempts * 100 : 0;

            String statsMessage = "📊 Твоя статистика:\n\n" +
                    "👤 Имя: " + user.getFirstName() + "\n" +
                    "🔥 Стрик: " + user.getStreakDays() + " дней\n" +
                    "🏆 Очков: " + user.getTotalPoints() + "\n" +
                    "📈 Всего попыток: " + totalAttempts + "\n" +
                    "✅ Правильных: " + correctAttempts + "\n" +
                    "🎯 Точность: " + String.format("%.1f", accuracy) + "%";

            sendMessage(chatId, statsMessage);
        } else {
            sendMessage(chatId, "❌ Сначала напиши /start");
        }
        }



    public void handleStartCommand(Long chatId, String telegramId, String username, String firstName) {
        // проверяем есть ли пользователь в базе
        if (userRepository.existsByTelegramId(telegramId)) {
            sendMessage(chatId, "С возвращением, " + firstName + "! ");
        } else {
            User newUser = new User(telegramId, username);
            newUser.setFirstName(firstName);
            userRepository.save(newUser);
            sendMessage(chatId, " Привет, " + firstName + "! Добро пожаловать в CodeMentor! ");

        }
    }

    public void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    // Добавляем новые методы:
    private void handleTaskCommand(Long chatId, String telegramId) {
        // Убедимся что пользователь существует
        Optional<User> userOpt = userRepository.findByTelegramId(telegramId);
        if (userOpt.isEmpty()) {
            // Создаем пользователя если его нет
            User newUser = new User(telegramId, "username");
            newUser.setFirstName("User");
            userRepository.save(newUser);
            System.out.println("Создан новый пользователь: " + telegramId);
        }

        Optional<Task> taskOpt = taskService.getRandomTask();
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();

            // Сохраняем ID задачи для пользователя
            userCurrentTask.put(telegramId, task.getId());

            String message = "🎯 Задача: " + task.getTitle() + "\n\n" +
                    task.getDescription() + "\n\n" +
                    "Сложность: " + task.getDifficulty() + "\n" +
                    "Категория: " + task.getCategory() + "\n\n" +
                    "Отправь ответ командой: /submit [твой ответ]";
            sendMessage(chatId, message);
        } else {
            sendMessage(chatId, "😔 Задачи временно отсутствуют");
        }
    }

    private void handleSubmitCommand(Long chatId, String telegramId, String messageText) {
        try {
            // Получаем текущую задачу пользователя
            Long taskId = userCurrentTask.get(telegramId);
            if (taskId == null) {
                sendMessage(chatId, "❌ Сначала получи задачу командой /task");
                return;
            }

            String[] parts = messageText.split(" ", 2);
            if (parts.length < 2) {
                sendMessage(chatId, "❌ Используй: /submit [твой ответ]");
                return;
            }

            String userAnswer = parts[1];
            boolean isCorrect = taskService.checkSolution(taskId, userAnswer, telegramId);

            if (isCorrect) {
                sendMessage(chatId, "✅ Верно! +18 очков 🎉");
                // Удаляем задачу после правильного ответа
                userCurrentTask.remove(telegramId);
            } else {
                sendMessage(chatId, "❌ Неверно! Попробуй еще раз 💪");
            }
        } catch (Exception e) {
            sendMessage(chatId, "❌ Ошибка при проверке решения");
            e.printStackTrace();
        }
    }

    private void handleLeaderboardCommand(Long chatId) {
        try {
            // Получаем топ-10 пользователей по очкам
            List<User> topUsers = userRepository.findTop10ByOrderByTotalPointsDesc();

            if (topUsers.isEmpty()) {
                sendMessage(chatId, "📊 Пока никто не заработал очков");
                return;
            }

            StringBuilder leaderboard = new StringBuilder("🏆 Топ 10 программистов:\n\n");

            for (int i = 0; i < topUsers.size(); i++) {
                User user = topUsers.get(i);
                String medal = getMedal(i);
                String name = user.getFirstName() != null ? user.getFirstName() : user.getUsername();

                leaderboard.append(medal)
                        .append(" ").append(name)
                        .append(" - ").append(user.getTotalPoints())
                        .append(" очков\n");
            }

            sendMessage(chatId, leaderboard.toString());
        } catch (Exception e) {
            sendMessage(chatId, "❌ Ошибка при загрузке таблицы лидеров");
            e.printStackTrace();
        }
    }

    private String getMedal(int position) {
        switch (position) {
            case 0: return "🥇";
            case 1: return "🥈";
            case 2: return "🥉";
            default: return "🔸 " + (position + 1) + ".";
        }
    }
}
