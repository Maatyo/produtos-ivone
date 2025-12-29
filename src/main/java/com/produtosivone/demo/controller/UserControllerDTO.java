package com.produtosivone.demo.controller;

import com.produtosivone.demo.model.User;
import com.produtosivone.demo.model.UserDTO;
import com.produtosivone.demo.service.UserServiceDTO;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/users")
public class UserControllerDTO {

    @Autowired
    private UserServiceDTO userServiceDTO;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public List<User> listarUsuarios() {
        return userServiceDTO.listarUsuarios();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> findById(@PathVariable Long id){
        User user = userServiceDTO.findById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/publico")
    public String publico() {
        return "Rota pública";
    }

    @GetMapping("/privado")
    public String privado() {
        return "Rota privada. Necessário login.";
    }


    @PostMapping
    public ResponseEntity<?> criarUsuario(@RequestBody @Valid UserDTO dto) {

        log.info("Requisição recebida para criar o usuário");
        log.debug("Corpo da requisição: {}", dto);

        try {
            User userCriado = userServiceDTO.criar(dto);
            return ResponseEntity.status(201).body(userCriado);

        } catch (Exception e) {
            log.error("Erro ao processar criação do usuário", e);
            return ResponseEntity.badRequest().body("Erro ao criar usuário: " + e.getMessage());
        }
    }
}

