package com.smartlearn.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity @Table(name = "quiz_attempts")
public class QuizAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long quizId;
    private Integer score;

    protected QuizAttempt() {}
    public QuizAttempt(Long userId, Long quizId, Integer score) { this.userId = userId; this.quizId = quizId; this.score = score; }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getQuizId() { return quizId; }
    public Integer getScore() { return score; }
}
