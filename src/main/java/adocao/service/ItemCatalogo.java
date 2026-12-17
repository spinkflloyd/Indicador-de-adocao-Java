package adocao.service;

import adocao.model.Animal;

/**
 * Um animal do catálogo, com o que o site mostra além das regras: de onde veio (abrigo ou anúncio da comunidade),
 * a foto, a descrição e o contato. As regras continuam usando só o {@link Animal}.
 */
public record ItemCatalogo(Animal animal, String origem, String fotoUrl, String descricao, String cidade,
                           String whatsapp, boolean castrado) {

    public static final String ABRIGO = "abrigo";
    public static final String COMUNIDADE = "comunidade";

    /** Animal sem dados extras (usado pelos testes e como valor padrão). */
    public static ItemCatalogo doAbrigo(Animal a) {
        return new ItemCatalogo(a, ABRIGO, null, null, null, null, false);
    }

    public boolean daComunidade() {
        return COMUNIDADE.equals(origem);
    }
}
