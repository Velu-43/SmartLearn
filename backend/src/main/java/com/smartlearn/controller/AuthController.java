package com.smartlearn.controller;
import com.smartlearn.entity.User;
import com.smartlearn.repository.*;
import com.smartlearn.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AuthController {
    public record Register(@NotBlank @Size(max = 100) String name, @NotBlank @Email @Size(max = 150) String email,
                           @NotNull @Size(min = 8, max = 64) String password,
                           @NotNull @Pattern(regexp = "STUDENT|INSTRUCTOR") String role) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}
    public record Profile(String name, String email, String role) {}
    public record Session(String token, Profile user) {}

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    public AuthController(UserRepository users, RoleRepository roles, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.roles = roles; this.encoder = encoder; this.jwt = jwt;
    }

    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public Session register(@Valid @RequestBody Register r) {
        String email = r.email().toLowerCase();
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = users.save(new User(r.name(), email, encoder.encode(r.password()),
                roles.findByName(r.role()).orElseThrow()));
        return session(u);
    }

    @PostMapping("/auth/login")
    public Session login(@Valid @RequestBody Login r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .filter(x -> x.isEnabled() && encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return session(u);
    }

    @GetMapping("/me")
    public Profile me(Authentication auth) { return profile(users.findByEmail(auth.getName()).orElseThrow()); }

    private Profile profile(User u) { return new Profile(u.getName(), u.getEmail(), u.getRole().getName()); }
    private Session session(User u) { return new Session(jwt.create(u.getEmail()), profile(u)); }
}
