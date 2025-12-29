package com.produtosivone.demo.mapper;

import com.produtosivone.demo.model.User;
import com.produtosivone.demo.model.UserDTO;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setSenha(dto.getSenha());
        return user;
    }
}