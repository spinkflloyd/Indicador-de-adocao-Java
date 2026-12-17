package adocao.web;

import adocao.model.Animal;
import adocao.model.Especie;
import adocao.model.Moradia;
import adocao.model.Pessoa;
import adocao.model.Tempo;
import adocao.service.Abrigo;
import adocao.service.Dupla;
import adocao.service.Exemplo;
import adocao.service.Explicacao;
import adocao.service.Interesse;
import adocao.service.Interesses;
import adocao.service.ItemCatalogo;
import adocao.service.LimiteDeEnvios;
import adocao.service.Notificador;
import adocao.service.RegrasService;
import adocao.service.ResultadoBusca;
import adocao.web.Dtos.AnaliseDto;
import adocao.web.Dtos.AnimalDto;
import adocao.web.Dtos.BuscaRequest;
import adocao.web.Dtos.BuscaResponse;
import adocao.web.Dtos.InteresseRequest;
import adocao.web.Dtos.MensagemDto;
import adocao.web.Dtos.PessoaDto;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@Tag(name = "Consultas e recomendação", description = "Rotas públicas: animais disponíveis, perfis, regras e busca.")
@RestController
@RequestMapping("/api")
public class AdocaoController {

    private final Abrigo abrigo;
    private final RegrasService regras;
    private final Interesses interesses;
    private final Notificador notificador;
    /** Pedidos de interesse por hora: 10 por visitante e 200 no total (zera quando o servidor reinicia). */
    private final LimiteDeEnvios limiteInteresses = new LimiteDeEnvios(10, 200, Duration.ofHours(1));

    public AdocaoController(Abrigo abrigo, RegrasService regras, Interesses interesses, Notificador notificador) {
        this.abrigo = abrigo;
        this.regras = regras;
        this.interesses = interesses;
        this.notificador = notificador;
    }

    /** Converte animais das regras em DTOs com os dados extras do catálogo (foto, descrição, contato). */
    private Function<Animal, AnimalDto> conversor() {
        Map<String, ItemCatalogo> indice = new HashMap<>();
        for (ItemCatalogo i : abrigo.itens()) indice.put(i.animal().nome().toLowerCase(Locale.ROOT), i);
        return a -> AnimalDto.de(indice.getOrDefault(a.nome().toLowerCase(Locale.ROOT), ItemCatalogo.doAbrigo(a)));
    }

    // ---------- Consultas ----------

    /** Animais disponíveis para adoção: os do abrigo e os anúncios aprovados da comunidade. */
    @Operation(summary = "Lista os animais disponíveis")
    @GetMapping("/animais")
    public List<AnimalDto> animais() {
        return abrigo.itens().stream().map(AnimalDto::de).toList();
    }

    /** Menu: "Ver animais com prioridade de adoção". */
    @GetMapping("/animais/prioritarios")
    public List<AnimalDto> prioritarios() {
        return regras.prioritarios().stream().map(conversor()).toList();
    }

    /** Menu: "Ver animais que precisam de atenção de saúde". */
    @GetMapping("/animais/saude")
    public List<AnimalDto> saude() {
        return regras.precisaAtencaoSaude().stream().map(conversor()).toList();
    }

    /** findall(P, recomendado(A, P), L): para quem o animal é recomendado (usado na comparação). */
    @GetMapping("/animais/{nome}/recomendado-para")
    public List<String> recomendadoPara(@PathVariable String nome) {
        return regras.pessoasParaQuem(animal(nome)).stream().map(Pessoa::nome).toList();
    }

    /** Raças da espécie (ou de todas, se a espécie for omitida ou "qualquer"). */
    @GetMapping("/racas")
    public List<String> racas(@RequestParam(required = false) String especie) {
        return regras.racas(lerOpcional(Especie.class, especie));
    }

    /** Menu: "Ver os perfis cadastrados". */
    @GetMapping("/pessoas")
    public List<PessoaDto> pessoas() {
        return abrigo.pessoas().stream().map(PessoaDto::de).toList();
    }

    /** recomendado/2 e recomendado_especie/3 para uma pessoa cadastrada. */
    @GetMapping("/pessoas/{nome}/recomendados")
    public List<AnimalDto> recomendados(@PathVariable String nome,
                                        @RequestParam(required = false) String especie) {
        Pessoa pessoa = pessoa(nome);
        Especie filtro = lerOpcional(Especie.class, especie);
        List<Animal> lista = filtro == null
            ? regras.recomendados(pessoa)
            : regras.recomendadosPorEspecie(pessoa, filtro);
        return lista.stream().map(conversor()).toList();
    }

    /** dupla_compativel/3. */
    @GetMapping("/pessoas/{nome}/duplas")
    public List<Dupla> duplas(@PathVariable String nome) {
        return regras.duplasCompativeis(pessoa(nome));
    }

