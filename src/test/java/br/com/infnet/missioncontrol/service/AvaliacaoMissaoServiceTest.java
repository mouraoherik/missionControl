package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Mock
    private MissaoService missaoService;


    @Test
    @DisplayName("Deve retornar true para uma missão válida")
    void deveAutorizarLancamento() {
        // Arrange
        when(missaoService.buscarPeloId(1L)).thenReturn(new Missao(1L, "Aurora Lunar", "Lua", 2028,
                StatusMissao.PLANEJADA, new ArrayList<>(List.of("Lia", "Mateus")),"teste@teste.com"));
        // Act
        boolean resultado = avaliacaoMissaoService.avaliar(1L).prontaParaLancamento();
        // Assert
        assertTrue(resultado);
    }


    @Test
    @DisplayName("Deve retornar false quando StatusMissao for diferente de PLANEJADA")
    void deveRetornarFalseStatusNaoPlanejado() {
        // Arrange
        when(missaoService.buscarPeloId(1L)).thenReturn(new Missao(1L, "Aurora Lunar", "Lua", 2028,
                StatusMissao.EM_ANDAMENTO, new ArrayList<>(List.of("Lia", "Mateus")),"teste@teste.com"));
        // Act
        boolean resultado = avaliacaoMissaoService.avaliar(1L).prontaParaLancamento();
        // Assert
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Deve retornar false quando a lista de tripulantes estiver vazia")
    void deveRetornarFalseListaTripulantesVazia() {
        // Arrange
        when(missaoService.buscarPeloId(1L)).thenReturn(new Missao(1L, "Aurora Lunar", "Lua", 2028,
                StatusMissao.PLANEJADA, new ArrayList<>(List.of()),"teste@teste.com"));
        // Act
        boolean resultado = avaliacaoMissaoService.avaliar(1L).prontaParaLancamento();
        // Assert
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Deve retornar false quando o lançamento estiver no passado.")
    void deveRetornarFalseLancamentoNoPassado() {
        // Arrange
        when(missaoService.buscarPeloId(1L)).thenReturn(new Missao(1L, "Aurora Lunar", "Lua", 2025,
                StatusMissao.PLANEJADA, new ArrayList<>(List.of("Lia", "Mateus")),"teste@teste.com"));
        // Act
        boolean resultado = avaliacaoMissaoService.avaliar(1L).prontaParaLancamento();
        // Assert
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Lançar IllegalArgumentException para ID zero ou negativo.")
    void devePropagarErroQuandoIdForZeroOuNegativo() {
        //Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(0L));


    }

    @Test
    @DisplayName("Lançar NoSuchElementException quando o mock retornar null.")
    void devePropagarErroQuandoMissaoForNull() {
        // Arrange

        assertThrows(NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(599L));
    }

    @Test
    @DisplayName("Verificar que buscarPeloId(id) foi chamado exatamente uma vez em uma avaliação válida.")
    void chamaBuscarPeloIdSomenteUmaVez() {
        // Arrange
        when(missaoService.buscarPeloId(1L)).thenReturn(new Missao(1L, "Aurora Lunar", "Lua", 2028,
                StatusMissao.PLANEJADA, new ArrayList<>(List.of("Lia", "Mateus")),"teste@teste.com"));
        // Act
        boolean resultado = avaliacaoMissaoService.avaliar(1L).prontaParaLancamento();
        verify(missaoService,times(1)).buscarPeloId(1L);
        // Assert
        assertTrue(resultado);
    }

    @Test
    @DisplayName("Verificar que buscarPeloId(...) não foi chamado quando o ID for inválido.")
    void naoChamaBuscarPeloId() {
        //Arrange, Act e Assert
        assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(0L));
        verify(missaoService,times(0)).buscarPeloId(0L);


    }
}