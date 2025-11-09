package com.produtosivone.demo.repository;

import com.produtosivone.demo.model.Produtos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutosRepository extends JpaRepository<Produtos, Long> {
}
