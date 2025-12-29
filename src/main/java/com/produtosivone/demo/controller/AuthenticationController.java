package com.produtosivone.demo.controller;

import com.produtosivone.demo.model.RefreshToken;
import com.produtosivone.demo.model.User;
import com.produtosivone.demo.security.JwtUtil;
import com.produtosivone.demo.security.LoginRequest;
import com.produtosivone.demo.security.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MyUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> createAuthToken(@RequestBody LoginRequest request) {

        // 1) Autentica email + senha
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getSenha()
                )
        );

        // 2) Carrega o usuário do banco
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

        // 3) Cria o token (ACCESS TOKEN)
        final String token = jwtUtil.generateAccessToken(userDetails.getUsername());

        // 4) Retorna o token
        return ResponseEntity.ok(token);
    }

}