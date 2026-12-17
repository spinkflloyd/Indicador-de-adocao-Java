package adocao.web;

import adocao.service.Abrigo;
import adocao.service.ItemCatalogo;
import adocao.service.PaginaAnimal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Link direto para um animal (/animal/thor). Devolve o mesmo index.html, com as meta-tags do animal inseridas
 * no servidor, porque o WhatsApp e as redes sociais não executam JavaScript para montar a prévia do link.
 * O próprio index.html lê o endereço e abre o cartão do animal.
 */
@Controller
public class AnimalPaginaController {

    private final Abrigo abrigo;
    private volatile String modelo;

    public AnimalPaginaController(Abrigo abrigo) {
        this.abrigo = abrigo;
    }

    @GetMapping(value = "/animal/{nome}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> pagina(@PathVariable String nome, HttpServletRequest request) {
        Optional<ItemCatalogo> item = abrigo.item(nome);
        String caminho = "/animal/" + URLEncoder.encode(nome, StandardCharsets.UTF_8).replace("+", "%20");
        String html = PaginaAnimal.injetar(modelo(), baseDe(request), item.orElse(null), caminho);
        return ResponseEntity.status(item.isPresent() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
            .contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
            .header("Cache-Control", "no-cache")
            .body(html);
    }

    private String modelo() {
        String m = modelo;
        if (m == null) {
            try (var in = new ClassPathResource("static/index.html").getInputStream()) {
                m = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            modelo = m;
        }
        return m;
    }

    /** esquema://host[:porta]. Atrás do Render o esquema correto (https) vem do forward-headers-strategy. */
    private static String baseDe(HttpServletRequest r) {
        int porta = r.getServerPort();
        boolean padrao = (r.getScheme().equals("http") && porta == 80) || (r.getScheme().equals("https") && porta == 443);
        return r.getScheme() + "://" + r.getServerName() + (padrao || porta <= 0 ? "" : ":" + porta);
    }
}
