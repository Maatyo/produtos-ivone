package com.produtosivone.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    // Em produção: carregar de variável de ambiente / vault
    private final String SECRET = "umaChaveSecretaGrandeParaTokenJwtQueTenhaPeloMenos32Caracteres";
    private final long ACCESS_TOKEN_EXP_MS = 1000L * 60 * 15; // 15 min
    private final long REFRESH_TOKEN_EXP_MS = 1000L * 60 * 60 * 24 * 7; // 7 dias

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    // Gera access token (curta duração)
    public String generateAccessToken(String username) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + ACCESS_TOKEN_EXP_MS);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Gera refresh token (longa duração) — aqui com jti para identificar
    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + REFRESH_TOKEN_EXP_MS);
        return Jwts.builder()
                .setSubject(username)
                .setId(UUID.randomUUID().toString()) // jti
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }


    // Extrai username do token (access ou refresh)
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extrai jti (id) do token — útil para refresh token tracking
    public String extractJti(String token) {
        return extractAllClaims(token).getId();
    }

    // Valida access token comparando com UserDetails
    public boolean validateAccessToken(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Valida refresh token (apenas checagem básica de assinatura/expiração e username)
    public boolean validateRefreshToken(String token, String username) {
        try {
            String subj = extractUsername(token);
            return subj.equals(username) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        Date exp = extractAllClaims(token).getExpiration();
        return exp.before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
