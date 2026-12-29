package com.smartlearn.entity;
import jakarta.persistence.*;

@Entity @Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String title;
    @Column(columnDefinition = "text") private String description;
    @ManyToOne(optional = false) @JoinColumn(name = "category_id") private Category category;
    @ManyToOne(optional = false) @JoinColumn(name = "instructor_id") private User instructor;

    protected Course() {}
    public Course(User instructor) { this.instructor = instructor; }
    public void update(String title, String description, Category category) {
        this.title = title; this.description = description; this.category = category;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public User getInstructor() { return instructor; }
}
