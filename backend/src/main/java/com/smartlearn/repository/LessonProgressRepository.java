package com.smartlearn.repository;
import com.smartlearn.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    boolean existsByUserIdAndLessonId(Long userId, Long lessonId);
    List<LessonProgress> findByUserIdAndLessonIdIn(Long userId, List<Long> lessonIds);
}
