package adocao.service;

import adocao.persistence.dto.AnuncioResumoDto;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoTest {

    private static AnuncioResumoDto anuncio(long id, String nome, String situacao) {
        return new AnuncioResumoDto(id, nome, "gato", "Siamês Mix", "pequeno", "adulto", "media",
            true, true, true, false, "Muito carinhoso", "Maria", "Salgueiro - PE", "87999999999", true, situacao);
    }

    private static List<ItemCatalogo> abrigo() {
        return new Abrigo().itens();
    }

    private static Set<String> nomes() {
        Set<String> n = new HashSet<>();
        abrigo().forEach(i -> n.add(i.animal().nome()));
        return n;
    }

    @Test
    void anunciosAprovadosEntramDepoisDosAnimaisDoAbrigo() {
        var itens = Catalogo.combinar(abrigo(), nomes(), List.of(anuncio(7, "Bidu", "DISPONIVEL")));
        assertEquals(9, itens.size());
        assertEquals("rex", itens.get(0).animal().nome());
        var bidu = itens.get(8);
        assertEquals("Bidu", bidu.animal().nome());
        assertEquals(ItemCatalogo.COMUNIDADE, bidu.origem());
        assertEquals("/api/anuncios/7/foto", bidu.fotoUrl());
        assertEquals("siamês_mix", bidu.animal().raca());
        assertTrue(bidu.castrado());
        assertEquals("87999999999", bidu.whatsapp());
    }

    @Test
    void ordemEResultadosDoAbrigoNaoMudam() {
        var sem = abrigo().stream().map(i -> i.animal().nome()).toList();
        var com = Catalogo.combinar(abrigo(), nomes(), List.of(anuncio(1, "Bidu", "DISPONIVEL")))
            .stream().limit(8).map(i -> i.animal().nome()).toList();
        assertEquals(sem, com);
    }

    @Test
    void soAnunciosDisponiveisEntram() {
        var itens = Catalogo.combinar(abrigo(), nomes(), List.of(
            anuncio(1, "A", "DISPONIVEL"), anuncio(2, "B", "EM_PROCESSO"), anuncio(3, "C", "ADOTADO")));
        assertEquals(9, itens.size());
        assertEquals("A", itens.get(8).animal().nome());
    }

    @Test
    void nomeRepetidoGanhaONumeroDoAnuncio() {
        var itens = Catalogo.combinar(abrigo(), nomes(), List.of(
            anuncio(10, "Thor", "DISPONIVEL"), anuncio(11, "Bidu", "DISPONIVEL"), anuncio(12, "bidu", "DISPONIVEL")));
        assertEquals("Thor 10", itens.get(8).animal().nome());
        assertEquals("Bidu", itens.get(9).animal().nome());
        assertEquals("bidu 12", itens.get(10).animal().nome());
    }

    @Test
    void chaveNaoMudaQuandoUmAnuncioAnteriorEhAdotado() {
        var antes = Catalogo.combinar(abrigo(), nomes(), List.of(anuncio(1, "Bidu", "DISPONIVEL"), anuncio(2, "Bidu", "DISPONIVEL")));
        var depois = Catalogo.combinar(abrigo(), nomes(), List.of(anuncio(1, "Bidu", "ADOTADO"), anuncio(2, "Bidu", "DISPONIVEL")));
        assertEquals("Bidu 2", antes.get(9).animal().nome());
        assertEquals("Bidu 2", depois.get(8).animal().nome());
    }

    @Test
    void anuncioComDadosInvalidosEhIgnorado() {
        var ruim = new AnuncioResumoDto(5L, "X", "dragao", "srd", "pequeno", "adulto", "media",
            true, true, true, false, "d", "r", "c", "87999999999", false, "DISPONIVEL");
        var itens = Catalogo.combinar(abrigo(), nomes(), List.of(ruim));
        assertEquals(8, itens.size());
    }

    @Test
    void chaveSoMantemLetrasNumerosEspacoEHifen() {
        assertEquals("Rex Jr", Catalogo.chaveDoAnuncio("Rex/Jr?#", 1L, new HashSet<>()));
        assertEquals("Caramelo", Catalogo.chaveDoAnuncio("  Caramelo  ", 1L, new HashSet<>()));
        assertEquals("animal", Catalogo.chaveDoAnuncio("???", 1L, new HashSet<>()));
        assertEquals("João-2", Catalogo.chaveDoAnuncio("João-2", 1L, new HashSet<>()));
        assertEquals(40, Catalogo.chaveDoAnuncio("a".repeat(100), 1L, new HashSet<>()).length());
    }

    @Test
    void racaViraOFormatoDoAbrigo() {
        assertEquals("pastor_alemão", Catalogo.normalizarRaca("  Pastor   Alemão "));
        assertEquals("srd", Catalogo.normalizarRaca(""));
        assertEquals("srd", Catalogo.normalizarRaca(null));
        assertFalse(Catalogo.normalizarRaca("SRD").contains("S"));
    }
}
