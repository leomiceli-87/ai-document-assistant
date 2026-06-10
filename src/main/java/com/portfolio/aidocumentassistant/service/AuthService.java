package com.portfolio.aidocumentassistant.service;

import com.portfolio.aidocumentassistant.domain.User;
import com.portfolio.aidocumentassistant.dto.AuthDtos.AuthResponse;
import com.portfolio.aidocumentassistant.dto.AuthDtos.LoginRequest;
import com.portfolio.aidocumentassistant.dto.AuthDtos.RegisterRequest;
import com.portfolio.aidocumentassistant.exception.ConflictException;
import com.portfolio.aidocumentassistant.exception.ResourceNotFoundException;
import com.portfolio.aidocumentassistant.mapper.UserMapper;
import com.portfolio.aidocumentassistant.repository.UserRepository;
import com.portfolio.aidocumentassistant.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = userRepository.save(
                new User(email, passwordEncoder.encode(request.password()), request.displayName().trim()));
        return response(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(
                jwtService.generate(user), "Bearer", jwtService.expirationSeconds(), userMapper.toResponse(user));
    }
}
