package adocao.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa as rotas da API de ponta a ponta (JSON, códigos HTTP e erros) com os dados de exemplo em memória,
 * sem subir o banco. Os resultados esperados são os mesmos do Prolog.
 */
@WebMvcTest(controllers = {AdocaoController.class, SaudeController.class, AnimalPaginaController.class})
@Import(ApiTestConfig.class)
class ApiTest {

    @Autowired MockMvc mvc;

    private static final String PERFIL_ANA = """
        {"especie":"qualquer","raca":"qualquer","moradia":"apartamento","criancas":false,"animais":false,
         "tempo":"pouco","alergico":false,"iniciante":false}""";

    @Test
    void listaOsOitoAnimaisDoAbrigo() throws Exception {
        mvc.perform(get("/api/animais"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(8))
            .andExpect(jsonPath("$[0].nome").value("rex"))
            .andExpect(jsonPath("$[0].origem").value("abrigo"));
    }

    @Test
    void recomendadosParaAnaSaoOsMesmosDoProlog() throws Exception {
        mvc.perform(get("/api/pessoas/ana/recomendados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].nome").value("thor"))
            .andExpect(jsonPath("$[1].nome").value("nina"))
            .andExpect(jsonPath("$[2].nome").value("simba"));
    }

    @Test
    void lunaEhRecomendadaParaBrunoECarla() throws Exception {
        mvc.perform(get("/api/animais/luna/recomendado-para"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0]").value("bruno"))
            .andExpect(jsonPath("$[1]").value("carla"));
    }

    @Test
    void animalInexistenteDevolve404ComMensagem() throws Exception {
        mvc.perform(get("/api/animais/zzz/recomendado-para"))
            .andExpect(status().isNotFound());
    }

    @Test
    void checklistTemOitoAnimaisComSeteRegrasCada() throws Exception {
        mvc.perform(post("/api/checklist").contentType(MediaType.APPLICATION_JSON).content(PERFIL_ANA))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(8))
            .andExpect(jsonPath("$[0].verificacoes.length()").value(7));
    }

    @Test
    void buscaSemMoradiaDevolve400() throws Exception {
        mvc.perform(post("/api/buscar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"especie\":\"qualquer\",\"tempo\":\"pouco\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void interesseValidoEhRegistrado() throws Exception {
        mvc.perform(post("/api/interesses").contentType(MediaType.APPLICATION_JSON)
                .content("{\"animal\":\"thor\",\"nome\":\"Maria\",\"contato\":\"87999999999\",\"mensagem\":\"Oi\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.mensagem").value("Recebemos seu interesse em thor."));
    }

    @Test
    void interesseSemNomeOuEmAnimalInexistenteEhRecusado() throws Exception {
        mvc.perform(post("/api/interesses").contentType(MediaType.APPLICATION_JSON)
                .content("{\"animal\":\"thor\",\"nome\":\" \",\"contato\":\"x\"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/interesses").contentType(MediaType.APPLICATION_JSON)
                .content("{\"animal\":\"zzz\",\"nome\":\"Maria\",\"contato\":\"x\"}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void rotaDeSaudeNaoDependeDoBanco() throws Exception {
        mvc.perform(get("/api/saude"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void linkDoAnimalDevolveAPaginaComAsMetaTags() throws Exception {
        mvc.perform(get("/animal/thor"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("og:title\" content=\"Thor está para adoção\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("/fotos/thor.jpg")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<!--META-->"))));
    }

    @Test
    void linkDeAnimalInexistenteDevolve404ComAPagina() throws Exception {
        mvc.perform(get("/animal/zzz"))
            .andExpect(status().isNotFound())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("<title>")));
    }
}
