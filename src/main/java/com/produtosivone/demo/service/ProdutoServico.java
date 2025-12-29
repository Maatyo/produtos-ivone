package com.produtosivone.demo.service;

import com.produtosivone.demo.model.Produtos;
import com.produtosivone.demo.repository.ProdutosRepository;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
public class ProdutoServico {

    private final ProdutosRepository produtosRepository ;

    public ProdutoServico(ProdutosRepository produtosRepository) {
        this.produtosRepository = produtosRepository;
    }

    //listar
     public List<Produtos> getAll(){return  produtosRepository.findAll();}

    //criar
    public Produtos save(Produtos produtos) { return produtosRepository.save(produtos);}


    //deletar
    public void delete(Long id){produtosRepository.deleteById(id);}

    //Buscar pelo ( id )
    public Optional<Produtos> getById(Long id) {
        return produtosRepository.findById(id);
    }

    public Produtos buscarPorIdOuErro(Long id) {
        return produtosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public void deletarPorId(Long id) {
        Produtos produto = produtosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        produtosRepository.delete(produto);
    }



}
