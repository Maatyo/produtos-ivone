package com.produtosivone.demo.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String mensage){
        super(mensage);
    }


}
