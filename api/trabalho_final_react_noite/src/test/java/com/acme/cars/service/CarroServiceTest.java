package com.acme.cars.service;

import com.acme.cars.exception.RecursoNaoEncontradoException;
import com.acme.cars.model.Carro;
import com.acme.cars.repository.CarroRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testa as regras do CarroService sem acessar o banco.
 * O repositório já foi testado no CarroRepositoryTest, então aqui ele é simulado (mock).
 */
@ExtendWith(MockitoExtension.class)
class CarroServiceTest {

    @Mock
    private CarroRepository repository;

    @Mock
    private EntityManager entityManager; // dependência do CarroService usada só na busca por filtros

    @InjectMocks
    private CarroService service;

    private Carro novoGolf() {
        return Carro.builder().id(1L).modelo("Golf").fabricante("Volkswagen")
                .ano(2020).cor("Preto").cavalosDePotencia(150).pais("Alemanha").build();
    }

    @Test
    void deveSalvarUmCarro() {
        // Arrange
        Carro carro = novoGolf();
        when(repository.save(carro)).thenReturn(carro);

        // Act
        Carro carroSalvo = service.salvar(carro);

        // Assert
        assertNotNull(carroSalvo);
        assertEquals("Golf", carroSalvo.getModelo());
        verify(repository).save(carro);
    }

    @Test
    void deveListarOsCarrosPaginados() {
        // Arrange
        Carro golf = novoGolf();
        Carro polo = Carro.builder().id(2L).modelo("Polo").build();
        when(repository.findAll(org.springframework.data.domain.PageRequest.of(0, 10)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(golf, polo)));

        // Act
        List<Carro> carros = service.getAllPaginado(0, 10);

        // Assert
        assertEquals(2, carros.size());
        assertEquals("Golf", carros.get(0).getModelo());
        assertEquals("Polo", carros.get(1).getModelo());
    }

    @Test
    void deveBuscarUmCarroPorId() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(novoGolf()));

        // Act
        Carro carro = service.buscarPorId(1L);

        // Assert
        assertEquals("Golf", carro.getModelo());
        verify(repository).findById(1L);
    }

    @Test
    void deveLancarExcecaoQuandoOCarroNaoExiste() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarUmCarroUsandoOIdDaUrl() {
        // Arrange: o carro chega sem id no corpo da requisição
        Carro carroAtualizado = Carro.builder().modelo("Golf GTI").ano(2024).build();
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(carroAtualizado)).thenReturn(carroAtualizado);

        // Act
        Carro resultado = service.atualizar(1L, carroAtualizado);

        // Assert: o service coloca o id da URL no carro antes de salvar
        assertEquals(1L, resultado.getId());
        assertEquals("Golf GTI", resultado.getModelo());
        verify(repository).save(carroAtualizado);
    }

    @Test
    void deveExcluirUmCarro() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(novoGolf()));

        // Act
        service.deletar(1L);

        // Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void naoDeveExcluirUmCarroQueNaoExiste() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
        verify(repository, never()).deleteById(99L);
    }
}
