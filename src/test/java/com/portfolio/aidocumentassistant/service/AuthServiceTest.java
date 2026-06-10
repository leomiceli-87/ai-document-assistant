package com.portfolio.aidocumentassistant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.portfolio.aidocumentassistant.domain.User;
import com.portfolio.aidocumentassistant.dto.AuthDtos.RegisterRequest;
import com.portfolio.aidocumentassistant.mapper.UserMapper;
import com.portfolio.aidocumentassistant.repository.UserRepository;
import com.portfolio.aidocumentassistant.security.JwtService;
import java.lang.reflect.Field;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(userRepository, passwordEncoder, jwtService, new UserMapper());
    }

    @Test
    void registersNormalizedUserAndReturnsToken() throws Exception {
        when(userRepository.existsByEmailIgnoreCase("senior@example.com")).thenReturn(false);
        when(passwordEncoder.encode("strong-password")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            Field id = User.class.getDeclaredField("id");
            id.setAccessible(true);
            id.set(user, UUID.randomUUID());
            return user;
        });
        when(jwtService.generate(any(User.class))).thenReturn("jwt");
        when(jwtService.expirationSeconds()).thenReturn(3600L);

        var response = service.register(
                new RegisterRequest(" Senior@Example.com ", "strong-password", "Senior Developer"));

        assertThat(response.accessToken()).isEqualTo("jwt");
        assertThat(response.user().email()).isEqualTo("senior@example.com");
    }
}
