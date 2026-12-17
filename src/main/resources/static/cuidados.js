'use strict';
// Aba "Cuidados e veterinários": guia por espécie e busca de clínicas perto da pessoa.
// Usa as funções h(), seg(), toast(), maiuscula() e abrir() definidas no index.html (só em tempo de execução).

// ---------- conteúdo ----------
// Orientações gerais, revisadas em dezembro de 2026. Não substituem a consulta com um médico-veterinário.
const CUIDADOS = {
  cachorro: {
    nome: 'cachorro',
    secoes: [
      { titulo: 'Primeiros dias em casa', itens: [
        'Leve o cachorro ao veterinário na primeira semana: check-up, vermifugação e plano de vacinas. Peça ao abrigo ou ao responsável a caderneta com o histórico.',
        'Prepare um canto tranquilo com caminha, comedouro e bebedouro. Mantenha portões e janelas fechados nos primeiros dias para ele não fugir assustado.',
        'Coloque coleira com plaquinha de identificação e o seu telefone.',
        'A adaptação leva de dias a semanas. Ajuda manter horários fixos de comida e de passeio.'] },
      { titulo: 'Alimentação e ração', itens: [
        'Use ração completa e balanceada, própria para a fase da vida (filhote, adulto ou idoso) e para o porte do cachorro.',
        'Para trocar de ração, misture a nova com a antiga e aumente a proporção aos poucos, ao longo de cerca de 7 dias.',
        'Filhotes costumam comer de 3 a 4 vezes ao dia. Adultos, 2 vezes. A quantidade certa está na embalagem e deve ser ajustada pelo veterinário, de acordo com o peso ideal.',
        'Deixe água limpa sempre disponível. Petiscos e sobras só com moderação.'] },
      { titulo: 'Vacinas', itens: [
        'No Brasil não existe um calendário oficial para a vacina polivalente. O veterinário define o protocolo conforme a idade, o histórico e o risco da região.',
        'A antirrábica é exigida por lei e costuma ser oferecida de graça nas campanhas anuais da prefeitura. Procure a Secretaria de Saúde ou o setor de zoonoses do seu município.',
        'Cão adulto sem histórico de vacinas também precisa começar a série: em geral 2 a 3 doses, com intervalo de 21 a 30 dias.'],
        tabela: { cabecalho: ['Quando', 'Vacina'], linhas: [
          ['6 a 8 semanas', '1ª dose da polivalente (V8 ou V10)'],
          ['A cada 21 a 30 dias', 'Reforços da polivalente (2 ou 3 doses)'],
          ['A partir de 3 meses', 'Antirrábica, dose única (conforme a bula)'],
          ['Todo ano', 'Reforço da polivalente e da antirrábica'],
          ['Conforme o risco', 'Gripe canina, giárdia e leishmaniose, se o veterinário indicar']] },
        nota: 'A V10 protege contra as mesmas doenças da V8 e contra mais dois tipos de leptospirose.' },
      { titulo: 'Vermífugo, pulgas e carrapatos', itens: [
        'Filhotes devem ser vermifugados cedo e a dose repetida. Depois disso, o veterinário define o intervalo.',
        'Use antipulgas e anticarrapatos próprios para cães e para o peso do seu cachorro. Carrapatos transmitem doenças graves, como a erliquiose.',
        'Produtos de cachorro não servem para gatos. Se há gato em casa, peça orientação antes de aplicar.'] },
      { titulo: 'Higiene e rotina', itens: [
        'Passeios todos os dias. Cães de energia alta precisam de mais tempo e de brincadeiras.',
        'Banho quando necessário, com shampoo próprio para cães. Banho em excesso resseca a pele.',
        'Escove os pelos, limpe as orelhas, corte as unhas e cuide dos dentes com escovação.'] },
      { titulo: 'Castração e consultas', itens: [
        'A castração evita ninhadas indesejadas e ajuda a prevenir algumas doenças. A idade ideal varia com o porte e deve ser definida pelo veterinário.',
        'Faça uma consulta por ano. Cães idosos precisam de acompanhamento mais frequente, e a cada 6 meses é comum.'] },
      { titulo: 'Sinais de alerta: procure um veterinário', alerta: true, itens: [
        'Vômitos ou diarreia repetidos, ou com sangue.',
        'Dificuldade para respirar, gengivas pálidas, convulsão ou desmaio.',
        'Barriga inchada e dura, com tentativas de vomitar sem sucesso (principalmente em cães grandes).',
        'Não consegue urinar, ou recusa comida por mais de 24 horas.',
        'Atropelamento ou queda, mesmo que o cachorro pareça bem.',
        'Ele comeu algo da lista de alimentos proibidos, remédio ou veneno. Não espere aparecer sintoma.'] },
      { titulo: 'Alimentos proibidos', alerta: true, itens: [
        'Chocolate e café.',
        'Uva e uva-passa, que podem causar insuficiência renal.',
        'Cebola e alho, que danificam as hemácias.',
        'Xilitol, um adoçante presente em chicletes, balas e produtos "zero" ou "diet".',
        'Macadâmia, abacate e bebidas alcoólicas.',
        'Ossos cozidos, que lascam, e comida muito temperada.'] }
    ]
  },

  gato: {
    nome: 'gato',
    secoes: [
      { titulo: 'Primeiros dias em casa', itens: [
        'Leve o gato ao veterinário na primeira semana. Peça a caderneta com o histórico de vacinas.',
        'Deixe a caixa de areia em lugar tranquilo, longe do comedouro, junto com arranhador, esconderijos e pontos altos.',
        'Proteja janelas e sacadas com tela. Gatos caem com frequência de andares altos.',
        'Manter o gato dentro de casa é mais seguro: evita atropelamentos, brigas e doenças como a FIV e a FeLV.',
        'Deixe o gato se esconder no início. Ele se aproxima quando se sentir seguro.'] },
      { titulo: 'Alimentação e ração', itens: [
        'Use ração própria para gatos, da fase da vida dele (filhote, adulto, idoso). Não dê ração de cachorro: ela não tem os nutrientes de que os felinos precisam, como a taurina.',
        'Ração úmida (sachê) ajuda na hidratação. Deixe água fresca sempre, e muitos gatos preferem bebedouro de fonte.',
        'Gatos comem várias vezes ao dia, em pequenas porções. Gatos castrados tendem a engordar, então a quantidade deve ser ajustada com o veterinário.',
        'Leite de vaca não é indicado, pois muitos gatos adultos têm intolerância à lactose.'] },
      { titulo: 'Vacinas', itens: [
        'No Brasil não existe um calendário oficial. O veterinário define o protocolo conforme a idade, o histórico e se o gato tem acesso à rua.',
        'V3, V4 e V5 são nomes comerciais da vacina polivalente: a V3 protege contra rinotraqueíte, calicivirose e panleucopenia, a V4 acrescenta a clamidiose e a V5 acrescenta a leucemia felina (FeLV).',
        'A vacina com FeLV deve ser aplicada só depois de um teste negativo para a doença. O veterinário diz se ela vale para o seu gato.',
        'A antirrábica é obrigatória e costuma ser gratuita nas campanhas da prefeitura.'],
        tabela: { cabecalho: ['Quando', 'Vacina'], linhas: [
          ['6 a 8 semanas', '1ª dose da polivalente (V3, V4 ou V5)'],
          ['A cada 3 a 4 semanas', 'Reforços da polivalente (em geral 2 doses)'],
          ['A partir de 3 meses', 'Antirrábica, dose única'],
          ['Todo ano', 'Reforço da polivalente e da antirrábica'],
          ['Conforme o risco', 'FeLV separada, para gatos com acesso à rua ou contato com outros gatos']] } },
      { titulo: 'Vermífugo, pulgas e carrapatos', itens: [
        'Vermifugue conforme a orientação do veterinário, começando cedo nos filhotes.',
        'Nunca use antipulgas de cachorro em gato. Alguns princípios ativos, como a permetrina, são perigosos para gatos.',
        'Use somente produtos indicados para gatos e para o peso do seu animal.'] },
      { titulo: 'Higiene e rotina', itens: [
        'Retire as fezes e o xixi da caixa de areia todos os dias, e troque a areia por completo com regularidade.',
        'Escove os pelos, mais vezes se forem longos. Corte as unhas e cuide dos dentes. Banho quase nunca é necessário.',
        'Brinque todos os dias. Gatos precisam de brincadeiras de caça para gastar energia.'] },
      { titulo: 'Castração e consultas', itens: [
        'A castração evita ninhadas, reduz fugas e brigas e ajuda a prevenir algumas doenças. O veterinário indica a idade.',
        'Gatos escondem a dor. Faça uma consulta por ano e procure o veterinário quando notar mudança de comportamento.'] },
      { titulo: 'Sinais de alerta: procure um veterinário', alerta: true, itens: [
        'Vai à caixa de areia várias vezes e não faz xixi, ou chora ao tentar. Em machos, isso é emergência.',
        'Não come há mais de 1 dia.',
        'Vômitos repetidos, respiração de boca aberta ou ofegante.',
        'Muito apático ou escondido, convulsão ou desmaio.',
        'Comeu algo da lista de alimentos proibidos, planta tóxica ou remédio.'] },
      { titulo: 'Alimentos e plantas proibidos', alerta: true, itens: [
        'Cebola e alho, que danificam as hemácias.',
        'Chocolate, café e bebidas alcoólicas.',
        'Uva e uva-passa.',
        'Ossos cozidos e comida muito temperada.',
        'Lírios são extremamente tóxicos para gatos. Mantenha esses vasos e buquês longe deles.'] }
    ]
  },

  coelho: {
    nome: 'coelho',
    secoes: [
      { titulo: 'Primeiros dias em casa', itens: [
        'Procure um veterinário que atenda coelhos (animais exóticos). Nem toda clínica atende, então ligue antes.',
        'Dê espaço amplo e deixe o coelho solto, sob supervisão, por várias horas ao dia. Uma gaiola pequena não basta.',
        'O piso não pode ser de arame, que machuca as patas. Ofereça um esconderijo.',
        'Mantenha o local fresco, ventilado e silencioso. O calor excessivo é perigoso para coelhos.',
        'Proteja fios e móveis, porque coelhos roem. Mantenha cães e gatos soltos longe dele.'] },
      { titulo: 'Alimentação', itens: [
        'Feno de boa qualidade deve estar sempre disponível. Ele é a base da dieta e desgasta os dentes, que não param de crescer.',
        'Ofereça verduras folhosas frescas todos os dias e introduza cada novidade aos poucos.',
        'A ração própria para coelhos é um complemento, em quantidade controlada pelo veterinário.',
        'Cenoura e frutas têm muito açúcar e são só petisco.',
        'Deixe água limpa sempre disponível.'] },
      { titulo: 'Vacinas e prevenção', itens: [
        'Não há calendário oficial de vacinas para coelhos no Brasil.',
        'Existem vacinas contra a mixomatose e a doença hemorrágica viral em outros países, mas as fontes divergem sobre a disponibilidade delas no Brasil. Pergunte ao veterinário o que existe e é indicado na sua região.',
        'A mixomatose é transmitida por pulgas e mosquitos. Controle de parasitas e ambiente limpo são a principal prevenção.',
        'Não coloque o coelho em contato com coelhos que você não conhece.'] },
      { titulo: 'Vermífugo e parasitas', itens: [
        'Vermifugação e controle de ácaros devem ser feitos conforme a orientação do veterinário.',
        'Alguns antiparasitários de cães e gatos são perigosos para coelhos. Não use sem indicação.'] },
      { titulo: 'Higiene e rotina', itens: [
        'Limpe o local de fezes e xixi todos os dias.',
        'Evite banho de água, que causa estresse e pode derrubar a temperatura do corpo. Limpe só a sujeira localizada.',
        'Escove durante a muda de pelos e confira as unhas e os dentes.'] },
      { titulo: 'Castração e consultas', itens: [
        'A castração ajuda a prevenir tumores e problemas de comportamento, e evita ninhadas. O veterinário diz a melhor idade.',
        'Faça pelo menos uma consulta por ano.'] },
      { titulo: 'Sinais de alerta: procure um veterinário', alerta: true, itens: [
        'Parou de comer ou de fazer fezes por 12 horas ou mais. Isso é emergência.',
        'Barriga inchada ou dura, ou o coelho fica encolhido e parado.',
        'Baba, dificuldade para comer ou dentes grandes demais.',
        'Secreção nos olhos ou no nariz, espirros, cabeça inclinada.',
        'Inchaço no rosto ou nas pálpebras.',
        'Respiração ofegante ou orelhas muito quentes em dia de calor.'] },
      { titulo: 'Alimentos proibidos', alerta: true, itens: [
        'Chocolate, doces e comida processada, como pão e biscoito.',
        'Cebola, alho e abacate.',
        'Leite e derivados.',
        'Ração de cães ou de gatos.'] }
    ]
  }
};

