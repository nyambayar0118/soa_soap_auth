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
public class UserEndpoint {

    private static final String NAMESPACE_URI = "http://auth.soap.icsi437.mn";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "RegisterUserRequest")
    @ResponsePayload
    public RegisterUserResponse registerUser(@RequestPayload RegisterUserRequest request) {

        RegisterUserResponse response = new RegisterUserResponse();

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            response.setMessage("Username already exists");
            return response;
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        String token = jwtTokenService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        response.setMessage("User registered successfully");
        response.setToken(token);

        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "LoginUserRequest")
    @ResponsePayload
    public LoginUserResponse loginUser(@RequestPayload LoginUserRequest request) {

        LoginUserResponse response = new LoginUserResponse();

        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

        if (optionalUser.isEmpty()) {
            response.setMessage("Invalid username or password");
            return response;
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.setMessage("Invalid username or password");
            return response;
        }

        String token = jwtTokenService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        response.setMessage("Login successful");
        response.setToken(token);

        return response;
    }
}