package com.produtosivone.demo.controller;

import com.produtosivone.demo.model.Produtos;
import com.produtosivone.demo.service.ProdutoServico;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/produtos")
public class ProdutosController {
     private final ProdutoServico produtoServico;

    public ProdutosController(ProdutoServico produtoServico) {
        this.produtoServico = produtoServico;
    }git
    @GetMapping
    public List<Produtos> getAll(){return produtoServico.getAll();}

    @PostMapping
    public  Produtos create(@RequestBody Produtos produtos){ return produtoServico.save(produtos); }

    @DeleteMapping ("/{id}")
    public void  delete (@PathVariable Long id) { produtoServico.delete(id);}

    @GetMapping("/{id}")
    public ResponseEntity<Produtos> getById(@PathVariable Long id) {
        return produtoServico.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produtos> update(@PathVariable Long id, @RequestBody Produtos produto) {
        return produtoServico.getById(id)
                .map(p -> {
                    p.setNome(produto.getNome());
                    p.setQuantidade(produto.getQuantidade());
                    p.setCategoria(produto.getCategoria());
                    return ResponseEntity.ok(produtoServico.save(p));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}