const FONTES = [
  ['Vacinas de cachorro (Petlove)', 'https://www.petlove.com.br/dicas/vacina-de-cachorro/'],
  ['Vacinas de gato (Petlove)', 'https://www.petlove.com.br/dicas/vacina-para-gato/'],
  ['Calendário de vacinação do gato (Royal Canin)', 'https://www.royalcanin.com/br/cats/kitten/cat-vaccination-schedule'],
  ['Calendário de vacinação do cão (Royal Canin)', 'https://www.royalcanin.com/br/dogs/preventative-veterinary-care-dog/why-do-dogs-need-vaccines'],
  ['Perigos alimentares para animais (Manual MSD Veterinário)', 'https://www.msdvetmanual.com/pt/special-pet-topics/intoxicação/perigos-alimentares'],
  ['Coelhos (Manual MSD Veterinário)', 'https://www.msdvetmanual.com/pt/exotic-and-laboratory-animals/coelhos'],
  ['Manual do coelho de companhia (CAPES)', 'https://educapes.capes.gov.br/bitstream/capes/744727/2/Manual%20coelho%20de%20companhia%20nos%20lares.pdf']
];

// ---------- busca de clínicas (OpenStreetMap) ----------
const OVERPASS = 'https://overpass-api.de/api/interpreter';
const NOMINATIM = 'https://nominatim.openstreetmap.org/search';
const RAIOS_M = [10000, 30000, 60000];

