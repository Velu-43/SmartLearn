package com.smartlearn.repository;
import com.smartlearn.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    boolean existsByUserIdAndQuizIdAndScoreGreaterThanEqual(Long userId, Long quizId, Integer score);
}
