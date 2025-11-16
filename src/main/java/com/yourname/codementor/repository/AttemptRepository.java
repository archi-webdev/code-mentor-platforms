package com.yourname.codementor.repository;

import com.yourname.codementor.entity.Attempt;
import com.yourname.codementor.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByUser(User user);
    List<Attempt> findByUserAndIsCorrect(User user, boolean isCorrect);
    boolean existsByUserAndTaskId(User user, Long taskId);
    // ✅ Удалил неправильный метод
}