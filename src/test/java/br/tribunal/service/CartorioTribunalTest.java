package br.tribunal.service;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.PerfilTribunal;
import br.tribunal.domain.Veredito;
import br.tribunal.domain.dtos.FlagsEvidencias;
import br.tribunal.domain.dtos.JulgamentoInput;
import br.tribunal.domain.dtos.NotasCriterios;
import br.tribunal.domain.dtos.PoliticaJulgamento;
import br.tribunal.domain.dtos.PropostaMemoria;
import br.tribunal.domain.exception.ContratoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartorioTribunal — Motor Determinístico")
class CartorioTribunalTest {

    private final CartorioTribunal cartorio = CartorioTribunal.padrao();

    private static PropostaMemoria propostaManter() {
        return new PropostaMemoria(AcaoMemoria.MANTER, null, false, null, null, null);
    }

    private static NotasCriterios notasIguais(String valor) {
        var nota = new BigDecimal(valor);
        return new NotasCriterios(nota, nota, nota, nota);
    }

    private static FlagsEvidencias flagsSemTravaComEvidencia() {
        return new FlagsEvidencias(false, false, true);
    }

    @Nested
    @DisplayName("Validações de Entrada e Construtor")
    class ValidacoesTests {

        @Test
        @DisplayName("Deve rejeitar GateKeeperMemoria nulo no construtor")
        void deveRejeitarGateKeeperNulo() {
            assertThrows(ContratoInvalidoException.class, () -> new CartorioTribunal(null));
        }

        @Test
        @DisplayName("Deve rejeitar JulgamentoInput nulo em julgar")
        void deveRejeitarInputNulo() {
            assertThrows(ContratoInvalidoException.class, () -> cartorio.julgar(null));
        }
    }

    @Nested
    @DisplayName("Fórmula Ponderada (BigDecimal 0.30 / 0.30 / 0.20 / 0.20)")
    class FormulaPonderadaTests {

        @Test
        @DisplayName("Deve calcular score ponderado exato com pesos assimétricos")
        void deveCalcularScoreComPesosAssimetricos() {
            // (10 * 0.30) + (8 * 0.30) + (6 * 0.20) + (4 * 0.20) = 3.00 + 2.40 + 1.20 + 0.80 = 7.40
            var notas = new NotasCriterios(
                    new BigDecimal("10"),
                    new BigDecimal("8"),
                    new BigDecimal("6"),
                    new BigDecimal("4")
            );
            var input = new JulgamentoInput(notas, flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("7.40"), output.scoreFinal());
            assertEquals(Veredito.APROVADO_COM_CONDICOES, output.veredito());
            assertFalse(output.vetoAplicado());
        }

        @Test
        @DisplayName("Deve aplicar arredondamento HALF_UP em 2 casas decimais")
        void deveAplicarArredondamentoHalfUp() {
            // (7.55 * 0.30) + (7.55 * 0.30) + (7.45 * 0.20) + (7.45 * 0.20) = 2.265 + 2.265 + 1.490 + 1.490 = 7.510 -> 7.51
            var notas = new NotasCriterios(
                    new BigDecimal("7.55"),
                    new BigDecimal("7.55"),
                    new BigDecimal("7.45"),
                    new BigDecimal("7.45")
            );
            var input = new JulgamentoInput(notas, flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("7.51"), output.scoreFinal());
            assertEquals(Veredito.APROVADO, output.veredito());
        }
    }

    @Nested
    @DisplayName("Tabela de Corte e Fronteiras")
    class TabelaCorteTests {

        @Test
        @DisplayName("Score 4.99 deve retornar REPROVADO")
        void score499DeveReprovar() {
            var input = new JulgamentoInput(notasIguais("4.99"), flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("4.99"), output.scoreFinal());
            assertEquals(Veredito.REPROVADO, output.veredito());
        }

        @Test
        @DisplayName("Score 5.00 deve retornar APROVADO_COM_CONDICOES")
        void score500DeveAprovarComCondicoes() {
            var input = new JulgamentoInput(notasIguais("5.00"), flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("5.00"), output.scoreFinal());
            assertEquals(Veredito.APROVADO_COM_CONDICOES, output.veredito());
        }

        @Test
        @DisplayName("Score 7.49 deve retornar APROVADO_COM_CONDICOES")
        void score749DeveAprovarComCondicoes() {
            var input = new JulgamentoInput(notasIguais("7.49"), flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("7.49"), output.scoreFinal());
            assertEquals(Veredito.APROVADO_COM_CONDICOES, output.veredito());
        }

        @Test
        @DisplayName("Score 7.50 deve retornar APROVADO")
        void score750DeveAprovar() {
            var input = new JulgamentoInput(notasIguais("7.50"), flagsSemTravaComEvidencia(), propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("7.50"), output.scoreFinal());
            assertEquals(Veredito.APROVADO, output.veredito());
            assertFalse(output.vetoAplicado());
        }

