package com.produtosivone.demo.service;

import com.produtosivone.demo.model.RefreshToken;
import com.produtosivone.demo.model.User;
import com.produtosivone.demo.repository.RefreshTokenRepository;
import com.produtosivone.demo.repository.UserRepositoryDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshRepo;
    private final UserRepositoryDTO userRepo;

    @Value("${app.jwt.refreshExpirationSec:604800}") // 7 dias
    private Long refreshTokenDurationSec;

    public RefreshTokenService(RefreshTokenRepository refreshRepo, UserRepositoryDTO userRepo) {
        this.refreshRepo = refreshRepo;
        this.userRepo = userRepo;
    }

    // Criar refresh token associado a um usuário
    public RefreshToken createRefreshToken(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        RefreshToken refresh = new RefreshToken();
        refresh.setUser(user);
        refresh.setToken(UUID.randomUUID().toString());
        refresh.setExpiryDate(Instant.now().plusSeconds(refreshTokenDurationSec));
        refresh.setRevoked(false);

        return refreshRepo.save(refresh);
    }

    // Buscar token
    public Optional<RefreshToken> findByToken(String token) {
        return refreshRepo.findByToken(token);
    }

    // Validar expiração
    public boolean isValid(String token) {
        Optional<RefreshToken> rt = refreshRepo.findByToken(token);

        if (rt.isEmpty()) return false;
        RefreshToken refresh = rt.get();

        if (refresh.isRevoked()) return false;

        if (refresh.getExpiryDate().isBefore(Instant.now())) {
            refreshRepo.delete(refresh);
            return false;
        }

        return true;
    }

    // Obter username do token
    public String getUsernameFromToken(String token) {
        RefreshToken refresh = refreshRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token não encontrado"));

        return refresh.getUser().getEmail(); // ← agora funciona
    }

    // Deletar tokens por usuário
    public void deleteByUser(User user) {
        refreshRepo.deleteByUser(user);
    }
}
