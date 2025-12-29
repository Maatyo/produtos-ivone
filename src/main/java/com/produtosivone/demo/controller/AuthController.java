package com.produtosivone.demo.controller;

import com.produtosivone.demo.security.LoginRequest;
import com.produtosivone.demo.security.AuthResponse;
import com.produtosivone.demo.security.JwtUtil;
import com.produtosivone.demo.service.RefreshTokenService;

import com.produtosivone.demo.repository.UserRepositoryDTO;
import com.produtosivone.demo.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService; // MyUserDetailsService

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserRepositoryDTO userRepository;

    @PostMapping("/login")
    public Object login(@RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
            );
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body("Credenciais inválidas");
        }

        // se autenticado
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String accessToken = jwtUtil.generateAccessToken(userDetails.getUsername());

        // criar refresh token persistido
        var refresh = refreshTokenService.createRefreshToken(userDetails.getUsername());

        // devolve ambos tokens
        return ResponseEntity.ok(new AuthResponse(accessToken, refresh.getToken()));
    }

    // Recebe { "refreshToken": "..." } e devolve novo access token
    @PostMapping("/refresh")
    public Object refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body("refreshToken é obrigatório");
        }

        if (!refreshTokenService.isValid(refreshToken)) {
            return ResponseEntity.status(403).body("Refresh token inválido ou expirado");
        }

        String username = refreshTokenService.getUsernameFromToken(refreshToken);

        String newAccessToken = jwtUtil.generateAccessToken(username);

        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }

}
