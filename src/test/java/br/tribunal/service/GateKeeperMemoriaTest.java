package br.tribunal.service;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.dtos.DecisaoMemoria;
import br.tribunal.domain.dtos.PropostaMemoria;
import br.tribunal.domain.exception.ContratoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GateKeeperMemoria e DecisaoMemoria")
class GateKeeperMemoriaTest {

    private final GateKeeperMemoria gatekeeper = new GateKeeperMemoria();

    @Nested
    @DisplayName("DecisaoMemoria (Factories e Invariantes)")
    class DecisaoMemoriaTests {

        @Test
        @DisplayName("autorizar deve criar decisão não bloqueada sem motivo")
        void autorizarDeveCriarDecisaoNaoBloqueada() {
            var decisao = DecisaoMemoria.autorizar(AcaoMemoria.REGISTRAR_NOVO);

            assertEquals(AcaoMemoria.REGISTRAR_NOVO, decisao.acaoMemoriaAutorizada());
            assertFalse(decisao.bloqueada());
            assertNull(decisao.motivoBloqueioMemoria());
        }

        @Test
        @DisplayName("bloquear deve rebaixar para MANTER com motivo obrigatório")
        void bloquearDeveRebaixarParaManterComMotivo() {
            var decisao = DecisaoMemoria.bloquear("Schema incompleto");

            assertEquals(AcaoMemoria.MANTER, decisao.acaoMemoriaAutorizada());
            assertTrue(decisao.bloqueada());
            assertEquals("Schema incompleto", decisao.motivoBloqueioMemoria());
        }

        @Test
        @DisplayName("Deve rejeitar bloqueio com motivo nulo ou em branco")
        void deveRejeitarBloqueioSemMotivo() {
            assertThrows(ContratoInvalidoException.class, () -> DecisaoMemoria.bloquear(null));
            assertThrows(ContratoInvalidoException.class, () -> DecisaoMemoria.bloquear("   "));
        }

        @Test
        @DisplayName("Deve rejeitar ação autorizada nula")
        void deveRejeitarAcaoNula() {
            assertThrows(ContratoInvalidoException.class, () -> DecisaoMemoria.autorizar(null));
        }
    }

    @Nested
    @DisplayName("GateKeeperMemoria.avaliar")
    class AvaliarTests {

        @Test
        @DisplayName("Deve lançar exceção quando proposta for nula")
        void deveRejeitarPropostaNula() {
            assertThrows(ContratoInvalidoException.class, () -> gatekeeper.avaliar(null));
        }

        @Test
        @DisplayName("Deve autorizar MANTER mesmo sem metadados preenchidos")
        void deveAutorizarManterSemMetadados() {
            var proposta = new PropostaMemoria(AcaoMemoria.MANTER, null, false, null, null, null);

            var decisao = gatekeeper.avaliar(proposta);

            assertEquals(AcaoMemoria.MANTER, decisao.acaoMemoriaAutorizada());
            assertFalse(decisao.bloqueada());
            assertNull(decisao.motivoBloqueioMemoria());
        }

        @Test
        @DisplayName("Deve autorizar REGISTRAR_NOVO quando schema mínimo está completo")
        void deveAutorizarRegistrarNovoValido() {
            var proposta = new PropostaMemoria(
                    AcaoMemoria.REGISTRAR_NOVO,
                    null,
                    false,
                    "decisao_adr",
                    "Nova ADR",
                    "Contexto -> Decisão -> Solução -> Prevenção"
            );

            var decisao = gatekeeper.avaliar(proposta);

            assertEquals(AcaoMemoria.REGISTRAR_NOVO, decisao.acaoMemoriaAutorizada());
            assertFalse(decisao.bloqueada());
        }

        @Test
        @DisplayName("Deve bloquear quando categoria, título ou conteúdo estiver vazio")
        void deveBloquearSchemaMinimoIncompleto() {
            var semCategoria = new PropostaMemoria(AcaoMemoria.REGISTRAR_NOVO, "ref", false, " ", "Titulo", "Conteudo");
            var semTitulo = new PropostaMemoria(AcaoMemoria.REGISTRAR_NOVO, "ref", false, "faq", null, "Conteudo");
            var semConteudo = new PropostaMemoria(AcaoMemoria.SUBSTITUIR, "ref", false, "faq", "Titulo", "");

            for (var proposta : new PropostaMemoria[]{semCategoria, semTitulo, semConteudo}) {
                var decisao = gatekeeper.avaliar(proposta);
                assertEquals(AcaoMemoria.MANTER, decisao.acaoMemoriaAutorizada());
                assertTrue(decisao.bloqueada());
                assertNotNull(decisao.motivoBloqueioMemoria());
            }
        }

        @Test
        @DisplayName("Deve bloquear SUBSTITUIR sem referência anterior válida")
        void deveBloquearSubstituirSemReferencia() {
            var proposta = new PropostaMemoria(
                    AcaoMemoria.SUBSTITUIR,
                    "   ",
                    false,
                    "decisao_adr",
                    "Titulo",
                    "Conteudo"
            );

            var decisao = gatekeeper.avaliar(proposta);

            assertEquals(AcaoMemoria.MANTER, decisao.acaoMemoriaAutorizada());
            assertTrue(decisao.bloqueada());
            assertTrue(decisao.motivoBloqueioMemoria().contains("referência"));
        }

        @Test
        @DisplayName("Deve bloquear SUBSTITUIR quando registro anterior for vivenciado")
        void deveBloquearSubstituirRegistroVivenciado() {
            var proposta = new PropostaMemoria(
                    AcaoMemoria.SUBSTITUIR,
                    "tribunal/ADR-001",
                    true,
                    "decisao_adr",
                    "Titulo",
                    "Conteudo"
            );

            var decisao = gatekeeper.avaliar(proposta);

            assertEquals(AcaoMemoria.MANTER, decisao.acaoMemoriaAutorizada());
            assertTrue(decisao.bloqueada());
            assertTrue(decisao.motivoBloqueioMemoria().contains("vivenciado"));
        }

        @Test
        @DisplayName("Deve autorizar SUBSTITUIR com referência válida e registro não vivenciado")
        void deveAutorizarSubstituirValidoNaoVivenciado() {
            var proposta = new PropostaMemoria(
                    AcaoMemoria.SUBSTITUIR,
                    "tribunal/ADR-001",
                    false,
                    "decisao_adr",
                    "Titulo",
                    "Conteudo"
            );

            var decisao = gatekeeper.avaliar(proposta);

            assertEquals(AcaoMemoria.SUBSTITUIR, decisao.acaoMemoriaAutorizada());
            assertFalse(decisao.bloqueada());
            assertNull(decisao.motivoBloqueioMemoria());
        }
    }
}
