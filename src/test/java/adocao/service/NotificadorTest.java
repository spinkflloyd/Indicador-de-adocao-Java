package adocao.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificadorTest {

    @Test
    void semUrlNaoFazNada() {
        Notificador n = new Notificador("");
        assertFalse(n.ativo());
        assertFalse(n.enviarAgora("oi"));
        n.avisar("oi"); // não pode lançar exceção
    }

    @Test
    void urlInvalidaFicaDesativada() {
        assertFalse(new Notificador("ftp://exemplo").ativo());
        assertFalse(new Notificador("   ").ativo());
        assertFalse(new Notificador(null).ativo());
    }

    @Test
    void formatoDoCorpoDependeDoServico() {
        assertEquals("olá", Notificador.corpo("https://ntfy.sh/topico", "olá"));
        assertEquals("{\"content\":\"olá\"}", Notificador.corpo("https://discord.com/api/webhooks/1/abc", "olá"));
        assertEquals("{\"text\":\"olá\"}", Notificador.corpo("https://hooks.slack.com/services/T/B/x", "olá"));
        assertEquals("application/json", Notificador.tipo("https://discord.com/api/webhooks/1/abc"));
        assertEquals("text/plain; charset=utf-8", Notificador.tipo("https://ntfy.sh/topico"));
    }

    @Test
    void jsonEscapaAspasQuebrasDeLinhaEControles() {
        assertEquals("a\\\"b\\\\c\\nd\\u0001", Notificador.escapar("a\"b\\c\nd\u0001"));
    }

    @Test
    void enviaTextoPuroParaOServidor() throws Exception {
        AtomicReference<String> recebido = new AtomicReference<>();
        AtomicReference<String> tipo = new AtomicReference<>();
        HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/topico", troca -> {
            recebido.set(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            tipo.set(troca.getRequestHeaders().getFirst("Content-Type"));
            troca.sendResponseHeaders(200, -1);
            troca.close();
        });
        servidor.start();
        try {
            Notificador n = new Notificador("http://127.0.0.1:" + servidor.getAddress().getPort() + "/topico");
            assertTrue(n.enviarAgora("Novo pedido de interesse em thor."));
            assertEquals("Novo pedido de interesse em thor.", recebido.get());
            assertEquals("text/plain; charset=utf-8", tipo.get());
        } finally {
            servidor.stop(0);
        }
    }

    @Test
    void respostaDeErroOuServidorForaDoArNaoLancamExcecao() throws Exception {
        HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", troca -> { troca.sendResponseHeaders(500, -1); troca.close(); });
        servidor.start();
        int porta = servidor.getAddress().getPort();
        try {
            assertFalse(new Notificador("http://127.0.0.1:" + porta + "/").enviarAgora("oi"));
        } finally {
            servidor.stop(0);
        }
        assertFalse(new Notificador("http://127.0.0.1:" + porta + "/").enviarAgora("oi")); // porta fechada agora
    }
}
