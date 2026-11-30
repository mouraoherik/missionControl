package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvaliacaoMissaoController.class)
class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService service;

    @Test
    @DisplayName("Retornar 200 OK para uma avaliação bem-sucedida.")
    void deveRetornar200() throws Exception {
        // Arrange
        when(service.avaliar(1L)).thenReturn(new AvaliacaoMissaoResponse(1L,
                true,"Missão pronta para lançamento"));
        // Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}",1L))
                .andDo(print())
                        .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Os campos devem ser válidos.")
    void verificacaoDeCamposValidos() throws Exception {
        // Arrange
        when(service.avaliar(1L)).thenReturn(new AvaliacaoMissaoResponse(1L,
                true,"Missão pronta para lançamento"));
        // Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}",1L))
                .andDo(print())
                .andExpect(status().isOk())
                        .andExpect(jsonPath("$.missaoId").value(1))
                        .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                        .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));
    }

    @Test
    @DisplayName("Retornar 400 Bad Request quando o service lançar IllegalArgumentException")
    void Retornar400BadRequest() throws Exception {
        // Arrange
        when(service.avaliar(0L)).thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));
        // Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}",0L))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Retornar 404 Not Found quando o service lançar NoSuchElementException.")
    void Retornar404NotFound() throws Exception {
        // Arrange
        when(service.avaliar(499L)).thenThrow(new NoSuchElementException("Missão não encontrada"));
        // Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}",499L))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Verificar que avaliar(id) foi chamado exatamente uma vez.")
    void verificaSeAvaliarFoiChamadoUmaVez() throws Exception {
        // Arrange
        when(service.avaliar(1L)).thenReturn(new AvaliacaoMissaoResponse(1L,
                true,"Missão pronta para lançamento"));
        // Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}",1L))
                .andDo(print())
                .andExpect(status().isOk());

        verify(service,times(1)).avaliar(1L);
    }
}

