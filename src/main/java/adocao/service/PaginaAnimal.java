package adocao.service;

/**
 * Monta as meta-tags (título, descrição e imagem de prévia) da página de um animal.
 * É o que faz o link /animal/thor aparecer com foto e texto quando colado no WhatsApp.
 */
public final class PaginaAnimal {

    public static final String MARCADOR = "<!--META-->";

    private PaginaAnimal() {}

    /** Troca o marcador do index.html pelas meta-tags do animal (ou pelas padrão, se item for nulo). */
    public static String injetar(String html, String base, ItemCatalogo item, String caminho) {
        // Tira o <title> e a descrição padrão da página para não ficarem duplicados com os do animal.
        String limpo = html.replaceFirst("(?is)<title>.*?</title>\\s*", "")
                           .replaceFirst("(?i)<meta name=\"description\"[^>]*>\\s*", "");
        return limpo.replace(MARCADOR, metaTags(base, item, caminho));
    }

    static String metaTags(String base, ItemCatalogo item, String caminho) {
        String titulo = "Indicação de animais para adoção";
        String descricao = "Conte como é a sua casa e a sua rotina e descubra quais animais combinam com você.";
        String imagem = base + "/fotos/rex.jpg";
        if (item != null) {
            var a = item.animal();
            titulo = cap(a.nome()) + " está para adoção";
            descricao = cap(a.nome()) + ": " + a.especie() + ", " + a.raca().replace('_', ' ') + ", porte " + a.porte()
                + ", " + a.faixaEtaria() + "."
                + (item.descricao() == null || item.descricao().isBlank() ? "" : " " + resumo(item.descricao(), 140));
            imagem = base + (item.fotoUrl() != null ? item.fotoUrl() : "/fotos/" + codificar(a.nome()) + ".jpg");
        }
        String url = base + caminho;
        return "<title>" + esc(titulo) + "</title>\n"
            + "<meta name=\"description\" content=\"" + esc(descricao) + "\">\n"
            + "<meta property=\"og:type\" content=\"website\">\n"
            + "<meta property=\"og:locale\" content=\"pt_BR\">\n"
            + "<meta property=\"og:title\" content=\"" + esc(titulo) + "\">\n"
            + "<meta property=\"og:description\" content=\"" + esc(descricao) + "\">\n"
            + "<meta property=\"og:image\" content=\"" + esc(imagem) + "\">\n"
            + "<meta property=\"og:url\" content=\"" + esc(url) + "\">\n"
            + "<meta name=\"twitter:card\" content=\"summary_large_image\">\n";
    }

    private static String cap(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String resumo(String s, int max) {
        String limpo = s.replaceAll("\\s+", " ").trim();
        return limpo.length() <= max ? limpo : limpo.substring(0, max - 1).trim() + "…";
    }

    /** Escapa o texto para ficar dentro de um atributo HTML entre aspas (nomes e descrições vêm de visitantes). */
    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String codificar(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
    }
}
