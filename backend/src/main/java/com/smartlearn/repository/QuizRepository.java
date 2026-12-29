package com.smartlearn.repository;
import com.smartlearn.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCourseId(Long courseId);
}