function distanciaKm(lat1, lon1, lat2, lon2) {
  const rad = g => g * Math.PI / 180;
  const a = Math.sin(rad(lat2 - lat1) / 2) ** 2
    + Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(rad(lon2 - lon1) / 2) ** 2;
  return 6371 * 2 * Math.asin(Math.sqrt(a));
}

function consultaOverpass(lat, lon, raioM) {
  return `[out:json][timeout:25];nwr["amenity"="veterinary"](around:${Math.round(raioM)},${lat},${lon});out center tags;`;
}

function montarEndereco(t) {
  const rua = t['addr:street'] ? t['addr:street'] + (t['addr:housenumber'] ? ', ' + t['addr:housenumber'] : '') : '';
  const bairro = t['addr:suburb'] || t['addr:neighbourhood'] || '';
  const cidade = t['addr:city'] ? t['addr:city'] + (t['addr:state'] ? ' - ' + t['addr:state'] : '') : '';
  return [rua, bairro, cidade].filter(Boolean).join(' · ');
}

// Só aceita endereços http(s). O site vem de dados abertos editados por qualquer pessoa, então nunca vira javascript:.
function siteSeguro(valor) {
  if (!valor) return '';
  const v = String(valor).trim().split(';')[0].trim();
  if (/^https?:\/\//i.test(v)) return v;
  if (/^[\w.-]+\.[a-z]{2,}(\/\S*)?$/i.test(v)) return 'https://' + v;
  return '';
}

function telefoneSeguro(valor) {
  if (!valor) return { texto: '', href: '' };
  const primeiro = String(valor).split(';')[0].trim();
  const digitos = primeiro.replace(/[^\d+]/g, '');
  return { texto: primeiro, href: digitos.replace(/\D/g, '').length >= 8 ? 'tel:' + digitos : '' };
}

function lerClinicas(json, lat, lon) {
  const lista = (json.elements || []).map(e => {
    const la = e.lat ?? (e.center && e.center.lat);
    const lo = e.lon ?? (e.center && e.center.lon);
    if (la == null || lo == null) return null;
    const t = e.tags || {};
    const tel = telefoneSeguro(t.phone || t['contact:phone'] || t['contact:mobile'] || t['contact:whatsapp']);
    return {
      id: `${e.type}/${e.id}`,
      nome: t.name || 'Clínica veterinária (sem nome cadastrado)',
      endereco: montarEndereco(t),
      telefone: tel.texto, telefoneHref: tel.href,
      site: siteSeguro(t.website || t['contact:website']),
      horario: t.opening_hours || '',
      lat: la, lon: lo,
      km: distanciaKm(lat, lon, la, lo)
    };
  }).filter(Boolean).sort((a, b) => a.km - b.km);
  // O mesmo lugar pode estar cadastrado como ponto e como prédio: mantém o mais próximo.
  const unicas = [];
  for (const c of lista) {
    const repetida = unicas.some(u => u.nome.toLowerCase() === c.nome.toLowerCase() && distanciaKm(u.lat, u.lon, c.lat, c.lon) < 0.15);
    if (!repetida) unicas.push(c);
  }
  return unicas;
}

const comTempo = async (url, opcoes, ms = 30000) => {
  const controle = new AbortController();
  const t = setTimeout(() => controle.abort(), ms);
  try { return await fetch(url, { ...opcoes, signal: controle.signal }); }
  finally { clearTimeout(t); }
};

// Amplia o raio (10, 30 e 60 km) até achar pelo menos 3 clínicas, para não deixar cidades pequenas sem resposta.
async function buscarClinicas(lat, lon) {
  let clinicas = [], raioKm = RAIOS_M[0] / 1000;
  for (const raio of RAIOS_M) {
    const r = await comTempo(OVERPASS, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: 'data=' + encodeURIComponent(consultaOverpass(lat, lon, raio))
    });
    if (!r.ok) throw new Error('O serviço de mapas não respondeu (' + r.status + ').');
    clinicas = lerClinicas(await r.json(), lat, lon);
    raioKm = raio / 1000;
    if (clinicas.length >= 3) break;
  }
  return { clinicas: clinicas.slice(0, 15), raioKm };
}

