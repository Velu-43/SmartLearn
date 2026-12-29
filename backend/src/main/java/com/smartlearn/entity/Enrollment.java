package com.smartlearn.entity;
import jakarta.persistence.*;

@Entity @Table(name = "enrollments")
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long courseId;

    protected Enrollment() {}
    public Enrollment(Long userId, Long courseId) { this.userId = userId; this.courseId = courseId; }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getCourseId() { return courseId; }
}
