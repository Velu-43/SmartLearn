package com.smartlearn.entity;
import jakarta.persistence.*;

@Entity @Table(name = "lesson_progress")
public class LessonProgress {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long lessonId;

    protected LessonProgress() {}
    public LessonProgress(Long userId, Long lessonId) { this.userId = userId; this.lessonId = lessonId; }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getLessonId() { return lessonId; }
}
