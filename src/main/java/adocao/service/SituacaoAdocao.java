package adocao.service;

import java.util.Locale;

/**
 * Em que pé está a adoção de um animal. Só os DISPONIVEL aparecem no site e entram na recomendação;
 * os outros ficam guardados no banco e visíveis para a administração.
 */
public enum SituacaoAdocao {
    DISPONIVEL, EM_PROCESSO, ADOTADO;

    /** Aceita "disponivel", "EM_PROCESSO", "em processo", "adotado"... Lança IllegalArgumentException se não reconhecer. */
    public static SituacaoAdocao ler(String texto) {
        String s = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        s = s.replace("Í", "I").replace("Á", "A");
        try {
            return valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Situação inválida. Use DISPONIVEL, EM_PROCESSO ou ADOTADO.");
        }
    }
}
