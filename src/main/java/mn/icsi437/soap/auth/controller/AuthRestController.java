package mn.icsi437.soap.auth.controller;

import mn.icsi437.soap.auth.model.User;
import mn.icsi437.soap.auth.repository.UserRepository;
import mn.icsi437.soap.auth.service.JwtTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:8084")
public class AuthRestController {

    @Autowired private UserRepository userRepository;
    @Autowired private JwtTokenService jwtTokenService;
    private final RestClient restClient = RestClient.create();

    @Value("${services.profile}")
    private String profileServiceUrl;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        if (userRepository.findByUsername(req.username()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username already taken"));
        }

        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(encoder.encode(req.password()));
        user.setRole("USER");
        user = userRepository.save(user);

        Map<String, Object> profileBody = Map.of(
                "id",    user.getId(),
                "name",  user.getUsername(),
                "email", user.getEmail()
        );

        try {
            restClient.post()
                    .uri(profileServiceUrl + "/users")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(profileBody)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Warning: could not create profile row — " + e.getMessage());
        }

        String token = jwtTokenService.generateToken(
                user.getId(), user.getUsername(), "ROLE_" + user.getRole());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "User registered successfully",
                "token",   token,
                "userId",  user.getId()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        Optional<User> opt = userRepository.findByUsername(req.username());

        if (opt.isEmpty() || !encoder.matches(req.password(), opt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        User user = opt.get();
        String token = jwtTokenService.generateToken(
                user.getId(), user.getUsername(), "ROLE_" + user.getRole());

        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "token",   token,
                "userId",  user.getId()
        ));
    }

    record RegisterRequest(String username, String email, String password) {}
    record LoginRequest(String username, String password) {}
}