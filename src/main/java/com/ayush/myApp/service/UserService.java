package com.ayush.myApp.service;

import com.ayush.myApp.dto.AuthenticationResponse;
import com.ayush.myApp.dto.LoginRequest;
import com.ayush.myApp.dto.RegisterRequest;
import com.ayush.myApp.dto.UserResponse;
import com.ayush.myApp.exception.DuplicateResourceException;
import com.ayush.myApp.exception.InvalidCredentialsException;
import com.ayush.myApp.model.Role;
import com.ayush.myApp.model.User;
import com.ayush.myApp.repository.UserRepository;
import com.ayush.myApp.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User(null, username, email, passwordEncoder.encode(request.password()), Role.USER, null);
        return toResponse(userRepository.save(user));
    }

    public AuthenticationResponse login(LoginRequest request) {
        String loginValue = request.usernameOrEmail().trim();
        User user = userRepository.findByUsernameIgnoreCase(loginValue)
                .or(() -> userRepository.findByEmailIgnoreCase(loginValue))
                .orElseThrow(InvalidCredentialsException::new);

        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(user.getUsername(), request.password()));
        } catch (BadCredentialsException exception) {
            throw new InvalidCredentialsException();
        }

        return new AuthenticationResponse(jwtService.generateToken(user), "Bearer", toResponse(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
