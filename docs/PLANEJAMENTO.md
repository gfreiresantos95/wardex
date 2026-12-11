# Planejamento

Este documento divide o desenvolvimento do app em etapas e tarefas pequenas. Cada tarefa vira uma branch `feature/*` (ou `chore/*`, `docs/*`) a partir da `develop`, com um PR de volta para a `develop`. Ao final de cada etapa, a seção **Documentação** do README recebe um resumo do que foi feito e das decisões tomadas.

## Visão geral da solução

```
Data Dragon (CDN da Riot) ──► Retrofit/serialização ──► Repository ──► Room (cache offline)
                                                            │
                                                            ▼
                                     Paging 3 (paginação local sobre o Room)
                                                            │
                                                            ▼
                                          ViewModel (StateFlow / PagingData)
                                                            │
                                                            ▼
                                    Compose: carrossel (5) + lista vertical infinita
```

- **Fonte de dados:** Data Dragon (`versions.json` e `champion.json`). É pública e não exige API key.
- **Paginação:** o `champion.json` traz todos os campeões de uma vez. A lista inteira é salva no Room e o Paging 3 pagina a partir do banco. Isso atende ao scroll infinito e ao uso offline ao mesmo tempo.
- **Carrossel x lista:** os campeões são exibidos na ordem em que vêm da API. O carrossel mostra os 5 primeiros e a lista começa no 6º, então nenhum campeão se repete. O campo `data` do `champion.json` é um objeto JSON (um mapa), então a posição de cada campeão precisa ser guardada no Room para preservar essa ordem.
- **Idioma:** dados em `pt_BR` fixo.
- **Atualização:** a versão do patch (`versions.json`) é guardada junto com o cache. Os dados só são baixados de novo quando sai um patch novo.

## Stack

| Tema | Escolha | Observação |
|------|---------|------------|
| UI | Jetpack Compose + Material 3 | Já configurado no template |
| Arquitetura | MVVM + camadas `data` / `domain` / `ui` | Clean Architecture enxuta, módulo único (modularização na versão 3) |
| Assincronia | Coroutines + Flow | Substitui a opção RxJava |
| Injeção de dependência | Hilt | Integração nativa com ViewModel e Compose |
| Rede | Retrofit + OkHttp + kotlinx.serialization | |
| Cache de dados | Room | Base do modo offline |
| Paginação | Paging 3 (`paging-compose`) | |
| Navegação | Navigation Compose (rotas tipadas) | Desde a Etapa 10 (tela de detalhe) |
| Imagens | Coil 3 | Cache em memória e em disco |
| Testes | JUnit, MockK, Turbine, kotlinx-coroutines-test, MockWebServer, Robolectric, Compose UI Test | Robolectric roda Room e Android na JVM, sem emulador |
| Qualidade | Android Lint + detekt (com regras de formatação e de Compose) | Ver decisão 4 |
| CI | GitHub Actions (build, testes, lint) | |

## Etapas

### Etapa 0: preparação ✅
- [x] Criar o projeto Android (template Compose)
- [x] Gerar o `CLAUDE.md` com o contexto do projeto
- [x] Revisar o `.gitignore`
- [x] Commit inicial na `develop`

