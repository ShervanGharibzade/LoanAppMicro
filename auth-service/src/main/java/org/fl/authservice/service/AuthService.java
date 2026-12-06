package org.fl.authservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.authservice.config.KafkaTopics;
import org.fl.authservice.domain.User;
import org.fl.authservice.dto.*;
import org.fl.authservice.event.UserRegisteredEvent;
import org.fl.authservice.exception.EmailAlreadyRegisteredException;
import org.fl.authservice.exception.InvalidCredentialsException;
import org.fl.authservice.repository.AuthRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final OutboxService outboxService;
    private final KafkaTemplate<String, String> kafkaTemplate;


    @Transactional
    public String register(CreateUserDto dto) {
        String email = normalize(dto.email());
        boolean UserExist = authRepository.existsByEmail(dto.email());

        if (UserExist) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = User.builder()
                .email(email)
                .firstName(dto.firstName().trim())
                .lastName(dto.LastName().trim())
                .passwordHash(passwordEncoder.encode(dto.password()))
                .build();

        User savedUser = authRepository.save(user);

        outboxService.add(
                KafkaTopics.USER_REGISTER_TOPIC,
                String.valueOf(savedUser.getId()),
                "UserRegistered",
                new EventEnvelope<>(
                        UUID.randomUUID().toString(),
                        "UserRegistered",
                        1,
                        Instant.now(),
                        new UserRegisteredEvent(savedUser.getId(), savedUser.getEmail())
                ));

        return "user created successfully";
    }


    public TokenResponse login(LoginUserDto dto){
        String email = normalize(dto.email());

        User user = authRepository.findByEmail(normalize(dto.email())).orElse(null);

        boolean passwordMatch = passwordEncoder.matches(dto.password(), dto.password());

        if (user == null || !passwordMatch || !user.isEnabled()) {
            throw new InvalidCredentialsException();
        }

        return tokenService.issue(user);
    }

    public TokenResponse refresh(String refreshToken) {
        return tokenService.refresh(refreshToken);
    }

    public void logout(String refreshToken) {
        tokenService.revoke(refreshToken);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        return authRepository.findById(userId)
                .filter(User::isEnabled)
                .map(AuthService::toResponse)
                .orElseThrow(InvalidCredentialsException::new);
    }

    private static UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getCreatedAt());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
