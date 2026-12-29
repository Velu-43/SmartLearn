package com.smartlearn.repository;
import com.smartlearn.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourseIdOrderByPosition(Long courseId);
}
