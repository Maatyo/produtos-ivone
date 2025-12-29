package com.produtosivone.demo.service;

import com.produtosivone.demo.exceptions.ResourceNotFoundException;
import com.produtosivone.demo.model.User;
import com.produtosivone.demo.model.UserDTO;
import com.produtosivone.demo.repository.UserRepositoryDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class UserServiceDTO {

    @Autowired
    private UserRepositoryDTO userRepositoryDTO;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public List<User> listarUsuarios() {
        return userRepositoryDTO.findAll();
    }

    public User criar(UserDTO dto) {

        // Verificação de e-mail duplicado
        if (userRepositoryDTO.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("O email informado já está cadastrado.");
        }

        log.info("Iniciando criação do usuário");
        log.debug("Convertendo o DTO para entidade...");

        // Convertendo DTO para entidade
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setSenha(passwordEncoder.encode(dto.getSenha()));
        user.setRole("USER");

        log.debug("Salvando usuário no banco...");

        // Salvando no banco
        User salvo = userRepositoryDTO.save(user);

        // Log confirmando ID
        log.info("Usuário salvo com ID {}", salvo.getId());

        // Retorno final
        return salvo;
    }

    public User findById (Long id){
        return userRepositoryDTO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

    }




}
