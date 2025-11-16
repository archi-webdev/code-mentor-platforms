package com.yourname.codementor.service;
import com.yourname.codementor.entity.*;
import com.yourname.codementor.repository.*;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttemptRepository attemptRepository;


    public TaskService() {
        // Конструктор по умолчанию
    }


    // Добавляем метод debugTasks
    public void debugTasks() {
        List<Task> allTasks = taskRepository.findAll();
        System.out.println("=== ВСЕ ЗАДАЧИ В БАЗЕ ===");
        for (Task task : allTasks) {
            System.out.println("ID: " + task.getId() +
                    " | Задача: " + task.getTitle() +
                    " | Ответ: '" + task.getExpectedAnswer() + "'");
        }
        System.out.println("=========================");
    }

    // Добавляем метод для принудительного вызова отладки
//    @PostConstruct
//    public void init() {
//        System.out.println("=== ИНИЦИАЛИЗАЦИЯ TASK SERVICE ===");
//        debugTasks();
//    }

    public boolean checkSolution(Long taskId, String userAnswer, String telegramId) {
        Optional<Task> taskOpt = taskRepository.findById(taskId);
        Optional<User> userOpt = userRepository.findByTelegramId(telegramId);

        if (taskOpt.isPresent() && userOpt.isPresent()) {
            Task task = taskOpt.get();
            User user = userOpt.get();

            String expected = task.getExpectedAnswer().trim();
            String actual = userAnswer.trim();

            // ДЕТАЛЬНОЕ ЛОГИРОВАНИЕ ДО ВСЕХ ПРЕОБРАЗОВАНИЙ
            System.out.println("=== ДЕБАГ ПРОВЕРКИ ===");
            System.out.println("ID задачи: " + taskId);
            System.out.println("Название: " + task.getTitle());
            System.out.println("Ожидаемый (trim): '" + expected + "'");
            System.out.println("Ответ пользователя (trim): '" + actual + "'");

            // УБИРАЕМ ПРОБЕЛЫ ДЛЯ ВСЕХ ТИПОВ ОТВЕТОВ
            expected = expected.replaceAll("\\s+", "");
            actual = actual.replaceAll("\\s+", "");

            System.out.println("После удаления ВСЕХ пробелов:");
            System.out.println("Ожидаемый: '" + expected + "'");
            System.out.println("Ответ: '" + actual + "'");

            boolean isCorrect = expected.equalsIgnoreCase(actual);
            System.out.println("Результат простого сравнения: " + isCorrect);

            // Если не совпало, попробуем числовое сравнение
            if (!isCorrect && isNumeric(expected) && isNumeric(actual)) {
                try {
                    double expectedNum = Double.parseDouble(expected);
                    double actualNum = Double.parseDouble(actual);
                    isCorrect = Math.abs(expectedNum - actualNum) < 0.0001;
                    System.out.println("Результат числового сравнения: " + isCorrect);
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка при числовом сравнении");
                }
            }

            System.out.println("ФИНАЛЬНЫЙ РЕЗУЛЬТАТ: " + isCorrect);
            System.out.println("=============");

            Attempt attempt = new Attempt(user, task, userAnswer, isCorrect);
            attemptRepository.save(attempt);

            if (isCorrect) {
                user.setTotalPoints(user.getTotalPoints() + 18);
                user.setStreakDays(user.getStreakDays() + 1);
                userRepository.save(user);
            }
            return isCorrect;
        } else {
            System.out.println("=== ОШИБКА ===");
            System.out.println("Задача найдена: " + taskOpt.isPresent());
            System.out.println("Пользователь найден: " + userOpt.isPresent());
            System.out.println("=============");
            return false;
        }
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            Double.parseDouble(str.replaceAll("\\s+", ""));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public Optional<Task> getRandomTask() {
        List<Task> allTasks = taskRepository.findAll();
        if (allTasks.isEmpty()) {
            return Optional.empty();
        }

        Random random = new Random();
        return Optional.of(allTasks.get(random.nextInt(allTasks.size())));
    }

    public Optional<Task> getRandomTaskByCategory(String category) {
        List<Task> categoryTasks = taskRepository.findByCategoryIgnoreCase(category);
        if (categoryTasks.isEmpty()) {
            return Optional.empty();
        }

        Random random = new Random();
        return Optional.of(categoryTasks.get(random.nextInt(categoryTasks.size())));
    }

    public Optional<Task> getTaskById(Long taskId) {
        return taskRepository.findById(taskId);
    }





}
