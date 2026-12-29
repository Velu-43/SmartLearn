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
public class AdminController {
    public record Stats(long users, long courses, long enrollments, long certificates) {}
    public record UserView(Long id, String name, String email, String role, boolean enabled) {}
    public record UserInput(@NotNull @Pattern(regexp = "STUDENT|INSTRUCTOR|ADMIN") String role,
                            @NotNull Boolean enabled) {}
    public record CategoryInput(@NotBlank @Size(max = 100) String name) {}
    public record CourseStats(Long courseId, String title, long students) {}

    private final UserRepository users;
    private final RoleRepository roles;
    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final EnrollmentRepository enrollments;
    private final CertificateRepository certificates;
    public AdminController(UserRepository users, RoleRepository roles, CourseRepository courses,
            CategoryRepository categories, EnrollmentRepository enrollments, CertificateRepository certificates) {
        this.users = users; this.roles = roles; this.courses = courses; this.categories = categories;
        this.enrollments = enrollments; this.certificates = certificates;
    }

    @GetMapping("/admin/stats")
    public Stats stats() {
        return new Stats(users.count(), courses.count(), enrollments.count(), certificates.count());
    }

    @GetMapping("/admin/users")
    public List<UserView> users() {
        return users.findAll().stream().map(u -> new UserView(u.getId(), u.getName(), u.getEmail(),
                u.getRole().getName(), u.isEnabled())).toList();
    }

    @PutMapping("/admin/users/{id}")
    public void update(@PathVariable Long id, @Valid @RequestBody UserInput in, Authentication auth) {
        User u = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (u.getEmail().equals(auth.getName()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot change your own account");
        u.setRole(roles.findByName(in.role()).orElseThrow());
        u.setEnabled(in.enabled());
        users.save(u);
    }

    @PostMapping("/admin/categories") @ResponseStatus(HttpStatus.CREATED)
    public void addCategory(@Valid @RequestBody CategoryInput in) { categories.save(new Category(in.name().trim())); }

    @DeleteMapping("/admin/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) { categories.deleteById(id); }

    @GetMapping("/instructor/dashboard")
    public List<CourseStats> instructor(Authentication auth) {
        return courses.findByInstructorEmail(auth.getName()).stream()
                .map(c -> new CourseStats(c.getId(), c.getTitle(), enrollments.countByCourseId(c.getId()))).toList();
    }
}
