package com.example.attendance.utils;

import com.example.attendance.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_REAL_NAME = "realName";
    private static final String CLAIM_ROLE_CODE = "roleCode";

    private final JwtProperties jwtProperties;

    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(LoginUser loginUser) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtProperties.getExpireMinutes() * 60 * 1000);
        return Jwts.builder()
                .setSubject(loginUser.getUsername())
                .claim(CLAIM_USER_ID, loginUser.getUserId())
                .claim(CLAIM_USERNAME, loginUser.getUsername())
                .claim(CLAIM_REAL_NAME, loginUser.getRealName())
                .claim(CLAIM_ROLE_CODE, loginUser.getRoleCode())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        Number userId = claims.get(CLAIM_USER_ID, Number.class);
        return new LoginUser(
                userId == null ? null : userId.longValue(),
                claims.get(CLAIM_USERNAME, String.class),
                claims.get(CLAIM_REAL_NAME, String.class),
                claims.get(CLAIM_ROLE_CODE, String.class)
        );
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
