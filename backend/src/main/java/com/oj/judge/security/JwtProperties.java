package com.oj.judge.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly-typed JWT configuration bound from the "oj.jwt" prefix.
 */
@ConfigurationProperties(prefix = "oj.jwt")
public record JwtProperties(
        String secret,
        long accessExpirationMs,
        long refreshExpirationMs,
        String issuer) {
}
