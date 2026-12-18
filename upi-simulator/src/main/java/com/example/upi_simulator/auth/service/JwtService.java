package com.example.upi_simulator.auth.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
  @Value("${app.jwt.secret}")
  private String secret;

  @Value("${app.jwt.expiration}")
  private Long expiration;

  private SecretKey getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(String username) {
    Date now = new Date();
    return Jwts.builder().subject(username)
        .issuedAt(now)
        .expiration(new Date(now.getTime() + expiration))
        .signWith(getSigningKey())
        .toString();
  }

  public String getUsername(String token) {
    return Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    try {
      String username = getUsername(token);
      return userDetails.getUsername().equals(username);
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  public long getExpiration() {
    return expiration;
  }
}
