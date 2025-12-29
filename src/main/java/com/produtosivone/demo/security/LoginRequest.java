package com.produtosivone.demo.security;

import lombok.Data;

@Data
public class LoginRequest {
  private String email;
  private String senha;

}
