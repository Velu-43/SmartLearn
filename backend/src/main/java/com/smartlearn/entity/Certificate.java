package com.smartlearn.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity @Table(name = "certificates")
public class Certificate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long courseId;
    @JdbcTypeCode(SqlTypes.CHAR) private String code;
    private LocalDateTime issuedAt;

    protected Certificate() {}
    public Certificate(Long userId, Long courseId, String code, LocalDateTime issuedAt) { this.userId = userId; this.courseId = courseId; this.code = code; this.issuedAt = issuedAt; }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getCourseId() { return courseId; }
    public String getCode() { return code; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
}
