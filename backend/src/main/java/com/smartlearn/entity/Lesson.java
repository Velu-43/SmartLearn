package com.smartlearn.entity;
import jakarta.persistence.*;

@Entity @Table(name = "lessons")
public class Lesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long courseId;
    private String title;
    private String videoUrl;
    private Integer position;

    protected Lesson() {}
    public Lesson(Long courseId, String title, String videoUrl, Integer position) { this.courseId = courseId; this.title = title; this.videoUrl = videoUrl; this.position = position; }
    public Long getId() { return id; }
    public Long getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public String getVideoUrl() { return videoUrl; }
    public Integer getPosition() { return position; }
}
