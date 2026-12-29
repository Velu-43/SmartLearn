package com.smartlearn.controller;
import com.smartlearn.entity.*;
import com.smartlearn.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class LearningController {
    public record LessonInput(@NotBlank @Size(max = 200) String title,
            @NotNull @Size(max = 500) @Pattern(regexp = "https://.+", message = "must start with https://") String videoUrl,
            @NotNull @Min(1) Integer position) {}
    public record LessonView(Long id, String title, String videoUrl, int position, boolean completed) {}
    public record Progress(Long courseId, int percent) {}

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final EnrollmentRepository enrollments;
    private final LessonProgressRepository progress;
    private final UserRepository users;
    public LearningController(CourseRepository courses, LessonRepository lessons, EnrollmentRepository enrollments,
                              LessonProgressRepository progress, UserRepository users) {
        this.courses = courses; this.lessons = lessons; this.enrollments = enrollments;
        this.progress = progress; this.users = users;
    }

    @GetMapping("/courses/{courseId}/lessons")
    public List<LessonView> list(@PathVariable Long courseId, Authentication auth) {
        User u = user(auth);
        if (!course(courseId).getInstructor().getId().equals(u.getId())) requireEnrolled(u, courseId);
        List<Lesson> all = lessons.findByCourseIdOrderByPosition(courseId);
        Set<Long> done = done(u, all);
        return all.stream().map(l -> view(l, done.contains(l.getId()))).toList();
    }

    @PostMapping("/instructor/courses/{courseId}/lessons") @ResponseStatus(HttpStatus.CREATED)
    public LessonView add(@PathVariable Long courseId, @Valid @RequestBody LessonInput in, Authentication auth) {
        requireOwner(courseId, auth);
        return view(lessons.save(new Lesson(courseId, in.title(), in.videoUrl(), in.position())), false);
    }

    @DeleteMapping("/instructor/lessons/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication auth) {
        Lesson l = lesson(id);
        requireOwner(l.getCourseId(), auth);
        lessons.delete(l);
    }

    @PostMapping("/student/courses/{courseId}/enroll")
    public Progress enroll(@PathVariable Long courseId, Authentication auth) {
        User u = user(auth);
        course(courseId);
        if (!enrollments.existsByUserIdAndCourseId(u.getId(), courseId))
            enrollments.save(new Enrollment(u.getId(), courseId));
        return percent(u, courseId);
    }

    @PostMapping("/student/lessons/{id}/complete")
    public Progress complete(@PathVariable Long id, Authentication auth) {
        User u = user(auth);
        Lesson l = lesson(id);
        requireEnrolled(u, l.getCourseId());
        if (!progress.existsByUserIdAndLessonId(u.getId(), id))
            progress.save(new LessonProgress(u.getId(), id));
        return percent(u, l.getCourseId());
    }

    @GetMapping("/student/dashboard")
    public List<Progress> dashboard(Authentication auth) {
        User u = user(auth);
        return enrollments.findByUserId(u.getId()).stream().map(e -> percent(u, e.getCourseId())).toList();
    }

    private User user(Authentication auth) { return users.findByEmail(auth.getName()).orElseThrow(); }
    private Course course(Long id) {
        return courses.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Course not found"));
    }
    private Lesson lesson(Long id) {
        return lessons.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Lesson not found"));
    }
    private void requireOwner(Long courseId, Authentication auth) {
        if (!course(courseId).getInstructor().getEmail().equals(auth.getName()))
            throw error(HttpStatus.FORBIDDEN, "This is not your course");
    }
    private void requireEnrolled(User u, Long courseId) {
        if (!enrollments.existsByUserIdAndCourseId(u.getId(), courseId))
            throw error(HttpStatus.FORBIDDEN, "Enroll in this course first");
    }
    private Set<Long> done(User u, List<Lesson> all) {
        return progress.findByUserIdAndLessonIdIn(u.getId(), all.stream().map(Lesson::getId).toList())
                .stream().map(LessonProgress::getLessonId).collect(Collectors.toSet());
    }
    private Progress percent(User u, Long courseId) {
        List<Lesson> all = lessons.findByCourseIdOrderByPosition(courseId);
        return new Progress(courseId, all.isEmpty() ? 0 : done(u, all).size() * 100 / all.size());
    }
    private LessonView view(Lesson l, boolean completed) {
        return new LessonView(l.getId(), l.getTitle(), l.getVideoUrl(), l.getPosition(), completed);
    }
    private ResponseStatusException error(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