async function localizarPorTexto(texto) {
  const url = `${NOMINATIM}?format=jsonv2&limit=1&countrycodes=br&accept-language=pt-BR&q=${encodeURIComponent(texto)}`;
  const r = await comTempo(url, {}, 15000);
  if (!r.ok) throw new Error('Não foi possível procurar esse endereço agora.');
  const achados = await r.json();
  if (!achados.length) throw new Error('Não encontrei esse lugar. Tente escrever "cidade, UF" (ex.: Cedro, PE).');
  return { lat: parseFloat(achados[0].lat), lon: parseFloat(achados[0].lon), nome: achados[0].display_name };
}

function localizarPorGps() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) { reject(new Error('Este navegador não consegue informar a localização. Digite a sua cidade.')); return; }
    navigator.geolocation.getCurrentPosition(
      p => resolve({ lat: p.coords.latitude, lon: p.coords.longitude, nome: 'sua localização' }),
      e => reject(new Error(e.code === 1
        ? 'A localização foi bloqueada. Libere nas configurações do navegador ou digite a sua cidade.'
        : 'Não consegui obter a sua localização. Digite a sua cidade.')),
      { enableHighAccuracy: false, timeout: 15000, maximumAge: 300000 });
  });
}

const linkMapas = (busca, lat, lon) =>
  `https://www.google.com/maps/search/${encodeURIComponent(busca)}/@${lat.toFixed(5)},${lon.toFixed(5)},13z`;
