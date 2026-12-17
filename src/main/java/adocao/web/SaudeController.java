package adocao.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Rota leve para o monitor (UptimeRobot, cron-job.org) e para o "health check" do Render.
 * Não consulta o banco de propósito: o Neon gratuito suspende quando fica parado, e acordá-lo a cada ping
 * gastaria as horas de computação do plano.
 */
@Tag(name = "Saúde", description = "Verifica se o servidor está no ar, sem acessar o banco.")
@RestController
@RequestMapping("/api")
public class SaudeController {

    @Operation(summary = "Responde {\"status\":\"ok\"} se o servidor estiver no ar")
    @GetMapping("/saude")
    public Map<String, String> saude() {
        return Map.of("status", "ok");
    }
}