    /** Menu: "Entender por que um animal não foi recomendado". */
    @GetMapping("/explicar")
    public Explicacao explicar(@RequestParam String animal, @RequestParam String pessoa) {
        return regras.explicar(animal(animal), pessoa(pessoa));
    }

    /** Menu: "Rodar as consultas de exemplo". */
    @GetMapping("/exemplos")
    public List<Exemplo> exemplos() {
        return regras.exemplos();
    }

    // ---------- Tenho interesse ----------

    /** Formulário de contato dos animais do abrigo. Os pedidos ficam no banco e a administração é avisada. */
    @Operation(summary = "Registra um pedido de interesse em um animal do abrigo")
    @PostMapping("/interesses")
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemDto registrarInteresse(@RequestBody InteresseRequest req, HttpServletRequest http) {
        ItemCatalogo item = abrigo.item(req.animal() == null ? "" : req.animal()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal " + req.animal() + " nao esta disponivel para adocao."));
        if (item.daComunidade())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Este animal foi anunciado por uma pessoa da comunidade. Fale direto com o responsavel pelo WhatsApp.");
        Animal animal = item.animal();
        String nome = limpar(req.nome());
        String contato = limpar(req.contato());
        String mensagem = limpar(req.mensagem());

        if (nome.isEmpty() || nome.length() > 80)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe seu nome (ate 80 caracteres).");
        if (contato.isEmpty() || contato.length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um contato (ate 100 caracteres).");
        if (mensagem.length() > 500)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A mensagem pode ter no maximo 500 caracteres.");

        if (!limiteInteresses.permitir(ipDe(http), Instant.now()))
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Muitos pedidos em pouco tempo. Tente novamente mais tarde.");

        interesses.registrar(new Interesse(Instant.now(), animal.nome(), nome, contato, mensagem));
        notificador.avisar("Novo pedido de interesse em " + animal.nome() + ". Veja em /admin.html.");
        return new MensagemDto("Recebemos seu interesse em " + animal.nome() + ".");
    }

    // ---------- Busca (modo interativo) ----------

    /** Menu: "Buscar um animal para mim". O perfil do visitante não é guardado. */
    @PostMapping("/buscar")
    public BuscaResponse buscar(@RequestBody BuscaRequest req) {
        Pessoa visitante = visitante(req);
        String raca = (req.raca() == null || req.raca().equalsIgnoreCase("qualquer")) ? null : req.raca();
        ResultadoBusca resultado = regras.buscar(visitante, lerOpcional(Especie.class, req.especie()), raca);

        return new BuscaResponse(
            resultado.situacao().name(),
            resultado.animais().stream().map(conversor()).toList());
    }

    /**
     * Checklist: para o perfil informado, confere as 7 regras em todos os animais do abrigo
     * (espécie e raça do pedido são ignoradas).
     */
    @PostMapping("/checklist")
    public List<AnaliseDto> checklist(@RequestBody BuscaRequest req) {
        Pessoa visitante = visitante(req);
        return abrigo.itens().stream()
            .map(i -> new AnaliseDto(AnimalDto.de(i), regras.recomendado(i.animal(), visitante),
                regras.verificar(i.animal(), visitante)))
            .toList();
    }

    // ---------- Auxiliares ----------

    /** Atrás do proxy do Render vale o primeiro endereço de X-Forwarded-For (pode ser forjado; o limite geral protege). */
    private static String ipDe(HttpServletRequest request) {
        String encaminhado = request.getHeader("X-Forwarded-For");
        if (encaminhado != null && !encaminhado.isBlank()) return encaminhado.split(",")[0].trim();
        return request.getRemoteAddr();
    }

    private static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private static Pessoa visitante(BuscaRequest req) {
        return new Pessoa(
            "visitante",
            lerObrigatorio(Moradia.class, req.moradia(), "moradia"),
            req.criancas(),
            req.animais(),
            lerObrigatorio(Tempo.class, req.tempo(), "tempo"),
            req.alergico(),
            req.iniciante());
    }

    private Animal animal(String nome) {
        return abrigo.animal(nome).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal " + nome + " nao esta disponivel para adocao."));
    }

    private Pessoa pessoa(String nome) {
        return abrigo.pessoa(nome).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa " + nome + " nao esta cadastrada."));
    }

    /** Converte "gato" em Especie.GATO. Nulo, vazio ou "qualquer" significam sem restrição. */
    private static <E extends Enum<E>> E lerOpcional(Class<E> tipo, String valor) {
        if (valor == null || valor.isBlank() || valor.equalsIgnoreCase("qualquer")) return null;
        return converter(tipo, valor, tipo.getSimpleName().toLowerCase());
    }

    private static <E extends Enum<E>> E lerObrigatorio(Class<E> tipo, String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campo obrigatorio: " + campo);
        }
        return converter(tipo, valor, campo);
    }

    private static <E extends Enum<E>> E converter(Class<E> tipo, String valor, String campo) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor invalido para " + campo + ": " + valor);
        }
    }
}
