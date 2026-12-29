package com.smartlearn.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity @Table(name = "quizzes")
public class Quiz {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long courseId;
    private String title;
    private Integer passScore;

    protected Quiz() {}
    public Quiz(Long courseId, String title, Integer passScore) { this.courseId = courseId; this.title = title; this.passScore = passScore; }
    public Long getId() { return id; }
    public Long getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public Integer getPassScore() { return passScore; }
}
