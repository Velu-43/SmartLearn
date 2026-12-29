package com.smartlearn.controller;
import com.smartlearn.entity.*;
import com.smartlearn.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AssessmentController {
    public record QuizInput(@NotBlank @Size(max = 200) String title, @NotNull @Min(0) @Max(100) Integer passScore) {}
    public record QuestionInput(@NotBlank @Size(max = 500) String text,
            @NotBlank @Size(max = 200) String optionA, @NotBlank @Size(max = 200) String optionB,
            @NotBlank @Size(max = 200) String optionC, @NotBlank @Size(max = 200) String optionD,
            @NotNull @Pattern(regexp = "[ABCD]") String correctOption) {}
    public record QuestionView(Long id, String text, List<String> options) {}
    public record QuizView(Long id, String title, int passScore, List<QuestionView> questions) {}
    public record Answers(@NotNull Map<Long, String> answers) {}
    public record Result(int score, boolean passed) {}
    public record CertificateView(String code, String student, String course, LocalDateTime issuedAt) {}

    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final QuizAttemptRepository attempts;
    private final CertificateRepository certificates;
    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final LessonProgressRepository progress;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    public AssessmentController(QuizRepository quizzes, QuestionRepository questions, QuizAttemptRepository attempts,
            CertificateRepository certificates, CourseRepository courses, LessonRepository lessons,
            LessonProgressRepository progress, EnrollmentRepository enrollments, UserRepository users) {
        this.quizzes = quizzes; this.questions = questions; this.attempts = attempts;
        this.certificates = certificates; this.courses = courses; this.lessons = lessons;
        this.progress = progress; this.enrollments = enrollments; this.users = users;
    }

    @GetMapping("/courses/{courseId}/quizzes")
    public List<QuizView> list(@PathVariable Long courseId, Authentication auth) {
        User u = user(auth);
        if (!course(courseId).getInstructor().getId().equals(u.getId())) requireEnrolled(u, courseId);
        // Correct answers are never sent to the browser
        return quizzes.findByCourseId(courseId).stream().map(z -> new QuizView(z.getId(), z.getTitle(), z.getPassScore(),
                questions.findByQuizId(z.getId()).stream().map(q -> new QuestionView(q.getId(), q.getText(),
                        List.of(q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()))).toList())).toList();
    }

    @PostMapping("/instructor/courses/{courseId}/quizzes") @ResponseStatus(HttpStatus.CREATED)
    public QuizView create(@PathVariable Long courseId, @Valid @RequestBody QuizInput in, Authentication auth) {
        requireOwner(courseId, auth);
        Quiz z = quizzes.save(new Quiz(courseId, in.title(), in.passScore()));
        return new QuizView(z.getId(), z.getTitle(), z.getPassScore(), List.of());
    }

    @PostMapping("/instructor/quizzes/{quizId}/questions") @ResponseStatus(HttpStatus.CREATED)
    public void addQuestion(@PathVariable Long quizId, @Valid @RequestBody QuestionInput in, Authentication auth) {
        requireOwner(quiz(quizId).getCourseId(), auth);
        questions.save(new Question(quizId, in.text(), in.optionA(), in.optionB(), in.optionC(), in.optionD(),
                in.correctOption()));
    }

    @PostMapping("/student/quizzes/{quizId}/attempts")
    public Result attempt(@PathVariable Long quizId, @Valid @RequestBody Answers in, Authentication auth) {
        User u = user(auth);
        Quiz z = quiz(quizId);
        requireEnrolled(u, z.getCourseId());
        List<Question> all = questions.findByQuizId(quizId);
        if (all.isEmpty()) throw error(HttpStatus.BAD_REQUEST, "This quiz has no questions yet");
        long right = all.stream().filter(q -> q.getCorrectOption().equals(in.answers().get(q.getId()))).count();
        int score = (int) (right * 100 / all.size());
        attempts.save(new QuizAttempt(u.getId(), quizId, score));
        return new Result(score, score >= z.getPassScore());
    }

    @PostMapping("/student/courses/{courseId}/certificate")
    public CertificateView certificate(@PathVariable Long courseId, Authentication auth) {
        User u = user(auth);
        Course c = course(courseId);
        requireEnrolled(u, courseId);
        Certificate cert = certificates.findByUserIdAndCourseId(u.getId(), courseId).orElseGet(() -> {
            List<Long> ids = lessons.findByCourseIdOrderByPosition(courseId).stream().map(Lesson::getId).toList();
            if (ids.isEmpty() || progress.findByUserIdAndLessonIdIn(u.getId(), ids).size() < ids.size())
                throw error(HttpStatus.BAD_REQUEST, "Complete all lessons first");
            boolean failed = quizzes.findByCourseId(courseId).stream()
                    .filter(z -> !questions.findByQuizId(z.getId()).isEmpty())
                    .anyMatch(z -> !attempts.existsByUserIdAndQuizIdAndScoreGreaterThanEqual(
                            u.getId(), z.getId(), z.getPassScore()));
            if (failed) throw error(HttpStatus.BAD_REQUEST, "Pass all quizzes first");
            return certificates.save(new Certificate(u.getId(), courseId, UUID.randomUUID().toString(),
                    LocalDateTime.now()));
        });
        return new CertificateView(cert.getCode(), u.getName(), c.getTitle(), cert.getIssuedAt());
    }

    private User user(Authentication auth) { return users.findByEmail(auth.getName()).orElseThrow(); }
    private Course course(Long id) {
        return courses.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Course not found"));
    }
    private Quiz quiz(Long id) {
        return quizzes.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Quiz not found"));
    }
    private void requireOwner(Long courseId, Authentication auth) {
        if (!course(courseId).getInstructor().getEmail().equals(auth.getName()))
            throw error(HttpStatus.FORBIDDEN, "This is not your course");
    }
    private void requireEnrolled(User u, Long courseId) {
        if (!enrollments.existsByUserIdAndCourseId(u.getId(), courseId))
            throw error(HttpStatus.FORBIDDEN, "Enroll in this course first");
    }
    private ResponseStatusException error(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
