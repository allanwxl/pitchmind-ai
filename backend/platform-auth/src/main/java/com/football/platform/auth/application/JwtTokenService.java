package com.football.platform.auth.application;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    public static final String PRINCIPAL_TYPE_ADMIN = "admin";
    public static final String PRINCIPAL_TYPE_USER = "user";

    private final AuthProperties authProperties;

    public JwtTokenService(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public String generateAdminToken(AdminPrincipal principal) {
        return buildToken(String.valueOf(principal.getId()),
                principal.getUsername(),
                principal.getNickname(),
                PRINCIPAL_TYPE_ADMIN);
    }

    public String generateUserToken(Long userId, String username, String nickname) {
        return buildToken(String.valueOf(userId), username, nickname, PRINCIPAL_TYPE_USER);
    }

    public ParsedToken parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        String type = claims.get("type", String.class);
        Long id = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String nickname = claims.get("nickname", String.class);
        return new ParsedToken(id, username, nickname,
                type == null ? PRINCIPAL_TYPE_ADMIN : type);
    }

    public AdminPrincipal parseAdminToken(String token) {
        ParsedToken parsed = parseToken(token);
        if (!PRINCIPAL_TYPE_ADMIN.equals(parsed.type())) {
            throw new IllegalStateException("token 类型非管理员");
        }
        return new AdminPrincipal(parsed.id(), parsed.username(), parsed.nickname(), true);
    }

    public long getExpirationSeconds() {
        return authProperties.getExpirationSeconds();
    }

    private String buildToken(String subject, String username, String nickname, String type) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(authProperties.getExpirationSeconds());
        return Jwts.builder()
                .subject(subject)
                .claim("username", username)
                .claim("nickname", nickname)
                .claim("type", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey())
                .compact();
    }

    private SecretKey secretKey() {
        byte[] bytes = authProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes);
    }

    public record ParsedToken(Long id, String username, String nickname, String type) {
    }
}