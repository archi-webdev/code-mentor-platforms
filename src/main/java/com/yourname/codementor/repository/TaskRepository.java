package com.yourname.codementor.repository;

import com.yourname.codementor.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByDifficulty(String difficulty);
    List<Task> findByCategory(String category);
    List<Task> findByDifficultyAndCategory(String difficulty, String category);
    List<Task> findByCategoryIgnoreCase(String category);
}