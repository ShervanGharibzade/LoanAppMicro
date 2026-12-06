package org.fl.authservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "loanapp.rate-limit")
public record RateLimitProperties(
        Integer loginLimit,
        Integer registerLimit
) {
    public RateLimitProperties {
        loginLimit = loginLimit == null ? 20 : loginLimit;
        registerLimit = registerLimit == null ? 10 : registerLimit;
    }
}