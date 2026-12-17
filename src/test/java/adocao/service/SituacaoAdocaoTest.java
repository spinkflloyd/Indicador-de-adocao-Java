package adocao.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SituacaoAdocaoTest {

    @Test
    void aceitaVariacoesComunsDeEscrita() {
        assertEquals(SituacaoAdocao.DISPONIVEL, SituacaoAdocao.ler("disponivel"));
        assertEquals(SituacaoAdocao.DISPONIVEL, SituacaoAdocao.ler(" DISPONÍVEL "));
        assertEquals(SituacaoAdocao.EM_PROCESSO, SituacaoAdocao.ler("em processo"));
        assertEquals(SituacaoAdocao.EM_PROCESSO, SituacaoAdocao.ler("EM_PROCESSO"));
        assertEquals(SituacaoAdocao.ADOTADO, SituacaoAdocao.ler("Adotado"));
    }

    @Test
    void recusaValoresDesconhecidos() {
        assertThrows(IllegalArgumentException.class, () -> SituacaoAdocao.ler("vendido"));
        assertThrows(IllegalArgumentException.class, () -> SituacaoAdocao.ler(""));
        assertThrows(IllegalArgumentException.class, () -> SituacaoAdocao.ler(null));
    }
}
