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
/**
 * Rest controller for handling json requests on "/auth" path
 */
public class AuthRestController {

    @Autowired
    // Repository instance for doing CRUD operations
    private UserRepository userRepository;
    
    @Autowired
    // Token service for generating tokens
    private JwtTokenService jwtTokenService;
    
    // Rest client for communicating between services
    private final RestClient restClient = RestClient.create();

    @Value("${services.profile}")
    // User profile service URL
    private String profileServiceUrl;

    // Encryption encoder instance for encoding password
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    /**
     * Method for handling POST requests on "/register" path
     * @param req Incoming request object
     * @return Outgoing response object
     */
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        // Check if user registration with username already exists
    	if (userRepository.findByUsername(req.username()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username already taken"));
        }

    	// Build new user registration object
        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(encoder.encode(req.password()));
        user.setRole("USER");
        user = userRepository.save(user);

        // Build response object
        Map<String, Object> profileBody = Map.of(
                "id",    user.getId(),
                "name",  user.getUsername(),
                "email", user.getEmail()
        );

        // Create new user profile via calling the profile json service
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

        // Generate token for user
        String token = jwtTokenService.generateToken(
                user.getId(), user.getUsername(), "ROLE_" + user.getRole());

        // Set response fields
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "User registered successfully",
                "token",   token,
                "userId",  user.getId()
        ));
    }

    @PostMapping("/login")
    /**
     * Method for handling POST requests on "/login" path
     * @param req Incoming request object
     * @return Outgoing response object
     */
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        // Find user by username from database and store it in a optional object
    	Optional<User> opt = userRepository.findByUsername(req.username());

    	// Validate username and password
        if (opt.isEmpty() || !encoder.matches(req.password(), opt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        // Save optional user to actual user object
        User user = opt.get();
        // Generate token
        String token = jwtTokenService.generateToken(
                user.getId(), user.getUsername(), "ROLE_" + user.getRole());

        // Set response fields and return
        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "token",   token,
                "userId",  user.getId()
        ));
    }

    record RegisterRequest(String username, String email, String password) {}
    record LoginRequest(String username, String password) {}
}