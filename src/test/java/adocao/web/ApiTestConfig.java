package adocao.web;

import adocao.service.Abrigo;
import adocao.service.Interesses;
import adocao.service.Notificador;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** Beans em memória para os testes de controller: não usam banco de dados nem enviam avisos. */
@TestConfiguration
class ApiTestConfig {
    @Bean Abrigo abrigo() { return new Abrigo(); }
    @Bean Interesses interesses() { return new Interesses(); }
    @Bean Notificador notificador() { return new Notificador(""); }
}
