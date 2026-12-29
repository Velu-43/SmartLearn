package com.smartlearn.controller;
import com.smartlearn.entity.*;
import com.smartlearn.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CourseController {
    public record CourseInput(@NotBlank @Size(max = 200) String title, @Size(max = 5000) String description,
                              @NotNull Long categoryId) {}
    public record CourseView(Long id, String title, String description, Long categoryId, String category,
                             String instructor, boolean mine) {}
    public record CategoryView(Long id, String name) {}

    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final UserRepository users;
    public CourseController(CourseRepository courses, CategoryRepository categories, UserRepository users) {
        this.courses = courses; this.categories = categories; this.users = users;
    }

    @GetMapping("/categories")
    public List<CategoryView> categories() {
        return categories.findAll().stream().map(c -> new CategoryView(c.getId(), c.getName())).toList();
    }

    @GetMapping("/courses")
    public List<CourseView> search(@RequestParam(defaultValue = "") String q,
                                   @RequestParam(required = false) Long categoryId, Authentication auth) {
        return courses.search(q, categoryId).stream().map(c -> view(c, auth)).toList();
    }

    @PostMapping("/instructor/courses") @ResponseStatus(HttpStatus.CREATED)
    public CourseView create(@Valid @RequestBody CourseInput in, Authentication auth) {
        return save(new Course(users.findByEmail(auth.getName()).orElseThrow()), in, auth);
    }

    @PutMapping("/instructor/courses/{id}")
    public CourseView update(@PathVariable Long id, @Valid @RequestBody CourseInput in, Authentication auth) {
        return save(owned(id, auth), in, auth);
    }

    @DeleteMapping("/instructor/courses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication auth) { courses.delete(owned(id, auth)); }

    private Course owned(Long id, Authentication auth) {
        Course c = courses.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        if (!c.getInstructor().getEmail().equals(auth.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your course");
        return c;
    }
    private CourseView save(Course c, CourseInput in, Authentication auth) {
        Category cat = categories.findById(in.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown category"));
        c.update(in.title(), in.description(), cat);
        return view(courses.save(c), auth);
    }
    private CourseView view(Course c, Authentication auth) {
        return new CourseView(c.getId(), c.getTitle(), c.getDescription(), c.getCategory().getId(),
                c.getCategory().getName(), c.getInstructor().getName(),
                c.getInstructor().getEmail().equals(auth.getName()));
    }
}
