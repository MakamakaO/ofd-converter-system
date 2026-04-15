package com.fanny.ofd.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

  private final Key key;
  private final long expireMinutes;

  public JwtUtil(
    @Value("${jwt.secret}") String secret,
    @Value("${jwt.expire-minutes}") long expireMinutes
  ) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expireMinutes = expireMinutes;
  }

  public String generateToken(String subject, Map<String, Object> claims) {
    Instant now = Instant.now();
    return Jwts.builder()
      .claims(claims)
      .subject(subject)
      .issuedAt(Date.from(now))
      .expiration(Date.from(now.plus(expireMinutes, ChronoUnit.MINUTES)))
      .signWith(key)
      .compact();
  }

  public Claims parseToken(String token) {
    return Jwts.parser()
      .verifyWith((javax.crypto.SecretKey) key)
      .build()
      .parseSignedClaims(token)
      .getPayload();
  }

  public boolean validateToken(String token) {
    try {
      parseToken(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}
