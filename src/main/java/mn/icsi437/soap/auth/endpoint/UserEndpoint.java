package mn.icsi437.soap.auth.endpoint;

import mn.icsi437.soap.auth.model.User;
import mn.icsi437.soap.auth.repository.UserRepository;
import mn.icsi437.soap.auth.service.JwtTokenService;
import mn.icsi437.soap.auth.model.message.*;

import org.springframework.ws.server.endpoint.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

@Endpoint
/**
 * SOAP service endpoint controller for handling soap xml requests
 */
public class UserEndpoint {

	/**
	 * Hard typed namespace URI for checking the xml
	 */
    private static final String NAMESPACE_URI = "http://auth.soap.icsi437.mn";

    @Autowired
    /**
     * User repository instance for working with the database
     */
    private UserRepository userRepository;

    @Autowired
    /**
     * JWT token service instance for creating tokens
     */
    private JwtTokenService jwtTokenService;

    /**
     * Encryption encoder instance for encoding passwords
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "RegisterUserRequest")
    @ResponsePayload
    /**
     * Method for handling user registration requests
     * @param request Incoming request object
     * @return Outgoing response object
     */
    public RegisterUserResponse registerUser(@RequestPayload RegisterUserRequest request) {

    	// Response object initialization
        RegisterUserResponse response = new RegisterUserResponse();

        // Check if an user with current username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            // If it exists return message
        	response.setMessage("Username already exists");
            return response;
        }

        // Build user object
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        // Save new user to DB
        userRepository.save(user);

        // Generate token for the user
        String token = jwtTokenService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        // Set response fields
        response.setMessage("User registered successfully");
        response.setToken(token);

        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "LoginUserRequest")
    @ResponsePayload
    /**
     * Method for handling user login requests
     * @param request Incoming request object
     * @return Outgoing response object
     */
    public LoginUserResponse loginUser(@RequestPayload LoginUserRequest request) {

    	// Response object initialization
        LoginUserResponse response = new LoginUserResponse();

        // Get user object via its username from DB and save it in a optional object in case user not exists
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

        // If no user is found set response and return
        if (optionalUser.isEmpty()) {
            response.setMessage("Invalid username or password");
            return response;
        }

        // If user is found create actual user object
        User user = optionalUser.get();

        // Validate user password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.setMessage("Invalid username or password");
            return response;
        }
 
        // Generate token via token service
        String token = jwtTokenService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        // Set response fields
        response.setMessage("Login successful");
        response.setToken(token);

        return response;
    }
}