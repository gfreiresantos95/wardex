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

### Etapa 10: tela de detalhe ✅
- [x] Endpoint `champion/{id}.json`, DTOs e mapper para o modelo `ChampionDetail` (história, atributos, passiva e habilidades, skins e dicas)
- [x] Cache dos detalhes no Room (tabela `champion_details`, migração automática 1 → 2) com teste de migração
- [x] Navigation Compose com rotas tipadas: carrossel e lista abrem o detalhe
- [x] Tela de detalhe com carregamento, erro com "tentar novamente" e previews
- [x] Testes de rede, repository, migração, ViewModel e UI

## Decisões

1. **Ordenação e critério do carrossel:** na versão 1, os campeões aparecem na ordem em que vêm da API. Na versão 2, a ordenação será alterada com base em análises.
2. **Idioma dos dados:** na versão 1, `pt_BR` fixo. Na versão 2, essa funcionalidade será atualizada.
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

## Melhorias futuras (fora do roadmap)

- Atualizar AGP, Compose BOM e Kotlin 2.5 juntos quando o Hilt suportar metadata 2.5
- Migrar para o detekt 2.0 e as Compose Rules 0.6+ quando o detekt 2.0 for estável
- Testes de screenshot (por exemplo, Roborazzi) para detectar mudanças visuais nos modos claro e escuro
- Fonte própria nos títulos, para aproximar ainda mais a identidade do jogo

## Roadmap

### Versão 1 (etapas 0 a 9): concluída
App com a tela principal (carrossel + lista infinita), cache offline e dados em `pt_BR`, na ordem da API. As etapas 0 a 8 foram feitas no desafio-mobile-android, e a etapa 9 trouxe o app para o Wardex.

### Versão 2 (em andamento)
- ~~Tela de detalhe do campeão (lore, habilidades e skins via `champion/{id}.json`), com Navigation Compose~~ (Etapa 10)
- Ordenação do carrossel e da lista com base em análises
- Idioma dos dados atualizado (configurável ou seguindo o idioma do aparelho)

### Versão 3
- Modularização do projeto (por camada e/ou por feature)
