package org.fl.authservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.authservice.config.JwtProperties;
import org.fl.authservice.domain.RefreshToken;
import org.fl.authservice.domain.User;
import org.fl.authservice.dto.TokenResponse;
import org.fl.authservice.exception.InvalidRefreshTokenException;
import org.fl.authservice.repository.AuthRepository;
import org.fl.authservice.repository.RefreshTokenRepository;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties props;
    private final RefreshTokenRepository refreshTokens;
    private final AuthRepository users;
    private final SecureRandom random = new SecureRandom();



    @Transactional
    public TokenResponse issue(User user) {
        return new TokenResponse(
                accessToken(user),
                newRefreshToken(user.getId()),
                "Bearer",
                props.accessTokenTtl().toSeconds());
    }


    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public TokenResponse refresh(String rawToken) {
        RefreshToken stored = refreshTokens.findByTokenHash(hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);

        if (stored.isRevoked()) {
            refreshTokens.revokeAllForUser(stored.getUserId());
            throw new InvalidRefreshTokenException();
        }
        if (stored.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidRefreshTokenException();
        }

        User user = users.findById(stored.getUserId())
                .filter(User::isEnabled)
                .orElseThrow(InvalidRefreshTokenException::new);

        stored.setRevoked(true);
        return issue(user);
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokens.findByTokenHash(hash(rawToken)).ifPresent(RefreshToken::revoke);
    }

    private String accessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.issuer())
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plus(props.accessTokenTtl()))
                .id(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String newRefreshToken(UUID userId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String raw = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        refreshTokens.save(RefreshToken.builder()
                .userId(userId)
                .tokenHash(hash(raw))
                .expiresAt(LocalDateTime.now().plus(props.refreshTokenTtl()))
                .build());

        return raw;
    }

    static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
