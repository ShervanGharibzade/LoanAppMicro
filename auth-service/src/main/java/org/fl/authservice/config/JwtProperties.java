package org.fl.authservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "loanapp.jwt")
public record JwtProperties(
        String issuer,
        Duration accessTokenTtl,
        Duration refreshTokenTtl,
        String keyId,
        String privateKey,
        String publicKey
) {
    public JwtProperties {
        if (issuer == null || issuer.isBlank()) issuer = "loanapp-auth";
        if (accessTokenTtl == null) accessTokenTtl = Duration.ofMinutes(15);
        if (refreshTokenTtl == null) refreshTokenTtl = Duration.ofDays(7);
        if (keyId == null || keyId.isBlank()) keyId = "loanapp-key-1";
    }
}

