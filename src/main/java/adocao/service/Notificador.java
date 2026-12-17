package adocao.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Avisa a administração (celular ou chat) quando chega um pedido de interesse ou um anúncio novo.
 * Funciona com ntfy.sh (texto puro), Discord ou Slack: basta configurar a URL em ADOCAO_NOTIFICACAO_URL.
 * Sem a variável, não faz nada. Os avisos não levam telefone nem e-mail de ninguém.
 */
@Service
public class Notificador {

    private static final int MAX_AVISOS = 20;
    private static final Duration JANELA = Duration.ofMinutes(10);

    private final String url;
    private final HttpClient http;
    private final ExecutorService fila;
    private final LimiteDeEnvios limite = new LimiteDeEnvios(MAX_AVISOS, MAX_AVISOS, JANELA);

    public Notificador(@Value("${adocao.notificacao.url:}") String url) {
        this.url = url == null ? "" : url.trim();
        boolean ativo = ativo();
        this.http = ativo ? HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build() : null;
        this.fila = ativo ? Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "notificador");
            t.setDaemon(true);
            return t;
        }) : null;
    }

    public boolean ativo() {
        return url.startsWith("https://") || url.startsWith("http://");
    }

    /** Envia em segundo plano, sem atrasar a resposta ao visitante. Passou de 20 avisos em 10 minutos, descarta. */
    public void avisar(String texto) {
        if (!ativo() || !limite.permitir("avisos", Instant.now())) return;
        fila.execute(() -> enviarAgora(texto));
    }

    /** Envia e espera a resposta. Devolve true se o serviço respondeu 2xx; nunca lança exceção. */
    boolean enviarAgora(String texto) {
        if (!ativo()) return false;
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", tipo(url))
                .POST(HttpRequest.BodyPublishers.ofString(corpo(url, texto), StandardCharsets.UTF_8))
                .build();
            int codigo = http.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
            return codigo / 100 == 2;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean json(String url) {
        return url.contains("discord.com/api/webhooks") || url.contains("discordapp.com/api/webhooks")
            || url.contains("hooks.slack.com");
    }

    static String tipo(String url) {
        return json(url) ? "application/json" : "text/plain; charset=utf-8";
    }

    /** Discord quer {"content":...}, Slack quer {"text":...}, e ntfy aceita o texto puro. */
    static String corpo(String url, String texto) {
        if (!json(url)) return texto;
        String campo = url.contains("hooks.slack.com") ? "text" : "content";
        return "{\"" + campo + "\":\"" + escapar(texto) + "\"}";
    }

    static String escapar(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> b.append(c < 0x20 ? String.format("\\u%04x", (int) c) : String.valueOf(c));
            }
        }
        return b.toString();
    }
}
