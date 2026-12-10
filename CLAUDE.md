# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Contexto do projeto

Projeto pessoal de estudo de **desenvolvimento agêntico com Claude Code**: um app Android com informações de **League of Legends** (campeões e, em seguida, itens, runas e feitiços) a partir dos dados da Riot Games. Slogan: **"Visão total, na palma da mão."** (`app_slogan` em `strings.xml`). O Wardex é a continuação do repositório [desafio-mobile-android](https://github.com/gfreiresantos95/desafio-mobile-android) (app "Champions"), que nasceu de um desafio técnico de processo seletivo (o original usava a Marvel API, descontinuada) e foi encerrado e arquivado na versão 1.

Estado atual: a **versão 1** foi trazida do repositório anterior com o nome novo (pacote `com.gabrielfreire.wardex`, app "Wardex", ícone com a letra "W") e cumpre todos os requisitos do desafio: tela principal com carrossel, lista infinita, cache offline, tema e ícone próprios e previews de todas as telas e componentes. A **versão 2** está em andamento: a tela de detalhe, o idioma dos dados seguindo o do aparelho e a tela inicial com atalhos para as seções já existem. A **Fase A** do `docs/ANALISE-DADOS-RIOT.md` (dados do Data Dragon, sem chave) está em andamento: o catálogo de itens e a busca de campeões existem; faltam runas, feitiços de invocador e atributos por nível. A ordenação segue pendente (seção **Ordenação por popularidade** do `docs/PLANEJAMENTO.md`).

### Requisitos

O `README.md` é a fonte da verdade. Ele compara os requisitos e diferenciais **antigos** (do desafio de 2020) com os **novos**, que prevalecem: Compose, MVVM com camadas `data`/`domain`/`ui`, Coroutines + Flow, Hilt, Room (offline-first), Paging 3, Coil 3, Android Lint + detekt e CI no GitHub Actions.

### Escopo por versão

- **Versão 1 (concluída):** só a tela principal. Campeões na **ordem em que vêm da API**, dados em `pt_BR` fixo, **módulo único** `:app`.
- **Versão 2 (em andamento):** tela de detalhe com Navigation Compose (feita), idioma dos dados seguindo o do aparelho (feito), tela inicial com atalhos (feita), Fase A da análise dos dados da Riot e ordenação baseada em análises.
- **Versão 3:** modularização. Até lá, não crie novos módulos Gradle.

Itens obrigatórios do desafio, hoje cumpridos pela seção de campeões (a tela inicial do app virou um menu de seções na Etapa 12):
- Carrossel superior com **5** campeões
- Lista **vertical** abaixo com os campeões seguintes, **sem repetir** os do carrossel
- Scroll infinito
- Informações exibidas ficam a critério (nome, título, descrição, imagens etc.)

### Fonte de dados

Portal da Riot: https://developer.riotgames.com/docs/portal. Os dados estáticos de campeões vêm do **Data Dragon** (CDN pública, sem API key):
- `https://ddragon.leagueoflegends.com/api/versions.json` → versão mais recente do patch
- `https://ddragon.leagueoflegends.com/cdn/{version}/data/{idioma}/champion.json` → todos os campeões; `champion/{id}.json` traz os detalhes. O idioma é um trecho do caminho, com os 28 códigos de `cdn/languages.json` (um código fora da lista responde 403)
- Imagens: `cdn/{version}/img/champion/{id}.png` (ícone), `cdn/img/champion/splash/{id}_0.jpg` e `cdn/img/champion/loading/{id}_0.jpg`

O `champion.json` retorna a lista inteira de uma vez, sem paginação no servidor: o scroll infinito pagina localmente a partir do cache no Room. O campo `data` é um objeto JSON (mapa), então guarde a posição original de cada campeão para preservar a ordem da API. Só as APIs autenticadas da Riot exigem `X-Riot-Token`; se forem usadas, a chave vai em `local.properties` (exposta via `BuildConfig`), nunca no código.

### Outros pontos

- Projeto pessoal e acadêmico, sem relação com a empresa do desafio original: não use o nome nem a marca dessa empresa no código, nas strings ou nos recursos do app.
- Branches: `develop` é a branch padrão e é **protegida**: só recebe mudanças por PR (branch `feature/*`, `chore/*` ou `docs/*` criada a partir dela) com a CI passando, e as branches são apagadas após o merge. A `main` não é usada no dia a dia. Wiki, Projects e Issues estão desligados: o projeto é mantido só pelo autor.
- Dependabot ativo (`.github/dependabot.yml`), abrindo PRs para a `develop`. Ele ignora Kotlin 2.5+ e detekt 2.0/Compose Rules 0.5+ (ver Stack e build). Código sob licença MIT (`LICENSE`).
- O plano de etapas, a stack e as decisões (com justificativas) estão em `docs/PLANEJAMENTO.md`, e a seção **Documentação** do README registra cada etapa em um "Passo N" (o que foi feito, como e por quê). Ao fechar uma etapa, atualize os três (plano, README e este arquivo).
- O README antigo pedia minSdk 21; o projeto usa `minSdk = 24` (mínimo das versões atuais do Compose/AGP).

## Stack e build

- Módulo único `:app`, pacote `com.gabrielfreire.wardex`, UI em **Jetpack Compose** + Material 3 (tema em `ui/theme/`).
- Pacotes por camada: `data` (rede, Room, repositórios), `domain` (modelos e casos de uso), `ui` (telas, ViewModels, tema) e `di` (módulos Hilt). Crie cada pacote quando houver código para ele.
- **Hilt**: `WardexApplication` (`@HiltAndroidApp`) e `MainActivity` (`@AndroidEntryPoint`). Use o dispatcher `@IoDispatcher` (`di/DispatchersModule.kt`) em vez de `Dispatchers.IO` direto, para poder trocá-lo nos testes. Processadores de anotação (Hilt, Room) usam **KSP**, não kapt.
- **Idioma dos dados:** segue o idioma do aparelho. `DataDragonLanguages.forLocale` escolhe o código do Data Dragon mais próximo (país sem tradução própria usa a variante padrão do idioma; espanhol fora da Espanha usa `es_MX`; chinês tradicional usa `zh_TW`; idioma sem tradução usa `en_US`). O repository lê o idioma pelo `DataLanguageProvider` (injetado; nos testes é uma lambda). Os textos da interface continuam só em pt-BR (`res/values`); as classes dos campeões vêm sempre em inglês da API e são traduzidas pelo app.
- **Rede** (`data/remote`): `DataDragonApi` (Retrofit) → `ChampionRemoteDataSource` (campeões e itens), que converte toda falha em `RemoteError` (`Network`, `Http(code)`, `InvalidResponse`). As camadas de cima tratam só `RemoteError`, nunca exceções do Retrofit ou do OkHttp. Os DTOs ficam em `data/remote/dto` e só saem da camada `data` convertidos para `domain.model.Champion`. URLs de imagem são montadas em `DataDragonImageUrls`.
- **Cache** (`data/local`): Room (`WardexDatabase`, arquivo `wardex.db`) com as tabelas `champions` (coluna `position` = ordem da API; sempre ordene por ela), `cache_info` (versão do patch e idioma dos dados, linha única) e `champion_details` (JSON do `ChampionDetailDto` como veio da API, com a versão em que foi baixado; convertido para o domínio na leitura). Grave a lista sempre pelo `ChampionDao.replaceAll`, que troca campeões, versão e idioma em uma única transação e apaga os detalhes, que ficam de outra versão ou idioma. Itens ficam em `items` (coluna `position` = ordem da loja) e o patch e o idioma deles em `dataset_info` (uma linha por conjunto de dados, chave em `DatasetInfoEntity`); grave pelo `ItemDao.replaceAll`. Os próximos conjuntos (runas, feitiços) seguem o mesmo modelo: tabela própria, linha própria no `dataset_info` e repository próprio (decisão 11 do plano). O schema é exportado em `app/schemas/`: ao mudar uma entidade, suba a `version` do banco, declare a migração (de preferência `AutoMigration`) e acrescente um caso ao `WardexDatabaseMigrationTest`. Esse teste cria o banco antigo com o SQL do schema exportado e abre com o Room atual; o `MigrationTestHelper` não serve porque lê os schemas dos assets, que o Robolectric não carrega.
- **Repository** (`domain/repository/ChampionRepository` → `data/repository/DefaultChampionRepository`): offline-first. A UI lê do Room, e `refresh()` consulta o `versions.json` e só baixa o `champion.json` quando o patch ou o idioma mudou ou o cache está vazio. O `refresh()` não lança exceção: retorna `RefreshResult` (`Updated`, `UpToDate`, `Failed(FailureReason)`), e uma falha nunca apaga o cache. O `refreshChampionDetail(id)` segue o mesmo contrato e baixa o detalhe na versão e no idioma da lista salva (não nos mais recentes), só quando ele não está salvo nessa versão.
- **Itens** (`domain/repository/ItemRepository` → `data/repository/DefaultItemRepository`): mesmo contrato do `ChampionRepository` (`refresh()` com `Mutex`, por patch e idioma). O `ItemMappers` filtra o `item.json` para a loja do Summoner's Rift (id de até 4 dígitos, comprável, `maps["11"]`, sem `requiredChampion`/`requiredAlly`/`hideFromAll`, sem nomes repetidos), deduz a `ItemCategory` pela receita e pelas tags, separa o bloco `<stats>` dos efeitos e limpa `from`/`into` de ids fora do catálogo. Busca (`filterBy`, sem acentos, também nos apelidos) e receita (`Item.recipe`) ficam no domínio.
- **Feed da tela de campeões** (`domain/usecase/GetChampionsFeedUseCase`): devolve `ChampionsFeed` com `carousel` (os primeiros `CAROUSEL_SIZE = 5`) e `list` (`PagingData`, `PAGE_SIZE = 20`, começando em `skip = CAROUSEL_SIZE`). A regra de "sem repetir" depende de os dois usarem a mesma constante. Não monte o carrossel ou a lista por fora do caso de uso. A paginação é local: o `PagingSource` do Room filtra por `position >= skip`, sem `RemoteMediator`, porque a API devolve tudo de uma vez.
- **Navegação** (`ui/navigation/WardexNavHost`): Navigation Compose com rotas tipadas (`@Serializable`): `HomeDestination` (tela inicial, destino de partida), `ChampionsDestination`, `ChampionDetailDestination(championId)`, `ItemsDestination` e `ItemDetailDestination(itemId)`. As telas recebem callbacks (`onSectionClick`, `onChampionClick`, `onBack`) e não conhecem o `NavController`. Os ViewModels de detalhe leem o id do `SavedStateHandle` pelas chaves `ARG_CHAMPION_ID`/`ARG_ITEM_ID` das rotas, que precisam ter o mesmo nome da propriedade.
- **Tela de detalhe** (`ui/detail`): `ChampionDetailRoute` → `ChampionDetailScreen` (stateless), com `ChampionDetailUiState` `Loading`/`Error`/`Content`. Com o detalhe salvo, abre offline. O mapper (`ChampionDetailMappers`) converte as descrições com marcação do jogo (`<br>`, `<magicDamage>`) em texto com `toPlainText()` e descarta skins com `parentSkin` (variações sem arte própria).
- **Componentes compartilhados** (`ui/components`): estados de tela cheia, `SearchField` (busca das listas), `RefreshErrorSnackbar`, `BackNavigationIcon` (botão de voltar da barra superior), `TagLabel`, `tagLabel()`, `capitalizedTitle()` e, em `DetailSections`, os blocos das telas de detalhe (`constrainedItem`, `section`, `sectionTitle` e `BulletList`).
- **Tela inicial** (`ui/home`): menu do app, com logo, slogan, patch dos dados salvos, um cartão por seção (`HomeSection`, com a arte do primeiro campeão e o ícone do primeiro item da API de fundo) e o aviso legal da Riot (obrigatório pelas políticas). Seções planejadas ficam com `isAvailable = false` e aparecem como "Em breve", sem toque; ao criar a tela de uma seção, ligue-a no `WardexNavHost` e marque-a como disponível. O `HomeViewModel` chama `refresh()` ao abrir, em segundo plano e sem mostrar erro (quem mostra erro é a tela da seção), e não tem estados de carregamento: a tela funciona sem cache.
- **Itens** (`ui/items` e `ui/items/detail`): catálogo com busca, filtro por categoria (`FilterChip`) e lista agrupada por categoria; estados iguais aos da tela de campeões. O detalhe lê do catálogo salvo (sem rede), então só tem `Loading`/`NotFound`/`Content`. Preços formatados em pt-BR por `formatGold`.
- **Tela de campeões** (`ui/champions`):
  - `ChampionsRoute` liga o `ChampionsViewModel` ao `ChampionsScreen`. O `ChampionsScreen` é stateless (recebe `ChampionsUiState`, `LazyPagingItems` e callbacks), e é ele que os testes de UI usam.
  - Trocar o idioma do aparelho com o app aberto recria a tela, mas não o ViewModel: as rotas da tela inicial e da de campeões informam o idioma a cada composição (`onDeviceLanguageChange`), e a mudança dispara um `refresh()`. O repository roda um `refresh()` de cada vez (`Mutex`), então as duas telas podem pedir ao mesmo tempo sem baixar tudo duas vezes.
  - O `ChampionsUiState` é `Loading`/`Error`/`Empty` só quando **não há cache**. Com cache, é sempre `Content`, e uma falha de atualização vira `refreshError` (snackbar), nunca tela de erro.
  - Componentes só dessa tela ficam em `ui/champions/components`. Todo texto visível vai em `res/values/strings.xml` (pt-BR). As classes dos campeões vêm em inglês da API e são traduzidas em `tagLabel()`.
  - **Busca:** campo de busca (nome ou título) e filtro por classe (`ChampionClasses`, nomes em inglês como na API). Com busca ou filtro ativo, `Content.searchResults` traz os campeões encontrados (filtrados em memória por `filterBy`, a partir de `observeChampions()`) e a tela os mostra sem carrossel nem paginação; nulo significa carrossel + lista paginada. A normalização de texto da busca (`normalizedForSearch`) é a mesma dos itens.
  - A lista usa `LazyVerticalGrid` com `GridCells.Adaptive`, para ter mais colunas em telas largas. Itens de largura total (títulos, carrossel) usam `fullWidthItem`.
- **Imagens:** só com `AsyncImage` do Coil. O `ImageLoader` vem do Hilt (`di/ImageModule`) e é registrado em `WardexApplication` (`SingletonImageLoader.Factory`), com cache em memória e disco e o mesmo `OkHttpClient` da API.
- **Tema** (`ui/theme`, `WardexTheme`): paleta azul-marinho e dourado, **sem cores dinâmicas** (decisão 6 do plano). Use sempre `MaterialTheme.colorScheme`, nunca cores fixas nos componentes (a exceção é o texto branco sobre o degradê das artes, no carrossel e nos cartões da tela inicial). Ao mudar a paleta, mantenha o `ColorContrastTest` passando (WCAG AA nos modos claro e escuro) e atualize `res/values/colors.xml` (`wardex_*`), usado pelo ícone e pelo fundo da janela (`Theme.Wardex`).
- **Ícones de interface:** vetores em `res/drawable` (ex.: `ic_arrow_back`, com `autoMirrored`), sem a biblioteca material-icons (`ic_search` e `ic_close` são cópias dos ícones do Material). O logo dentro do app é o `ic_wardex_logo` (o "W" com anel do ícone, recortado), pintado com a cor do tema.
- **Ícone do app:** letra "W" dourada dentro de um anel, adaptativo e vetorial (`drawable/ic_launcher_*`, `mipmap-anydpi-v26`), com versão vetorial para API 24 e 25 em `mipmap-anydpi`. Não há PNGs por densidade.
- **Previews:** todo composable público de UI tem preview privada no fim do próprio arquivo. Use `@PreviewThemes` (claro e escuro) em componentes e `@PreviewScreens` (mais fonte 200% e tablet) em telas, sempre dentro de `WardexPreview { }`, que aplica o tema e troca as imagens do Coil por um placeholder. Dados de exemplo ficam em `ui/preview/PreviewData`. Telas são pré-visualizadas pela versão stateless (ex.: `ChampionsScreen`, nunca `ChampionsRoute`), com estados via `PreviewParameterProvider` e a lista via `flowOf(PagingData.from(...))`. Ao criar uma anotação de preview nova, acrescente-a ao `ignoreAnnotated` do `UnusedPrivateMember` no `detekt.yml`.
- As Compose Rules do detekt exigem: parâmetro `modifier: Modifier = Modifier` em composables que emitem UI, callbacks no presente (`onRefresh`, não `onRefreshed`) e `rememberUpdatedState` para callbacks usados dentro de `LaunchedEffect`.
- Testes de ViewModel usam `testutil/MainDispatcherRule` e `testutil/FakeChampionRepository`. Testes de UI usam `createComposeRule()` com Robolectric e `PagingData.from(lista)`. Evite `asSnapshot()` em fluxos com `cachedIn(viewModelScope)`, porque ele trava; a paginação é testada em `GetChampionsFeedUseCaseTest`.
- Testes que usam Room rodam na JVM com **Robolectric** (`@RunWith(RobolectricTestRunner::class)` + `testutil/inMemoryDatabase()`), então também rodam na CI. Use `testutil/champion(id)` e `testutil/item(id)` para criar campeões e itens de teste, e `FakeItemRepository` nos testes de ViewModel de itens.
- Testes de rede usam `mockwebserver3` com fixtures em `app/src/test/resources/` (o `champion.json` de teste é um recorte da resposta real, fora de ordem alfabética para validar a ordem da API).
- **AGP 9.x** com Kotlin embutido: não há plugin `org.jetbrains.kotlin.android`. Não adicione esse plugin manualmente. A versão do Kotlin vem de `kotlin` no catálogo (via plugins `kotlin.compose`/`kotlin.serialization`).
- **Kotlin fixado em 2.4.x**: as libs atuais exigem pelo menos Kotlin 2.4, e o processador do Hilt 2.61 não lê metadata 2.5. Só suba para 2.5+ junto com uma versão do Hilt que suporte.
- Dependências e plugins centralizados no version catalog `gradle/libs.versions.toml` — adicione libs lá e referencie via `libs.*`.
- `compileSdk` 37.1 (exigido por Coil 3.7/Compose 1.13), `targetSdk` 37, Java 11, Gradle 9.5, configuration cache habilitado.
- **detekt 1.23.8** (última estável) com `detekt-formatting` e Compose Rules 0.4.28. Classes `@Dao` ficam fora da regra `TooManyFunctions` (uma função por query). Versões mais novas das Compose Rules exigem o detekt 2.0, ainda em alfa. Configuração em `config/detekt/detekt.yml`, aplicada no projeto raiz; o `check` do `:app` depende dele.
- CI: `.github/workflows/ci.yml` roda `./gradlew check assembleDebug` em push e PR para `main`/`develop`. O cache do Gradle é salvo em `main` e `develop` (o padrão do `setup-gradle` é só a branch padrão) para não baixar tudo do Maven Central a cada execução, o que já causou HTTP 429. Pelo mesmo motivo, o `settings.gradle.kts` usa primeiro o espelho do Maven Central mantido pelo Google (`maven-central.storage-download.googleapis.com`) e deixa o `mavenCentral()` como alternativa: não remova o espelho. Evite plugins publicados só no Gradle Plugin Portal (por isso o `foojay-resolver-convention` do template foi removido).
- Regras R8 ficam em `app/src/main/keepRules/` (convenção do AGP 9, não `proguard-rules.pro`); minificação está desligada no release.

## Comandos

Use `./gradlew` (Git Bash) ou `.\gradlew.bat` (PowerShell).

```bash
./gradlew assembleDebug                 # build do APK debug
./gradlew installDebug                  # instala no device/emulador conectado
./gradlew testDebugUnitTest             # testes unitários (JVM)
./gradlew testDebugUnitTest --tests "com.gabrielfreire.wardex.ui.home.HomeViewModelTest"            # uma classe
./gradlew testDebugUnitTest --tests "com.gabrielfreire.wardex.ui.theme.ColorContrastTest.modo*"     # testes pelo nome
./gradlew connectedDebugAndroidTest     # testes instrumentados (requer device/emulador; hoje não há nenhum)
./gradlew lintDebug                     # Android Lint
./gradlew detekt                        # detekt (formatação + análise estática + Compose Rules)
./gradlew detekt --auto-correct         # corrige automaticamente o que for de formatação
./gradlew check                         # testes unitários + Android Lint + detekt (o mesmo que a CI)
```

Rode `./gradlew check` antes de abrir um PR.

Todos os testes, inclusive os de UI do Compose, ficam em `app/src/test/` e rodam na JVM (Robolectric). `app/src/androidTest/` fica para testes que realmente precisem de aparelho.
