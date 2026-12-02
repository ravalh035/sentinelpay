package com.sentinelpay.user;

import com.sentinelpay.config.AppProperties;
import com.sentinelpay.exception.BusinessRuleException;
import com.sentinelpay.security.JwtService;
import com.sentinelpay.user.dto.AuthRequest;
import com.sentinelpay.user.dto.AuthResponse;
import com.sentinelpay.user.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppProperties props;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Email already registered: " + request.email());
        }
        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.USER)
                .enabled(true)
                .build();
        userRepository.save(user);
        return issueToken(user);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessRuleException("User not found"));
        return issueToken(user);
    }

    private AuthResponse issueToken(User user) {
        String token = jwtService.generateToken(user.getEmail(),
                Map.of("role", user.getRole().name(), "name", user.getFullName()));
        long expiresInSeconds = props.security().jwt().expirationMinutes() * 60;
        return AuthResponse.bearer(token, expiresInSeconds, user.getRole().name());
    }
}