const linkRota = c => `https://www.google.com/maps/dir/?api=1&destination=${c.lat},${c.lon}`;

// ---------- interface ----------
let especieAtual = 'cachorro';
let aplicarEspecie = null;

function abrirCuidados(especie) {
  if (CUIDADOS[especie]) especieAtual = especie;
  abrir('cuidados');
  if (aplicarEspecie) aplicarEspecie(especieAtual);
  window.scrollTo({ top: 0 });
}

function secaoCuidado(s) {
  return h('details', { class: 'cuidado' + (s.alerta ? ' alerta' : '') },
    h('summary', {}, s.titulo),
    h('div', { class: 'cuidado-corpo' },
      h('ul', {}, s.itens.map(i => h('li', {}, i))),
      s.tabela ? h('div', { class: 'tabela-wrap' }, h('table', { class: 'niveis vacinas' },
        h('thead', {}, h('tr', {}, s.tabela.cabecalho.map(c => h('th', {}, c)))),
        h('tbody', {}, s.tabela.linhas.map(l => h('tr', {}, l.map(c => h('td', {}, c))))))) : null,
      s.nota ? h('p', { class: 'texto' }, s.nota) : null));
}

function cartaoClinica(c) {
  return h('article', { class: 'clinica' },
    h('div', { class: 'clinica-topo' },
      h('h3', {}, c.nome),
      h('span', { class: 'distancia' }, c.km < 1 ? `${Math.round(c.km * 1000)} m` : `${c.km.toFixed(1).replace('.', ',')} km`)),
    h('p', { class: 'clinica-end' }, c.endereco || 'Endereço não cadastrado no mapa. Use "Como chegar".'),
    c.horario ? h('p', { class: 'clinica-info' }, 'Horário (como cadastrado no mapa): ' + c.horario) : null,
    c.telefone ? h('p', { class: 'clinica-info' }, 'Telefone: ',
      c.telefoneHref ? h('a', { href: c.telefoneHref }, c.telefone) : c.telefone) : null,
    h('div', { class: 'clinica-acoes' },
      h('a', { class: 'interesse-btn', href: linkRota(c), target: '_blank', rel: 'noopener' }, 'Como chegar'),
      c.site ? h('a', { class: 'leve-link', href: c.site, target: '_blank', rel: 'noopener' }, 'Site') : null));
}

