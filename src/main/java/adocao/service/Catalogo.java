package adocao.service;

import adocao.model.Animal;
import adocao.model.Energia;
import adocao.model.Especie;
import adocao.model.FaixaEtaria;
import adocao.model.Porte;
import adocao.persistence.dto.AnuncioResumoDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Junta os animais do abrigo com os anúncios aprovados da comunidade em um único catálogo (sem acesso ao banco). */
public final class Catalogo {

    private Catalogo() {}

    /**
     * @param abrigo      animais do abrigo já disponíveis, na ordem de cadastro
     * @param nomesUsados nomes de todos os animais do abrigo (inclusive os indisponíveis), para evitar repetição
     * @param anuncios    anúncios aprovados, do mais antigo para o mais novo
     */
    public static List<ItemCatalogo> combinar(List<ItemCatalogo> abrigo, Set<String> nomesUsados,
                                              List<AnuncioResumoDto> anuncios) {
        List<ItemCatalogo> resultado = new ArrayList<>(abrigo);
        Set<String> usados = new HashSet<>();
        nomesUsados.forEach(n -> usados.add(n.toLowerCase(Locale.ROOT)));
        for (AnuncioResumoDto a : anuncios) {
            Animal animal;
            SituacaoAdocao situacao;
            try {
                situacao = SituacaoAdocao.ler(a.situacao() == null ? "DISPONIVEL" : a.situacao());
                String chave = chaveDoAnuncio(a.nome(), a.id(), usados);
                usados.add(chave.toLowerCase(Locale.ROOT));
                animal = new Animal(chave,
                    Especie.valueOf(a.especie().trim().toUpperCase(Locale.ROOT)),
                    normalizarRaca(a.raca()),
                    Porte.valueOf(a.porte().trim().toUpperCase(Locale.ROOT)),
                    FaixaEtaria.valueOf(a.faixaEtaria().trim().toUpperCase(Locale.ROOT)),
                    Energia.valueOf(a.energia().trim().toUpperCase(Locale.ROOT)),
                    Boolean.TRUE.equals(a.sociavelCriancas()), Boolean.TRUE.equals(a.sociavelAnimais()),
                    Boolean.TRUE.equals(a.vacinado()), Boolean.TRUE.equals(a.hipoalergenico()));
            } catch (IllegalArgumentException | NullPointerException e) {
                continue; // anúncio com dados corrompidos: ignora em vez de derrubar o site
            }
            if (situacao != SituacaoAdocao.DISPONIVEL) continue;
            resultado.add(new ItemCatalogo(animal, ItemCatalogo.COMUNIDADE, "/api/anuncios/" + a.id() + "/foto",
                a.descricao(), a.cidade(), a.whatsapp(), Boolean.TRUE.equals(a.castrado())));
        }
        return resultado;
    }

    /**
     * O nome do anúncio vira a chave usada nas rotas (/api/animais/{nome}), então só ficam letras, números,
     * espaço e hífen. Se já existir um animal com esse nome, acrescenta o número do anúncio.
     */
    public static String chaveDoAnuncio(String nome, Long id, Set<String> usadosEmMinusculas) {
        String base = (nome == null ? "" : nome).replaceAll("[^\\p{L}\\p{N} -]", " ").replaceAll("\\s+", " ").trim();
        if (base.length() > 40) base = base.substring(0, 40).trim();
        if (base.isEmpty()) base = "animal";
        String chave = base;
        if (usadosEmMinusculas.contains(chave.toLowerCase(Locale.ROOT))) chave = base + " " + id;
        while (usadosEmMinusculas.contains(chave.toLowerCase(Locale.ROOT))) chave = chave + "-";
        return chave;
    }

    /** "Pastor Alemão" vira "pastor_alemão", o mesmo formato das raças do abrigo ("pastor_alemao"). */
    public static String normalizarRaca(String raca) {
        String r = raca == null ? "" : raca.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
        return r.isEmpty() ? "srd" : r;
    }
}
