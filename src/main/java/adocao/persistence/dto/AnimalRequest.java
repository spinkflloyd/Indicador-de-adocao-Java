package adocao.persistence.dto;
/** castrado, descricao e situacao são opcionais: se omitidos, a edição mantém o que já estava gravado. */
public record AnimalRequest(String nome, String especie, String raca, String porte, String faixaEtaria,
                            String energia, boolean sociavelCriancas, boolean sociavelAnimais,
                            boolean vacinado, boolean hipoalergenico, Boolean castrado, String descricao,
                            String situacao) {}