        @Test
        @DisplayName("Sem evidência forte deve retornar ADIAR_POC mesmo com nota máxima")
        void semEvidenciaForteDeveAdiarPoc() {
            var flags = new FlagsEvidencias(false, false, false);
            var input = new JulgamentoInput(notasIguais("10.0"), flags, propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("10.00"), output.scoreFinal());
            assertEquals(Veredito.ADIAR_POC, output.veredito());
            assertFalse(output.vetoAplicado());
        }
    }

    @Nested
    @DisplayName("Regra de Veto RAG vs. Context7")
    class VetoRagContext7Tests {

        @Test
        @DisplayName("Trava de ambiente ativa sem correção no Context7 deve vetar APROVADO")
        void travaAtivaSemCorrecaoDeveVetarAprovado() {
            var flags = new FlagsEvidencias(true, false, true);
            var input = new JulgamentoInput(notasIguais("9.0"), flags, propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("9.00"), output.scoreFinal());
            assertEquals(Veredito.APROVADO_COM_CONDICOES, output.veredito());
            assertTrue(output.vetoAplicado());
        }

        @Test
        @DisplayName("Trava de ambiente corrigida no Context7 deve permitir APROVADO sem veto")
        void travaCorrigidaNoContext7DevePermitirAprovado() {
            var flags = new FlagsEvidencias(true, true, true);
            var input = new JulgamentoInput(notasIguais("9.0"), flags, propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(Veredito.APROVADO, output.veredito());
            assertFalse(output.vetoAplicado());
        }

        @Test
        @DisplayName("Trava de ambiente ativa com score reprovado deve manter REPROVADO sem aplicar veto de rebaixamento")
        void travaAtivaComReprovadoMantemReprovado() {
            var flags = new FlagsEvidencias(true, false, true);
            var input = new JulgamentoInput(notasIguais("3.0"), flags, propostaManter());

            var output = cartorio.julgar(input);

            assertEquals(Veredito.REPROVADO, output.veredito());
            assertFalse(output.vetoAplicado());
        }
    }

    @Nested
    @DisplayName("Integração com GateKeeperMemoria")
    class IntegracaoGateKeeperTests {

        @Test
        @DisplayName("Bloqueio de memória não deve derrubar nem alterar o veredito técnico")
        void bloqueioDeMemoriaPreservaVeredito() {
            var propostaVivenciada = new PropostaMemoria(
                    AcaoMemoria.SUBSTITUIR,
                    "tribunal/ADR-001",
                    true,
                    "decisao_adr",
                    "Substituir ADR",
                    "Conteudo completo"
            );
            var input = new JulgamentoInput(notasIguais("8.5"), flagsSemTravaComEvidencia(), propostaVivenciada);

            var output = cartorio.julgar(input);

            assertEquals(new BigDecimal("8.50"), output.scoreFinal());
            assertEquals(Veredito.APROVADO, output.veredito());
            assertEquals(AcaoMemoria.MANTER, output.acaoMemoriaAutorizada());
            assertTrue(output.memoriaBloqueada());
            assertNotNull(output.motivoBloqueioMemoria());
        }
    }

    @Nested
    @DisplayName("Strategy — PerfilTribunal e PoliticaJulgamento")
    class PerfilStrategyTests {

        @Test
        @DisplayName("Perfil RIGOROSO deve exigir corte 8.00 para APROVADO e reprovar nota 5.50")
        void perfilRigorosoDeveAplicarReguaMaisAlta() {
            var cartorioRigoroso = CartorioTribunal.comPerfil(PerfilTribunal.RIGOROSO);

            var output78 = cartorioRigoroso.julgar(new JulgamentoInput(notasIguais("7.80"), flagsSemTravaComEvidencia(), propostaManter()));
            var output55 = cartorioRigoroso.julgar(new JulgamentoInput(notasIguais("5.50"), flagsSemTravaComEvidencia(), propostaManter()));

            assertEquals(Veredito.APROVADO_COM_CONDICOES, output78.veredito());
            assertEquals(Veredito.REPROVADO, output55.veredito());
        }

        @Test
        @DisplayName("Perfil MVP deve aprovar nota 7.00 com corte reduzido")
        void perfilMvpDeveAprovarNota700() {
            var cartorioMvp = CartorioTribunal.comPerfil(PerfilTribunal.MVP);

            var output = cartorioMvp.julgar(new JulgamentoInput(notasIguais("7.00"), flagsSemTravaComEvidencia(), propostaManter()));

            assertEquals(Veredito.APROVADO, output.veredito());
        }

        @Test
        @DisplayName("PoliticaJulgamento deve rejeitar soma de pesos diferente de 1.00 ou cortes invertidos")
        void deveRejeitarPoliticaInvalida() {
            assertThrows(ContratoInvalidoException.class, () -> new PoliticaJulgamento(
                    new BigDecimal("0.50"), new BigDecimal("0.30"), new BigDecimal("0.20"), new BigDecimal("0.20"),
                    new BigDecimal("7.50"), new BigDecimal("5.00")
            ));
            assertThrows(ContratoInvalidoException.class, () -> new PoliticaJulgamento(
                    new BigDecimal("0.30"), new BigDecimal("0.30"), new BigDecimal("0.20"), new BigDecimal("0.20"),
                    new BigDecimal("5.00"), new BigDecimal("7.50")
            ));
        }
    }
}
