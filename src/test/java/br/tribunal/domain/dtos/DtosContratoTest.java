package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Contratos de Entrada (DTOs de Domínio)")
class DtosContratoTest {

    private static NotasCriterios notasValidas() {
        return new NotasCriterios(
                new BigDecimal("8.0"),
                new BigDecimal("7.5"),
                new BigDecimal("6.0"),
                new BigDecimal("9.0")
        );
    }

    private static FlagsEvidencias flagsValidas() {
        return new FlagsEvidencias(false, false, true);
    }

    private static PropostaMemoria propostaValida() {
        return new PropostaMemoria(
                AcaoMemoria.SUBSTITUIR,
                "tribunal/ADR-001",
                true,
                "decisao_adr",
                "Atualizacao de contrato",
                "Contexto -> Decisao -> Solucao -> Prevencao"
        );
    }

    @Nested
    @DisplayName("NotasCriterios")
    class NotasCriteriosTests {

        @Test
        @DisplayName("Deve aceitar notas válidas nas fronteiras 0 e 10")
        void deveAceitarNotasNasFronteiras() {
            var notas = new NotasCriterios(
                    new BigDecimal("0"),
                    new BigDecimal("10"),
                    new BigDecimal("5.00"),
                    new BigDecimal("7.50")
            );

            assertEquals(new BigDecimal("0"), notas.escopo());
            assertEquals(new BigDecimal("10"), notas.risco());
            assertEquals(new BigDecimal("5.00"), notas.custo());
            assertEquals(new BigDecimal("7.50"), notas.maturidade());
        }

        @ParameterizedTest
        @ValueSource(strings = {"-0.01", "-1", "10.01", "11"})
        @DisplayName("Deve rejeitar escopo fora do intervalo [0, 10]")
        void deveRejeitarEscopoForaDaFaixa(String valorInvalido) {
            var nota = new BigDecimal(valorInvalido);

            assertThrows(IllegalArgumentException.class, () ->
                    new NotasCriterios(nota, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN));
        }

        @Test
        @DisplayName("Deve rejeitar quando qualquer uma das notas for nula")
        void deveRejeitarQualquerNotaNula() {
            assertThrows(IllegalArgumentException.class, () ->
                    new NotasCriterios(null, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
            assertThrows(IllegalArgumentException.class, () ->
                    new NotasCriterios(BigDecimal.ONE, null, BigDecimal.ONE, BigDecimal.ONE));
            assertThrows(IllegalArgumentException.class, () ->
                    new NotasCriterios(BigDecimal.ONE, BigDecimal.ONE, null, BigDecimal.ONE));
            assertThrows(IllegalArgumentException.class, () ->
                    new NotasCriterios(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, null));
        }
    }

    @Nested
    @DisplayName("FlagsEvidencias")
    class FlagsEvidenciasTests {

        @Test
        @DisplayName("Deve armazenar corretamente os estados booleanos primitivos das evidências")
        void deveArmazenarFlags() {
            var flags = new FlagsEvidencias(true, false, true);

            assertTrue(flags.ambienteAtivo());
            assertFalse(flags.documentacaoAtiva());
            assertTrue(flags.evidenciaForte());
        }
    }

    @Nested
    @DisplayName("PropostaMemoria")
    class PropostaMemoriaTests {

        @Test
        @DisplayName("Deve aceitar MANTER mesmo com campos descritivos nulos")
        void deveAceitarManterComCamposNulos() {
            var proposta = new PropostaMemoria(AcaoMemoria.MANTER, null, false, null, null, null);

            assertEquals(AcaoMemoria.MANTER, proposta.acaoMemoria());
            assertNull(proposta.referencia());
            assertNull(proposta.conteudo());
        }

        @Test
        @DisplayName("Deve criar PropostaMemoria válida quando ação exige persistência")
        void deveCriarPropostaValida() {
            var proposta = propostaValida();

            assertEquals(AcaoMemoria.SUBSTITUIR, proposta.acaoMemoria());
            assertEquals("tribunal/ADR-001", proposta.referencia());
            assertTrue(proposta.statusVivenciados());
            assertEquals("decisao_adr", proposta.categoria());
            assertEquals("Atualizacao de contrato", proposta.titulo());
            assertEquals("Contexto -> Decisao -> Solucao -> Prevencao", proposta.conteudo());
        }

        @Test
        @DisplayName("Deve rejeitar ação nula ou campos obrigatórios vazios quando ação não é MANTER")
        void deveRejeitarCamposNulosOuEmBranco() {
            assertThrows(IllegalArgumentException.class, () ->
                    new PropostaMemoria(null, "ref", true, "cat", "tit", "cont"));
            assertThrows(IllegalArgumentException.class, () ->
                    new PropostaMemoria(AcaoMemoria.SUBSTITUIR, "   ", true, "cat", "tit", "cont"));
            assertThrows(IllegalArgumentException.class, () ->
                    new PropostaMemoria(AcaoMemoria.SUBSTITUIR, "ref", true, "", "tit", "cont"));
            assertThrows(IllegalArgumentException.class, () ->
                    new PropostaMemoria(AcaoMemoria.SUBSTITUIR, "ref", true, "cat", null, "cont"));
            assertThrows(IllegalArgumentException.class, () ->
                    new PropostaMemoria(AcaoMemoria.REGISTRAR_NOVO, "ref", false, "cat", "tit", "   "));
        }
    }

    @Nested
    @DisplayName("JulgamentoInput")
    class JulgamentoInputTests {

        @Test
        @DisplayName("Deve criar JulgamentoInput válido agregando os 3 blocos")
        void deveCriarJulgamentoValido() {
            var input = new JulgamentoInput(notasValidas(), flagsValidas(), propostaValida());

            assertNotNull(input.notasCriterios());
            assertNotNull(input.flagsEvidencias());
            assertNotNull(input.propostaMemoria());
        }

        @Test
        @DisplayName("Deve rejeitar quando qualquer bloco principal for nulo")
        void deveRejeitarBlocosNulos() {
            assertThrows(IllegalArgumentException.class, () ->
                    new JulgamentoInput(null, flagsValidas(), propostaValida()));
            assertThrows(IllegalArgumentException.class, () ->
                    new JulgamentoInput(notasValidas(), null, propostaValida()));
            assertThrows(IllegalArgumentException.class, () ->
                    new JulgamentoInput(notasValidas(), flagsValidas(), null));
        }
    }
}
