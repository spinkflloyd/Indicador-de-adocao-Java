package adocao;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação interativa da API em /swagger-ui.html (JSON em /v3/api-docs). */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI documentacao() {
        return new OpenAPI()
            .info(new Info()
                .title("Indicação de Animais para Adoção")
                .version("1.0.0")
                .description("API do site: animais disponíveis, perfis, as 7 regras de recomendação, "
                    + "anúncios da comunidade e área administrativa."))
            .components(new Components().addSecuritySchemes("chaveAdmin",
                new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name("X-Admin-Key")));
    }
}