function montarCuidados(alvo) {
  const guia = h('div', { 'aria-live': 'polite' });
  const botoes = Object.entries(CUIDADOS).map(([chave, c]) =>
    h('button', { type: 'button', class: 'pilula', 'data-especie': chave, 'aria-pressed': 'false',
      onclick: () => aplicarEspecie(chave) }, maiuscula(c.nome)));

  aplicarEspecie = chave => {
    especieAtual = chave;
    botoes.forEach(b => b.setAttribute('aria-pressed', String(b.dataset.especie === chave)));
    guia.replaceChildren(
      h('h3', { class: 'sub-titulo' }, `Cuidados com ${CUIDADOS[chave].nome}`),
      ...CUIDADOS[chave].secoes.map(secaoCuidado));
  };

  // ----- clínicas -----
  const resultado = h('div', { 'aria-live': 'polite' });
  const lugar = h('input', { type: 'text', name: 'lugar', maxlength: '120', autocomplete: 'address-level2',
    placeholder: 'Cidade ou bairro (ex.: Cedro, PE)' });
  const btnBuscar = h('button', { class: 'acao', type: 'submit' }, 'Buscar clínicas');
  const btnGps = h('button', { class: 'leve', type: 'button' }, 'Usar minha localização');

  async function procurar(obterLocal) {
    btnBuscar.disabled = btnGps.disabled = true;
    resultado.replaceChildren(h('p', { class: 'msg', role: 'status' }, 'Procurando clínicas veterinárias…'));
    let local = null;
    try {
      local = await obterLocal();
      const { clinicas, raioKm } = await buscarClinicas(local.lat, local.lon);
      resultado.replaceChildren(
        h('p', { class: 'msg' }, clinicas.length
          ? `${clinicas.length} ${clinicas.length === 1 ? 'clínica encontrada' : 'clínicas encontradas'} num raio de ${raioKm} km, da mais próxima para a mais distante:`
          : `Nenhuma clínica cadastrada no mapa num raio de ${raioKm} km.`),
        clinicas.length ? h('div', { class: 'clinicas' }, clinicas.map(cartaoClinica)) : null,
        blocoMapas(local));
    } catch (e) {
      resultado.replaceChildren(
        h('p', { class: 'erro', role: 'alert' }, e.name === 'AbortError' ? 'O serviço de mapas demorou demais. Tente de novo.' : e.message),
        local ? blocoMapas(local) : null);
    } finally { btnBuscar.disabled = btnGps.disabled = false; }
  }

  function blocoMapas(local) {
    return h('div', { class: 'aviso-link' },
      h('p', {}, 'O mapa colaborativo pode ter poucas clínicas em cidades pequenas, e horários e telefones podem estar desatualizados. Ligue antes de ir.'),
      h('p', { class: 'clinica-acoes' },
        h('a', { href: linkMapas('veterinário', local.lat, local.lon), target: '_blank', rel: 'noopener' }, 'Ver mais no Google Maps'),
        h('a', { href: linkMapas('veterinário 24 horas', local.lat, local.lon), target: '_blank', rel: 'noopener' }, 'Atendimento 24 horas')));
  }

  const form = h('form', { class: 'painel filtros' },
    h('label', {}, 'Onde você está?', lugar),
    h('div', { class: 'acoes' }, btnBuscar, btnGps));
  form.addEventListener('submit', ev => {
    ev.preventDefault();
    const texto = lugar.value.trim();
    if (!texto) { resultado.replaceChildren(h('p', { class: 'erro', role: 'alert' }, 'Digite a sua cidade ou bairro, ou use a sua localização.')); return; }
    procurar(() => localizarPorTexto(texto));
  });
  btnGps.addEventListener('click', () => procurar(localizarPorGps));

  alvo.append(
    h('h2', {}, 'Cuidados e veterinários'),
    h('p', { class: 'texto' }, 'Orientações gerais para os primeiros meses com o seu novo amigo. Elas não substituem a consulta: o médico-veterinário define vacinas, ração e remédios para cada animal.'),
    h('div', { class: 'especies', role: 'group', 'aria-label': 'Escolha o animal' }, botoes),
    guia,
    h('h2', { class: 'sec' }, 'Clínicas veterinárias perto de você'),
    h('p', { class: 'texto' }, 'Informe a sua cidade ou use a localização do aparelho. A busca usa dados abertos do OpenStreetMap, e a sua localização não é enviada nem guardada pelo nosso servidor.'),
    form, resultado,
    h('h2', { class: 'sec' }, 'Vacina antirrábica de graça'),
    h('p', { class: 'texto' }, 'Muitas prefeituras fazem campanhas anuais de vacinação antirrábica de cães e gatos sem custo. Pergunte na Secretaria de Saúde, na vigilância sanitária ou no centro de zoonoses do seu município.'),
    h('h2', { class: 'sec' }, 'Fontes consultadas'),
    h('ul', { class: 'fontes' }, FONTES.map(([t, u]) => h('li', {}, h('a', { href: u, target: '_blank', rel: 'noopener' }, t)))),
    h('p', { class: 'texto' }, 'Conteúdo revisado em dezembro de 2026.'));

  aplicarEspecie(especieAtual);
}

if (typeof module !== 'undefined') {
  module.exports = { CUIDADOS, distanciaKm, consultaOverpass, montarEndereco, siteSeguro, telefoneSeguro, lerClinicas, linkMapas, linkRota };
}
