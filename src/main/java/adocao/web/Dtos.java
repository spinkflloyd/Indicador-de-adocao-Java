package adocao.web;

import adocao.model.Animal;
import adocao.model.Pessoa;
import adocao.service.ItemCatalogo;
import adocao.service.Verificacao;

import java.util.List;

/** Objetos trocados com a página web. Os valores de enum viajam em minúsculas, como no Prolog. */
public final class Dtos {

    private Dtos() {}

    /**
     * Um animal para a página. origem é "abrigo" ou "comunidade"; fotoUrl só vem nos anúncios
     * (para os do abrigo a página usa /fotos/nome.jpg); cidade e whatsapp só existem nos anúncios.
     */
    public record AnimalDto(String nome, String especie, String raca, String porte,
                            String faixaEtaria, String energia,
                            boolean sociavelCriancas, boolean sociavelAnimais,
                            boolean vacinado, boolean hipoalergenico,
                            String origem, String fotoUrl, String descricao, String cidade,
                            String whatsapp, boolean castrado) {
        public static AnimalDto de(Animal a) {
            return de(ItemCatalogo.doAbrigo(a));
        }
        public static AnimalDto de(ItemCatalogo i) {
            Animal a = i.animal();
            return new AnimalDto(a.nome(), a.especie().toString(), a.raca(), a.porte().toString(),
                a.faixaEtaria().toString(), a.energia().toString(),
                a.sociavelCriancas(), a.sociavelAnimais(), a.vacinado(), a.hipoalergenico(),
                i.origem(), i.fotoUrl(), i.descricao(), i.cidade(), i.whatsapp(), i.castrado());
        }
    }

    public record PessoaDto(String nome, String moradia, boolean criancas, boolean animais,
                            String tempo, boolean alergico, boolean iniciante) {
        public static PessoaDto de(Pessoa p) {
            return new PessoaDto(p.nome(), p.moradia().toString(), p.criancas(), p.animais(),
                p.tempo().toString(), p.alergico(), p.iniciante());
        }
    }

    /** Respostas do formulário de busca. especie e raca podem ser nulos ou "qualquer". */
    public record BuscaRequest(String especie, String raca, String moradia, boolean criancas,
                               boolean animais, String tempo, boolean alergico, boolean iniciante) {}

    /** Formulário "Tenho interesse". */
    public record InteresseRequest(String animal, String nome, String contato, String mensagem) {}

    public record MensagemDto(String mensagem) {}

    public record BuscaResponse(String situacao, List<AnimalDto> animais) {}

    /** Um animal analisado para o perfil informado: veredito geral e resultado de cada regra. */
    public record AnaliseDto(AnimalDto animal, boolean recomendado, List<Verificacao> verificacoes) {}
}
