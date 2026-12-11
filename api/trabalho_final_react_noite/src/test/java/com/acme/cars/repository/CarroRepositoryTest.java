package com.acme.cars.repository;

import com.acme.cars.model.Carro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testa a camada de repositório no banco H2 em memória.
 * O @DataJpaTest prepara só a parte do JPA, sem controllers e sem services.
 */
@DataJpaTest
class CarroRepositoryTest {

    @Autowired
    private CarroRepository repository;

    @Test
    void deveSalvarUmCarro() {
        // Arrange
        Carro carro = Carro.builder().modelo("Civic").fabricante("Honda")
                .ano(2023).cor("Preto").cavalosDePotencia(155).pais("Japao").build();

        // Act
        Carro carroSalvo = repository.save(carro);

        // Assert
        assertNotNull(carroSalvo.getId());
        assertEquals("Civic", carroSalvo.getModelo());
        assertEquals(2023, carroSalvo.getAno());
    }

    @Test
    void deveBuscarUmCarroPorId() {
        // Arrange: salva antes, para o teste funcionar mesmo se rodar sozinho
        Carro carro = Carro.builder().modelo("Civic").fabricante("Honda")
                .ano(2023).cor("Preto").cavalosDePotencia(155).pais("Japao").build();
        Carro carroSalvo = repository.save(carro);

        // Act
        Optional<Carro> encontrado = repository.findById(carroSalvo.getId());

        // Assert
        assertTrue(encontrado.isPresent());
        assertEquals("Civic", encontrado.get().getModelo());
    }
}
