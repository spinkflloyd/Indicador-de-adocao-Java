package adocao.service;

import adocao.model.Animal;
import adocao.model.Energia;
import adocao.model.Especie;
import adocao.model.FaixaEtaria;
import adocao.model.Porte;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginaAnimalTest {

    private static final String BASE = "https://exemplo.onrender.com";

    @Test
    void metaTagsDoAnimalDoAbrigo() {
        var thor = new Animal("thor", Especie.CACHORRO, "poodle", Porte.PEQUENO, FaixaEtaria.IDOSO, Energia.BAIXA,
            false, true, true, true);
        String meta = PaginaAnimal.metaTags(BASE, ItemCatalogo.doAbrigo(thor), "/animal/thor");
        assertTrue(meta.contains("<title>Thor está para adoção</title>"));
        assertTrue(meta.contains("og:image\" content=\"https://exemplo.onrender.com/fotos/thor.jpg\""));
        assertTrue(meta.contains("og:url\" content=\"https://exemplo.onrender.com/animal/thor\""));
        assertTrue(meta.contains("cachorro, poodle, porte pequeno, idoso."));
    }

    @Test
    void anuncioUsaAFotoDoAnuncio() {
        var a = new Animal("Bidu", Especie.GATO, "srd", Porte.PEQUENO, FaixaEtaria.ADULTO, Energia.MEDIA,
            true, true, true, false);
        var item = new ItemCatalogo(a, ItemCatalogo.COMUNIDADE, "/api/anuncios/7/foto", "Muito carinhoso", "Salgueiro", "87999999999", false);
        String meta = PaginaAnimal.metaTags(BASE, item, "/animal/Bidu");
        assertTrue(meta.contains("og:image\" content=\"https://exemplo.onrender.com/api/anuncios/7/foto\""));
        assertTrue(meta.contains("Muito carinhoso"));
    }

    @Test
    void textoDeVisitanteNaoQuebraOHtml() {
        var a = new Animal("x\"><script>alert(1)</script>", Especie.GATO, "srd", Porte.PEQUENO, FaixaEtaria.ADULTO,
            Energia.MEDIA, true, true, true, false);
        var item = new ItemCatalogo(a, ItemCatalogo.COMUNIDADE, "/api/anuncios/1/foto", "<img src=x onerror=alert(1)> & \"aspas\"", null, null, false);
        String meta = PaginaAnimal.metaTags(BASE, item, "/animal/x");
        assertFalse(meta.contains("<script>"));
        assertFalse(meta.contains("<img"));
        assertTrue(meta.contains("&lt;img src=x onerror=alert(1)&gt; &amp; &quot;aspas&quot;"));
    }

    @Test
    void semAnimalUsaMetaTagsPadrao() {
        String meta = PaginaAnimal.metaTags(BASE, null, "/animal/zzz");
        assertTrue(meta.contains("<title>Indicação de animais para adoção</title>"));
    }

    @Test
    void injetarSubstituiOMarcador() {
        String html = "<head><!--META--></head>";
        String r = PaginaAnimal.injetar(html, BASE, null, "/");
        assertFalse(r.contains(PaginaAnimal.MARCADOR));
        assertTrue(r.startsWith("<head><title>"));
        assertEquals(-1, r.indexOf("<!--"));
    }

    @Test
    void descricaoLongaEhResumida() {
        var a = new Animal("mel", Especie.CACHORRO, "labrador", Porte.MEDIO, FaixaEtaria.FILHOTE, Energia.MEDIA,
            true, true, true, false);
        var item = new ItemCatalogo(a, ItemCatalogo.ABRIGO, null, "palavra ".repeat(100), null, null, false);
        String meta = PaginaAnimal.metaTags(BASE, item, "/animal/mel");
        assertTrue(meta.contains("…"));
    }

    @Test
    void naoDeixaTituloNemDescricaoDuplicados() {
        String html = "<head><title>Padrão</title><meta name=\"description\" content=\"padrão\"><!--META--></head>";
        String r = PaginaAnimal.injetar(html, BASE, null, "/animal/x");
        assertEquals(1, r.split("<title>", -1).length - 1);
        assertEquals(1, r.split("name=\"description\"", -1).length - 1);
        assertFalse(r.contains("Padrão</title>"));
    }
}