### Etapa 1: planejamento e requisitos ✅
- [x] Escrever este plano (`docs/PLANEJAMENTO.md`)
- [x] Preencher as colunas de novos requisitos e diferenciais no README
- [x] Fechar as decisões em aberto (ver [Decisões](#decisões))

### Etapa 2: fundação técnica ✅
- [x] Adicionar as dependências da stack ao `libs.versions.toml`
- [x] Configurar o Hilt (`Application`, `@AndroidEntryPoint`)
- [x] Criar a estrutura de pacotes: `di` e `ui` criados; `data` e `domain` nascem na Etapa 3, junto com o primeiro código (o git não versiona pastas vazias)
- [x] Configurar o detekt (`detekt.yml`, regras de formatação e de Compose) e integrá-lo ao `check`
- [x] Criar o pipeline de CI no GitHub Actions (build, testes unitários, Android Lint, detekt)

### Etapa 3: camada de rede ✅
- [x] Criar o cliente do Data Dragon (`versions.json`, `champion.json` em `pt_BR`)
- [x] Criar os DTOs e os mappers DTO → modelo de domínio
- [x] Montar as URLs de imagem (ícone, splash, loading)
- [x] Testes com MockWebServer (sucesso, ordem da API, erro HTTP, JSON inválido e falha de conexão)

### Etapa 4: cache offline ✅
- [x] Criar a entidade e o DAO do Room para os campeões (com a posição original da API) e a versão do patch
- [x] Implementar o repository offline-first: lê do banco e atualiza da rede quando a versão muda
- [x] Testes do repository e do DAO (Robolectric + Room em memória)

### Etapa 5: paginação ✅
- [x] Criar o `PagingSource` do Room começando depois dos 5 do carrossel
- [x] Criar o caso de uso que expõe o carrossel (5 itens) e a lista paginada
- [x] Testes garantindo que nenhum campeão aparece nos dois

### Etapa 6: tela principal ✅
- [x] Carrossel superior com 5 campeões (`HorizontalPager`)
- [x] Lista vertical com scroll infinito (`LazyVerticalGrid` adaptativa + `collectAsLazyPagingItems`)
- [x] Card do campeão: ícone, nome, título, classes (traduzidas) e dificuldade
- [x] Estados de carregamento, erro (com "tentar novamente"), lista vazia e offline (snackbar sobre os dados salvos) + pull-to-refresh
- [x] Layout que se adapta a telas pequenas e grandes e a fontes aumentadas
- [x] Testes do ViewModel e testes de UI do Compose (Robolectric, rodam na CI)

### Etapa 7: acabamento ✅
- [x] Revisar acessibilidade (content descriptions, contraste)
- [x] Ícone e nome do app
- [x] README final da versão 1: screenshots, bibliotecas e versões, roadmap e melhorias
- [x] Tema próprio (azul-marinho e dourado) com contraste verificado por teste nos modos claro e escuro

### Etapa 8: previews e estabilidade da CI ✅
- [x] Previews de todas as telas e componentes nos modos claro e escuro (`@PreviewThemes`)
- [x] Previews da tela principal em todos os estados, também com fonte em 200% e em tablet (`@PreviewScreens`)
- [x] Dados de exemplo e placeholder de imagem para as previews (`ui/preview`)
- [x] CI: salvar o cache do Gradle na `develop`, repetir downloads que falham e baixar do espelho do Maven Central mantido pelo Google (HTTP 429 do Maven Central)

### Etapa 9: continuação no Wardex ✅
- [x] Criar o repositório Wardex (template Compose, `.gitignore`, commit inicial na `main` e branch `develop`)
- [x] Trazer código, testes, schema, detekt, CI e documentação do desafio-mobile-android
- [x] Trocar a identidade do app: pacote `com.gabrielfreire.wardex`, nome "Wardex", classes `Wardex*` e ícone com "W"
- [x] Reativar o Dependabot
- [x] Configurar o repositório no GitHub como no anterior (`develop` padrão e protegida, branches apagadas após o merge, Wiki/Projects/Issues desligados)
- [x] Gerar a imagem do ícone novo para o README (`docs/images/icone.png`)
- [x] Conferir que `./gradlew check assembleDebug` passa (39 testes)

As etapas 0 a 8 foram feitas no repositório anterior; a numeração continua a partir delas.

### Etapa 11: idioma dos dados ✅
- [x] Confirmar na API: o idioma é um trecho do caminho, com 28 códigos listados em `cdn/languages.json`
- [x] Escolher o código do Data Dragon mais próximo do idioma do aparelho, com inglês como alternativa
- [x] Guardar o idioma junto com o cache (migração automática 2 → 3) e baixar de novo quando ele mudar
- [x] Atualizar os dados quando o idioma do aparelho muda com o app aberto
- [x] Testes do mapeamento de idiomas, rede, repository, migração e ViewModel

### Etapa 10: tela de detalhe ✅
- [x] Endpoint `champion/{id}.json`, DTOs e mapper para o modelo `ChampionDetail` (história, atributos, passiva e habilidades, skins e dicas)
- [x] Cache dos detalhes no Room (tabela `champion_details`, migração automática 1 → 2) com teste de migração
- [x] Navigation Compose com rotas tipadas: carrossel e lista abrem o detalhe
- [x] Tela de detalhe com carregamento, erro com "tentar novamente" e previews
- [x] Testes de rede, repository, migração, ViewModel e UI

### Etapa 12: tela inicial e slogan ✅
- [x] Slogan "Visão total, na palma da mão." no app (`app_slogan`) e no README
- [x] Tela inicial (`ui/home`) com logo, slogan, patch dos dados, atalhos para as seções e aviso legal da Riot
- [x] Seção de campeões em `ui/champions`, aberta pela tela inicial, com botão de voltar
- [x] Atualização em segundo plano na tela inicial, com o repository rodando uma atualização de cada vez
- [x] Testes do ViewModel e da interface da tela inicial e do repository

### Etapa 13: catálogo de itens ✅
- [x] `item.json` do Data Dragon: DTOs e conversão para `Item`, só com os itens da loja do Summoner's Rift
- [x] Categorias deduzidas pela receita (iniciais, básicos, épicos, lendários) e pelas tags (botas, consumíveis)
- [x] Cache no Room (tabelas `items` e `dataset_info`, migração automática 3 → 4), com patch e idioma
- [x] Catálogo com busca e filtro por categoria; detalhe com atributos, efeitos, árvore de receita e evoluções
- [x] Cartão "Itens" ativo na tela inicial, com atualização em segundo plano
- [x] Testes de conversão, rede, repository, migração, busca, receita, ViewModels e interface

### Etapa 14: busca de campeões ✅
- [x] Busca por nome ou título e filtro por classe na seção de campeões, filtrando em memória a lista salva
- [x] Sem busca nem filtro, a tela mantém o carrossel e a lista infinita
- [x] Campo de busca compartilhado com os itens (`SearchField`) e normalização de texto única no domínio
- [x] Ícone do primeiro item da API como fundo do cartão "Itens" da tela inicial
- [x] Testes do domínio, do ViewModel e da interface

## Decisões

1. **Ordenação e critério do carrossel:** na versão 1, os campeões aparecem na ordem em que vêm da API. Na versão 2, a ordenação será alterada com base em análises (ver [Ordenação por popularidade](#ordenação-por-popularidade-análise-decisão-pendente)).
2. **Idioma dos dados:** na versão 1, `pt_BR` fixo. Na versão 2 (Etapa 11), os dados seguem o idioma do aparelho; ver decisão 9.
3. **Tela de detalhe:** feita na versão 2 (Etapa 10; ver decisão 8).
4. **Lint: detekt.** Além do Android Lint, que já vem com o AGP e cobre problemas específicos do Android, o projeto usa o detekt com:
   - o rule set `detekt-formatting`, que roda as regras do ktlint e garante um estilo de formatação único;
   - as [Compose Rules](https://mrmans0n.github.io/compose-rules/), que verificam boas práticas de Compose (parâmetro `modifier`, estado, nomes de composables).

   **Por quê:** o ktlint cuida só de formatação. O detekt cobre a formatação e também faz análise estática: complexidade, funções e classes longas, código morto e más práticas com coroutines. Como boa parte do código será escrita por um agente, essas regras funcionam como uma revisão automática que barra problemas antes do PR.

   **Verificação (Etapa 2):** o detekt 1.23.8, última versão estável, funciona com Kotlin 2.4 e AGP 9, então a decisão foi mantida. As versões mais novas das Compose Rules (0.5+) exigem o detekt 2.0, ainda em alfa. Por isso o projeto usa as Compose Rules 0.4.28, a última compatível com o detekt estável. Quando o detekt 2.0 for estável, os dois devem ser atualizados juntos.
5. **Modularização:** fica para a versão 3, depois que tudo estiver finalizado. Até lá, o projeto usa um módulo único organizado por pacotes.
6. **Tema e ícone (Etapa 7):** paleta própria em azul-marinho e dourado, inspirada no jogo, **sem cores dinâmicas** (Material You). Com elas, o app mudaria de cor conforme o papel de parede de cada aparelho e perderia a identidade.
   - **Modo escuro:** fundo azul-marinho com o dourado como cor principal.
   - **Modo claro:** o dourado claro não tem contraste sobre fundo claro (cerca de 2:1). Por isso o azul-marinho vira a cor principal, e o dourado aparece escurecido ou como fundo das etiquetas.
   - **Contraste:** um teste unitário (`ColorContrastTest`) calcula o contraste dos pares de cores usados na tela nos dois modos e falha se algum ficar abaixo da WCAG AA (4,5:1 para texto e 3:1 para elementos gráficos). Assim, uma mudança futura na paleta não piora a legibilidade sem que a CI perceba.
   - **Ícone:** letra "W" dourada dentro de um anel, sobre fundo azul-marinho (no Champions era um "C"; ver decisão 7). É adaptativo e tem versão monocromática (ícones temáticos do Android 13+). Para Android 7 (API 24 e 25), que não tem ícone adaptativo, há uma versão vetorial no lugar dos PNGs por densidade.
7. **Continuação no Wardex (Etapa 9):** o [desafio-mobile-android](https://github.com/gfreiresantos95/desafio-mobile-android) foi encerrado na versão 1 e arquivado, e o app segue neste repositório com o nome Wardex. Mudou só a identidade do app (pacote `com.gabrielfreire.wardex`, nome, classes `Wardex*`, banco `wardex.db` e ícone com "W"). Os nomes do domínio (`Champion`, `ChampionRepository`, tabela `champions`) foram mantidos, porque descrevem os dados e não o app.
8. **Cache dos detalhes (Etapa 10):** os detalhes de cada campeão são baixados quando a tela é aberta e guardados no Room como o JSON que veio da API, com a versão do patch. Guardar o JSON evita uma tabela para cada parte (habilidades, skins, dicas) e as migrações que viriam com elas; a conversão para o domínio acontece na leitura, e um JSON que não abre mais é baixado de novo. Os detalhes seguem a versão da lista salva, para as duas telas mostrarem o mesmo patch, e são apagados quando a lista é trocada por um patch novo.
9. **Idioma dos dados (Etapa 11):** os dados seguem o idioma do aparelho, sem configuração no app. O Data Dragon recebe o idioma no caminho da URL e tem 28 traduções; o app escolhe a mais próxima: o código exato (ex.: `en_GB`), senão a variante padrão do idioma (`pt-PT` → `pt_BR`, `en-CA` → `en_US`), com espanhol fora da Espanha em `es_MX` e chinês tradicional em `zh_TW`. Idiomas sem tradução usam `en_US`, a língua original dos dados. O idioma fica salvo com o cache: os caches da versão anterior do banco são marcados como `pt_BR` na migração, então quem usa o aparelho em português não baixa nada de novo. Os detalhes seguem o idioma da lista e são apagados quando ela é trocada. A interface do app continua em português; traduzi-la é uma melhoria futura.
10. **Tela inicial como menu (Etapa 12):** o app abre numa tela que apresenta as seções, em vez de abrir direto na lista de campeões, porque a versão 2 passa a cobrir itens, runas e feitiços (Fase A da [análise dos dados da Riot](ANALISE-DADOS-RIOT.md)). Um menu de cartões numa só tela foi escolhido no lugar de uma barra de navegação inferior: com poucas seções, e várias ainda por fazer, a barra teria abas vazias, e os cartões mostram o conteúdo de cada seção (arte, quantidade, "Em breve"). Se o número de seções crescer, a barra inferior pode ser revista. A tela inicial também mostra o patch dos dados e o aviso legal da Riot.
11. **Dados além dos campeões (Etapa 13):** cada conjunto de dados (itens agora; runas e feitiços depois) tem o próprio repository, a própria tabela e uma linha em `dataset_info` com o patch e o idioma em que foi baixado. Assim cada seção baixa só o que usa e falha sozinha: um erro ao baixar os itens não impede a lista de campeões. Os campeões continuam no `cache_info`, que já existia; migrá-los para o `dataset_info` não traria ganho agora. Os itens não usam paginação, porque são cerca de 210 e a busca precisa de todos.

## Ordenação por popularidade (análise, decisão pendente)

**Pergunta:** a API permite saber quais campeões são os mais usados, para ordenar o carrossel e a lista?

**Data Dragon:** não. Ele só tem dados estáticos do jogo. Nenhum campo mede uso: a ordem de `champion.json` é alfabética pelo id, o `key` é um número interno e o `info` traz notas fixas de ataque, defesa, magia e dificuldade.

**API da Riot (exige chave):** também não há um endpoint com taxa de escolha, vitória ou banimento agregada. O que existe são dados por jogador e por partida:
- `match-v5`: os detalhes de cada partida trazem o campeão de cada participante e se ele venceu; somando muitas partidas, dá para calcular a taxa de escolha (e a de vitória).
- `league-v4`: lista os jogadores de cada fila e divisão (ex.: Challenger), que servem de ponto de partida para buscar as partidas.
- `champion-mastery-v4`: pontos de maestria de um jogador em cada campeão (mede o uso de um jogador, não do jogo todo).
- `champion-v3`: só a rotação semanal de campeões gratuitos.

**Restrições da Riot:** a chave não pode ir dentro do app ("Your API key may not be included in your code, especially if you plan on distributing a binary"). A chave de desenvolvimento expira a cada 24 horas, a pessoal (20 requisições/s e 100 a cada 2 min) não pode ser usada em produto público, e a de produção exige aprovação com um protótipo. Sites de estatística (op.gg, u.gg, lolalytics) não têm API pública, e copiar os dados deles fere os termos de uso.

**Opções:**
1. **Taxa de escolha calculada por um job próprio (recomendada):** um workflow agendado no GitHub Actions, com a chave guardada nos secrets, busca partidas ranqueadas recentes (via `league-v4` + `match-v5`), conta quantas vezes cada campeão foi escolhido e publica um JSON pequeno (ex.: no GitHub Pages) com o ranking por patch. O app baixa esse JSON junto com os dados e o guarda no Room. Mede uso real e mantém a chave fora do app; exige uma chave pessoal (enquanto o app não for público) ou de produção, e uma amostra razoável (alguns milhares de partidas) dentro do limite de requisições.
2. **Maestria agregada:** somar a maestria dos melhores jogadores por campeão. Mais barato, mas mede tempo acumulado de jogo, não o uso atual.
3. **Indicadores sem chave:** usar algo que já vem no Data Dragon, como o número de skins (a Riot lança mais skins para campeões populares) ou a rotação gratuita. Funciona hoje, mas é uma aproximação, e não uma medida de uso.

A escolha depende de criar a chave na Riot e de onde o job vai rodar. Até lá, a ordem continua a da API.

## Melhorias futuras (fora do roadmap)

- Atualizar AGP, Compose BOM e Kotlin 2.5 juntos quando o Hilt suportar metadata 2.5
- Migrar para o detekt 2.0 e as Compose Rules 0.6+ quando o detekt 2.0 for estável
- Testes de screenshot (por exemplo, Roborazzi) para detectar mudanças visuais nos modos claro e escuro
- Fonte própria nos títulos, para aproximar ainda mais a identidade do jogo
- Traduzir a interface do app (hoje só em português) para os idiomas em que os dados já chegam

## Roadmap

### Versão 1 (etapas 0 a 9): concluída
App com a tela principal (carrossel + lista infinita), cache offline e dados em `pt_BR`, na ordem da API. As etapas 0 a 8 foram feitas no desafio-mobile-android, e a etapa 9 trouxe o app para o Wardex.

### Versão 2 (em andamento)
- ~~Tela de detalhe do campeão (lore, habilidades e skins via `champion/{id}.json`), com Navigation Compose~~ (Etapa 10)
- Ordenação do carrossel e da lista com base em análises
- ~~Idioma dos dados seguindo o idioma do aparelho~~ (Etapa 11)
- ~~Tela inicial com atalhos para as seções e slogan~~ (Etapa 12)
- Fase A da [análise dos dados da Riot](ANALISE-DADOS-RIOT.md) (dados do Data Dragon, sem chave): ~~catálogo de itens~~ (Etapa 13), runas, feitiços de invocador, atributos por nível, ~~busca e filtro por classe na lista de campeões~~ (Etapa 14; faltam favoritos), comparação e galeria de skins

### Versão 3
- Modularização do projeto (por camada e/ou por feature)
