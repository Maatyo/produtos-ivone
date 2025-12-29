package com.produtosivone.demo;

import com.produtosivone.demo.model.Produtos;
import com.produtosivone.demo.repository.ProdutosRepository;
import com.produtosivone.demo.service.ProdutoServico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProdutoServiceTest {

    @Mock
    private ProdutosRepository produtosRepository;

    @InjectMocks
    private ProdutoServico produtoServico;

    private Produtos produto;
    
    
    @BeforeEach
    void setup(){
     produto = new Produtos();
     produto.setId(1L);
     produto.setNome("Maçã");
     produto.setQuantidade(10);
     produto.setCategoria("Fruta");
    }


    @Test
    void deveSalvarProduto() {

        // GIVEN
        when(produtosRepository.save(produto)).thenReturn(produto);

        // WHEN
        Produtos resultado = produtoServico.save(produto);

        // THEN
        assertNotNull(resultado);
        assertEquals("Maçã", resultado.getNome());
        verify(produtosRepository).save(produto);
    }

    @Test
    void deveBuscarPorIdQuandoExistir(){

        when(produtosRepository.findById(1L))
                .thenReturn(Optional.of(produto));

                Optional<Produtos> resultado = produtoServico.getById(1l);

        assertTrue(resultado.isPresent());
        assertEquals("Maçã",resultado.get().getNome());
        verify(produtosRepository).findById(1L);

    }


    @Test
    void deveRetornarOptionalVazioQuandoProdutoNaoExistir(){

        when(produtosRepository.findById(1L))
                .thenReturn(Optional.empty());

        Optional<Produtos> resultado = produtoServico.getById(1L);

        assertTrue(resultado.isEmpty());
        verify(produtosRepository).findById(1L);

    }

    @Test
    void deveDeletarProdutoPorId(){

        produtoServico.delete(1L);

        verify(produtosRepository).deleteById(1L);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExistir(){

        when(produtosRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                ()-> produtoServico.buscarPorIdOuErro(99L)
        );

        assertEquals("Produto não encontrado", exception.getMessage());
        verify(produtosRepository).findById(99L);
    }


    @Test
    void deveDeletarProdutoQnadoExistir(){


        when(produtosRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        produtoServico.deletarPorId(1l);


        verify(produtosRepository, times(1)).findById(1l);
        verify(produtosRepository, times(1)).delete(produto);
    }

    @Test
    void deveLancarExcecaoAoDeletarProdutoInexistente(){

        when(produtosRepository.findById(99L))
                .thenReturn(Optional.empty());


        RuntimeException exception = assertThrows(
                RuntimeException.class,
                ()-> produtoServico.deletarPorId(99L)
        );

        assertEquals("Produto não encontrado", exception.getMessage());
        verify(produtosRepository, times(1)).findById(99L);
        verify(produtosRepository, never()).delete(any());
    }

}


