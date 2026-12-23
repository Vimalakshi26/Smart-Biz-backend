package smartbiz.auth;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record NewUser(@NotBlank @Size(max = 50) String username,
                          @NotBlank @Size(min = 8, max = 72) String password,
                          @NotNull AppUser.Role role) {}
    public record UserView(Long id, String username, AppUser.Role role, boolean active) {
        static UserView of(AppUser u) {
            return new UserView(u.getId(), u.getUsername(), u.getRole(), u.isActive());
        }
    }

    private final AppUserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(AppUserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = users.findByUsernameIgnoreCase(request.username().trim())
                .filter(AppUser::isActive)
                .filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
                .orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("status", 401,
                    "message", "Wrong username or password", "path", "/api/auth/login"));
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(8, ChronoUnit.HOURS))
                .build();
        String token = jwt.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return ResponseEntity.ok(Map.of("token", token,
                "username", user.getUsername(), "role", user.getRole()));
    }

    @GetMapping("/users")
    public List<UserView> list() {
        return users.findAll().stream().map(UserView::of).toList();
    }

    @PostMapping("/users")
    public UserView create(@Valid @RequestBody NewUser request) {
        String username = request.username().trim();
        if (users.findByUsernameIgnoreCase(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        return UserView.of(users.save(new AppUser(
                username, passwords.encode(request.password()), request.role())));
    }
}
