package com.acme.cars.controller;

import com.acme.cars.exception.RecursoNaoEncontradoException;
import com.acme.cars.model.Carro;
import com.acme.cars.service.CarroService;
import com.acme.cars.service.CsvService;
import com.acme.cars.service.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testa as rotas do CarroController: método HTTP, status de resposta e corpo JSON.
 * O CarroService já foi testado no CarroServiceTest, então aqui ele é simulado (@MockitoBean).
 * addFilters = false desliga o filtro do JWT, porque este teste é só das rotas, não da segurança.
 */
@WebMvcTest(CarroController.class)
@AutoConfigureMockMvc(addFilters = false)
class CarroControllerTest {

    @Autowired
    private MockMvc mockMvc; // simula as requisições HTTP

    @MockitoBean
    private CarroService carroService;

    @MockitoBean
    private CsvService csvService; // dependência do controller usada só na exportação

    @MockitoBean
    private TokenService tokenService; // dependência do JwtFilter, que o Spring cria mesmo desligado

    @Test
    void deveCadastrarUmCarro() throws Exception {
        // Arrange
        Carro carroSalvo = Carro.builder().id(1L).modelo("Golf").fabricante("Volkswagen")
                .ano(2020).cor("Preto").cavalosDePotencia(150).pais("Alemanha").build();
        when(carroService.salvar(any(Carro.class))).thenReturn(carroSalvo);

        // Act + Assert
        mockMvc.perform(post("/api/carros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"modelo":"Golf","fabricante":"Volkswagen","ano":2020,
                                 "cor":"Preto","cavalosDePotencia":150,"pais":"Alemanha"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.modelo").value("Golf"));

        verify(carroService).salvar(any(Carro.class));
    }

    @Test
    void deveListarOsCarrosComOTotalNoHeader() throws Exception {
        // Arrange
        Carro golf = Carro.builder().id(1L).modelo("Golf").build();
        when(carroService.getAllPaginado(0, 10)).thenReturn(List.of(golf));
        when(carroService.count()).thenReturn(86L);

        // Act + Assert
        mockMvc.perform(get("/api/carros").header("page", "0").header("size", "10"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "86"))
                .andExpect(jsonPath("$[0].modelo").value("Golf"));
    }

    @Test
    void deveDevolver404QuandoOCarroNaoExiste() throws Exception {
        // Arrange
        when(carroService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Carro não encontrado com id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/carros/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirUmCarro() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/carros/1"))
                .andExpect(status().isNoContent());

        verify(carroService).deletar(1L);
    }
}
