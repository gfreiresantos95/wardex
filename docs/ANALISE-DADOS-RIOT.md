# Análise: dados da Riot para enriquecer o Wardex

Levantamento do que a Riot oferece no [Developer Portal](https://developer.riotgames.com/docs/lol) e do que pode virar funcionalidade para ajudar um jogador a reunir informações. Feito em dezembro de 2026, com o Data Dragon na versão 16.24.1.

**Fontes:**
- a página [docs/lol](https://developer.riotgames.com/docs/lol), lida inteira;
- as [políticas](https://developer.riotgames.com/policies/general) e as regras de [chaves de API](https://developer.riotgames.com/api-keys.html);
- a lista de endpoints de um [schema OpenAPI mantido pela comunidade](https://www.mingweisamuel.com/riotapi-schema/openapi-3.0.0.json), gerado diariamente a partir da [referência oficial](https://developer.riotgames.com/apis), que não mostra os endpoints sem JavaScript;
- chamadas feitas direto aos arquivos do Data Dragon para conferir o que existe.

## Resumo

- **Sem chave de API (dá para fazer já):** o Data Dragon tem bem mais do que o app usa hoje: itens, runas, feitiços de invocador, ícones de perfil, atributos por nível dos campeões e constantes do jogo (filas, mapas, modos). Isso rende um "guia do jogo" offline completo.
- **Com chave de API (precisa de um servidor próprio):** o perfil de um jogador pelo Riot ID, com elo, maestria, histórico de partidas com detalhes e linha do tempo, partida em andamento, desafios, Clash, rotação gratuita e status dos servidores. A chave **não pode ir dentro do app**, então essas chamadas passam por um backend do Wardex.
- **Com login Riot (RSO, só com chave de produção):** a conta do próprio jogador, partidas personalizadas e replays.
- **Fora do alcance de um app de celular:** a API do jogo em andamento (Live Client Data) e a de replays só respondem em `127.0.0.1` no PC onde o jogo roda. A API do cliente (LCU) não tem suporte oficial.
- **Proibido pelas regras da Riot:** calculadora de MMR/elo, taxa de vitória de aumentos e itens da Arena, identificar jogadores escondidos pelo jogo, mostrar informação que o jogador não teria no jogo e apps que decidem pelo jogador.

## 1. Fontes de dados

### Data Dragon (público, sem chave)
CDN com os dados estáticos de cada patch, em 28 idiomas: `cdn/{versão}/data/{idioma}/{arquivo}`. Também existe um pacote com tudo de um patch (`cdn/dragontail-{versão}.tgz`). A atualização é manual, então pode demorar um pouco depois de um patch.

| Arquivo | Conteúdo | Uso no Wardex |
|---|---|---|
| `champion.json` / `champion/{id}.json` | Campeões, história, habilidades, skins, dicas, **atributos base e por nível** (`stats`) | Já usado (lista e detalhe); os atributos ainda não aparecem |
| `item.json` (~720 KB, 863 entradas, cerca de 250 compráveis no Summoner's Rift) | Nome, descrição, preço (`gold.total`, `sell`), receita (`from`/`into`), atributos, tags, mapas onde existe | Não usado |
| `runesReforged.json` | As 5 árvores de runas (Dominação, Inspiração, Precisão, Determinação, Feitiçaria), cada runa com ícone e descrição | Não usado |
| `summoner.json` | Feitiços de invocador (Flash, Incendiar...), com recarga e modos | Não usado |
| `profileicon.json` | Ícones de perfil por id | Útil para o perfil do jogador |
| `challenges.json`, `mission-assets.json` | Textos e ícones dos desafios e missões | Útil com a API de desafios |
| `map.json` | Mapas | Pouco útil sozinho |
| `data/{idioma}/mode/{modo}/champion.json` | Variações de campeões por modo de jogo | Não usado |

Imagens: ícones de item (`img/item/{id}.png`), runas (`img/{caminho do icon}`), feitiços (`img/spell/{arquivo}`), ícones de perfil (`img/profileicon/{id}.png`) e minimapas (`img/map/map{id}.png`).

Atenção:
- `item.json` e `summoner.json` trazem entradas de outros modos, com nomes repetidos (ex.: duas "Barreira"). É preciso filtrar pelo mapa (`maps["11"]` é o Summoner's Rift) e por `inStore`/`purchasable` (no caso dos itens) ou pelos modos (no caso dos feitiços).
- As descrições de itens e habilidades usam marcação do jogo e variáveis (`{{ e1 }}`, `{{ a1 }}`). Parte dos números só aparece substituindo essas variáveis pelos campos `effectBurn` e `vars`, que nem sempre vêm preenchidos.

### Constantes do jogo (público, sem chave)
JSONs em `static.developer.riotgames.com/docs/lol/`: `queues.json` (filas, ex.: 420 = ranqueada solo/duo), `maps.json`, `gameModes.json`, `gameTypes.json` e `seasons.json`. Eles traduzem os ids que a API de partidas devolve (fila, mapa, modo).

Para os emblemas de elo, a Riot oferece um zip (`ranked-emblems-latest.zip`) para incluir no app.

### APIs da Riot (exigem chave)
Endereço `https://{roteamento}.api.riotgames.com`, com dois tipos de roteamento:
- **plataforma:** o servidor do jogador, como `br1`, `na1` e `euw1`;
- **região:** um agrupamento de servidores (`americas`, `asia`, `europe` ou `sea`). Os jogadores do BR ficam em `br1` e em `americas`.

Sem chave, a resposta é 401: testei com a rotação gratuita.

| API | Roteamento | O que oferece |
|---|---|---|
| `account-v1` | região | Riot ID (nome#tag) ↔ PUUID, que é o identificador estável do jogador |
| `summoner-v4` | plataforma | Nível e ícone de perfil pelo PUUID |
| `league-v4` | plataforma | Elo do jogador em cada fila (tier, divisão, PDL, vitórias, derrotas, sequência de vitórias); ligas Challenger, Grão-Mestre e Mestre inteiras; jogadores por tier e divisão |
| `league-exp-v4` | plataforma | Igual à anterior, paginada, incluindo os tiers do topo |
| `champion-mastery-v4` | plataforma | Maestria do jogador em cada campeão (nível, pontos, última vez jogado), os N maiores e a pontuação total |
| `match-v5` | região | Ids das partidas de um jogador (com filtro por fila, tipo e data), a partida completa e a linha do tempo minuto a minuto |
| `spectator-v5` | plataforma | Partida em andamento de um jogador: campeões, runas, feitiços, banimentos e duração |
| `lol-challenges-v1` | plataforma | Desafios: configuração, percentis, ranking dos melhores e progresso do jogador |
| `clash-v1` | plataforma | Torneios Clash ativos e futuros, inscrições e times do jogador |
| `champion-v3` | plataforma | Rotação semanal de campeões gratuitos (e a de jogadores novos) |
| `lol-status-v4` | plataforma | Manutenções e incidentes do servidor |
| `lol-rso-match-v1` | região | Partidas do jogador logado, incluindo as personalizadas (só com RSO) |
| `tournament-v5` | região | Criação de torneios com códigos de partida (para quem organiza torneios) |

**O que uma partida (`match-v5`) traz**, por jogador (cerca de 150 campos):
- campeão, nível, função (`teamPosition`) e vitória;
- abate, morte e assistência, multiabates e dano por tipo (físico, mágico, verdadeiro) causado a campeões e a objetivos;
- dano recebido e mitigado, cura e controle de grupo;
- ouro ganho e gasto, os 7 itens finais, as runas e os feitiços;
- placar de visão e sentinelas colocadas e destruídas;
- tropas e monstros abatidos (`totalMinionsKilled`, `neutralMinionsKilled`), torres, dragões e barões.

O objeto `challenges` tem mais de 100 métricas prontas, como KDA, participação em abates, dano por minuto, ouro por minuto, visão por minuto e porcentagem do dano do time. Por time, a partida traz os banimentos, os objetivos (primeiro e total de barão, dragão, arauto, torres, inibidores e Atakhan) e as conquistas de time.

**A linha do tempo** tem um quadro por minuto para cada jogador (ouro, XP, nível, tropas, posição no mapa, atributos e dano) e eventos com horário: abates, compras e vendas de itens, subidas de nível de habilidade, sentinelas, torres e monstros épicos.

Pontos de atenção da API:
- **Use sempre o PUUID.** Desde novembro de 2023, o nome de invocador foi substituído pelo Riot ID. As buscas por nome estão obsoletas e vão sair, e os campos `summonerId` e `id` também estão marcados como obsoletos.
- O app deve **mostrar o Riot ID** (nome#tag) dos jogadores.
- `gameDuration` vinha em milissegundos antes do patch 11.20 e vem em segundos depois. O sinal para saber qual é a presença de `gameEndTimestamp`.

### Login Riot (RSO)
Permite que o jogador vincule a conta Riot ao app (OAuth), liberando endpoints "do próprio jogador" (`accounts/me`, `summoners/me`, partidas personalizadas e replays). **Só é liberado para quem tem chave de produção**, e a Riot entra em contato pelo portal para fazer a integração.

### APIs locais do PC (fora do alcance do app)
- **Live Client Data** (`https://127.0.0.1:2999/liveclientdata/`): durante uma partida, expõe itens, runas, placar, ouro e eventos. Responde só no PC que roda o jogo, então um app de celular não consegue acessar.
- **Replay API**: controla a reprodução de replays no PC.
- **LCU (cliente do jogo)**: a Riot diz que ela "não tem suporte oficial para aplicativos de terceiros", sem garantia de documentação, disponibilidade ou aviso de mudanças.

## 2. Chaves e regras

**Tipos de chave:**
- **Desenvolvimento:** expira a cada 24 horas. Serve para testar.
- **Pessoal:** 20 requisições por segundo e 100 a cada 2 minutos. É para projetos do próprio desenvolvedor ou de uma comunidade pequena e privada, e **não pode ser usada em produto público**.
- **Produção:** 500 requisições a cada 10 segundos e 30.000 a cada 10 minutos. Exige registrar o produto e mostrar um protótipo funcionando, e cada chave serve a um só produto.

**Segurança:** "Your API key may not be included in your code, especially if you plan on distributing a binary." Um APK é um binário distribuído, então as chamadas com chave precisam passar por um backend do Wardex, que guarda a chave, respeita os limites e faz cache.

**Usos que a Riot aprova para chave de produção** (lista do portal):
- estatísticas do próprio jogador;
- ferramentas de treino com o histórico e as estatísticas agregadas do jogador;
- ferramentas para encontrar grupo;
- overlays com dados estáticos disponíveis antes da partida;
- estatísticas agregadas sem jogadores específicos;
- rankings oficiais.

**Proibido:**
- alternativas ao ranking oficial, como calculadoras de MMR ou elo;
- identificar ou analisar jogadores que o jogo esconde de propósito (na partida ao vivo, o PUUID vem nulo para jogadores anônimos);
- usar informação que não está no cliente do jogo para dar vantagem (ex.: acompanhar a recarga da ultimate do inimigo);
- informação da partida em andamento que o jogador não conheceria;
- apps que ditam as decisões do jogador (pode sugerir e destacar escolhas, mas não decidir);
- taxa de vitória de aumentos ou itens da Arena;
- histórico de partidas personalizadas de outros jogadores sem que eles autorizem.

**Obrigações para um app público:**
- registrar o produto no portal, mesmo que ele não use as APIs;
- mostrar o aviso legal de que o produto não é endossado pela Riot (texto exato nas políticas);
- usar HTTPS;
- se houver monetização, ter um plano gratuito, e o conteúdo pago precisa ser "transformador"; apostas são proibidas.

## 3. Funcionalidades possíveis

### Fase A: sem chave (só Data Dragon e constantes)
Cabem na arquitetura atual (offline-first, Room, idioma do aparelho), sem servidor.

1. **Catálogo de itens:** lista com busca e filtros por tipo (dano, crítico, armadura...) e preço; detalhe com atributos, descrição e a **árvore de receita** (de que itens ele é feito e em que itens ele vira), com o custo de cada passo. Só itens compráveis no Summoner's Rift.
2. **Runas:** as 5 árvores com cada runa, ícone e descrição, para consulta.
3. **Feitiços de invocador:** lista com recarga e descrição, filtrada pelo modo clássico (`modes` contém `CLASSIC`: são 9).
4. **Atributos do campeão por nível:** no detalhe, vida, mana, armadura, resistência mágica, dano de ataque e velocidade de ataque do nível 1 ao 18, calculados com os campos base e por nível. Também a dica de alcance (corpo a corpo ou à distância).
5. **Busca e filtros na lista de campeões:** por nome, classe, dificuldade e recurso. Inclui favoritos, guardados só no aparelho.
6. **Comparar dois campeões:** atributos e notas lado a lado.
7. **Galeria de skins em tela cheia:** a arte completa (splash) de cada skin, com o nome.
8. **Glossário de filas e modos:** a partir das constantes do jogo. Ganha valor de verdade junto com o histórico de partidas.

### Fase B: com chave, através de um backend do Wardex
Precisa de um serviço pequeno (ex.: Cloudflare Workers, Cloud Run ou uma função serverless) que guarde a chave, respeite os limites e faça cache, e de uma chave pessoal (enquanto o app não for público) ou de produção.

1. **Perfil do jogador pelo Riot ID:** o usuário digita `nome#tag` e o servidor. O app mostra o ícone e o nível, o elo em cada fila (tier, divisão, PDL e vitórias e derrotas, com o emblema) e os campeões com mais maestria.
2. **Histórico de partidas:** lista das últimas partidas (campeão, resultado, abates/mortes/assistências, itens, duração e fila), com filtro por fila.
3. **Detalhe da partida:** os 10 jogadores com itens, runas, dano, ouro, visão e tropas, os banimentos e os objetivos de cada time.
4. **Linha do tempo da partida:** gráfico da diferença de ouro entre os times minuto a minuto, a ordem de compra de itens e a ordem em que as habilidades foram evoluídas pelo jogador.
5. **Estatísticas do jogador:** médias das últimas partidas por campeão e por função (KDA, tropas por minuto, dano por minuto, visão por minuto, participação em abates), a partir dos campos de `challenges`. É o caso aprovado "ferramenta de treino com o próprio histórico".
6. **Partida em andamento:** se o jogador está em partida, mostra os campeões, runas, feitiços e banimentos dos dois times, e o elo de cada um. Jogadores anônimos aparecem sem identificação, como a regra exige.
7. **Rotação gratuita da semana**, destacada na lista de campeões.
8. **Status dos servidores:** aviso de manutenção ou incidente no servidor do jogador.
9. **Desafios:** progresso do jogador nos desafios, com percentil, e o ranking dos melhores.
10. **Clash:** próximos torneios e o time em que o jogador está inscrito.
11. **Ranking da fila ranqueada:** Challenger, Grão-Mestre e Mestre do servidor (caso aprovado: "rankings oficiais").
12. **Ordenação por popularidade:** a análise de [docs/PLANEJAMENTO.md](PLANEJAMENTO.md) (taxa de escolha calculada por um job a partir de partidas ranqueadas) se encaixa no caso aprovado "estatísticas agregadas sem jogadores específicos" e usa o mesmo backend.

### Fase C: com login Riot (RSO, chave de produção)
1. **"Minha conta":** o app abre direto no perfil do jogador, sem digitar o Riot ID.
2. **Partidas personalizadas** do próprio jogador (só com RSO ou autorização dele).
3. **Arquivos de replay** das partidas do jogador.

### O que não fazer
- calculadora de MMR ou previsão de elo;
- taxa de vitória de aumentos e itens da Arena;
- revelar jogadores em modo anônimo ou ligar contas escondidas;
- acompanhar recargas ou qualquer dado que o jogador não veria no jogo;
- recomendações que decidem pelo jogador (ex.: "compre este item agora" automático) em vez de apresentar opções;
- funcionalidades baseadas na LCU ou na API local do jogo, que não chegam ao celular ou não têm suporte.

## 4. Recomendação de ordem

1. **Fase A primeiro.** Itens, runas, feitiços e atributos por nível usam a mesma fonte, o mesmo cache e o mesmo idioma que o app já tem, sem custo de servidor nem aprovação. Sugestão: catálogo de itens (com a árvore de receita), depois atributos por nível no detalhe e, por fim, runas e feitiços.
2. **Preparar a Fase B em paralelo:**
   - criar a chave pessoal no portal;
   - escolher onde o backend roda;
   - definir o contrato entre app e backend (o app nunca chama `api.riotgames.com` direto).
   - O primeiro recurso seria o perfil pelo Riot ID, que é a base de histórico, estatísticas e partida em andamento.
3. **Antes de publicar o app:** registrar o produto, incluir o aviso legal e pedir a chave de produção com o protótipo da Fase B funcionando.
4. **Fase C** depois da chave de produção aprovada.
