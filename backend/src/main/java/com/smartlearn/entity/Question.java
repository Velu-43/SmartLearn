package com.smartlearn.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity @Table(name = "questions")
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long quizId;
    private String text;
    @Column(name = "option_a") private String optionA;
    @Column(name = "option_b") private String optionB;
    @Column(name = "option_c") private String optionC;
    @Column(name = "option_d") private String optionD;
    @JdbcTypeCode(SqlTypes.CHAR) private String correctOption;

    protected Question() {}
    public Question(Long quizId, String text, String optionA, String optionB, String optionC, String optionD, String correctOption) { this.quizId = quizId; this.text = text; this.optionA = optionA; this.optionB = optionB; this.optionC = optionC; this.optionD = optionD; this.correctOption = correctOption; }
    public Long getId() { return id; }
    public Long getQuizId() { return quizId; }
    public String getText() { return text; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getCorrectOption() { return correctOption; }
}
