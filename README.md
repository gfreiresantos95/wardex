# Wardex

**Visão total, na palma da mão.**

> **Continuação do [desafio-mobile-android](https://github.com/gfreiresantos95/desafio-mobile-android).** O app "Champions" foi encerrado lá na versão 1 e segue aqui com o nome Wardex. A versão 1 foi trazida para este repositório como estava, e as próximas versões são desenvolvidas aqui.

## Sobre
O projeto nasceu de um desafio técnico usado em um processo seletivo para avaliar qualidade, arquitetura e organização de código no git. O objetivo era desenvolver um aplicativo Android nativo que mostrasse os personagens da Marvel. Hoje, uso o projeto para estudar desenvolvimento agêntico com o Claude Code.

Como a API da Marvel foi descontinuada, optei por usar os dados de League of Legends disponibilizados pela Riot Games. No lugar dos personagens da Marvel, o app mostra os campeões do jogo.

Mais informações: [Riot Games Developer Portal](https://developer.riotgames.com/docs/portal)

## Requisitos
Abaixo estão os requisitos básicos do desafio original. Como alguns deles estão desatualizados, a coluna da direita registra os requisitos atuais, para fins de comparação.

| Requisitos Antigos | Novos Requisitos |
|--------------------|------------------|
| Versão mínima do SDK: 21 | Versão mínima do SDK: 24 (mínimo das versões atuais do Jetpack Compose e do Android Gradle Plugin) |
| Tela deve ajustar em devices menores | Layout adaptável a telas pequenas e grandes e a fontes aumentadas |
| Utilizar Kotlin | Kotlin 2.4 |
| Boa arquitetura, pode ser (mvc, mvp, mvvm, clean etc) | MVVM com camadas `data` / `domain` / `ui` (Clean Architecture enxuta) |
| RxJava ou Coroutines | Coroutines + Flow |
| Testes unitários | Testes unitários (JUnit, MockK, Turbine, MockWebServer) e testes de UI do Compose |
| Cache de imagens | Coil 3, com cache em memória e em disco |
| Tratamentos de erros | Estados de carregamento, erro com "tentar novamente", lista vazia e offline |
| Padrão de Projeto e boas práticas de Orientação a Objetos | Repository, casos de uso e injeção de dependência; padrões verificados com Android Lint e detekt |
| Google AAC (Android Architecture Components) | Jetpack: ViewModel, Room e Paging 3 |

## Diferenciais
| Diferenciais Antigos | Novos Diferenciais |
|----------------------|--------------------|
| Construir layouts com Constraints | Interface em Jetpack Compose + Material 3 |
| Trabalhar offline (cache dos dados) | Cache offline-first com Room, atualizado quando sai um patch novo do jogo |
| Injeção de dependência (dagger, koin, kodein) | Hilt |
| — | CI com GitHub Actions (build, testes e lint) |

## Itens Obrigatórios
* Carrossel superior com 5 campeões
* Uma lista vertical abaixo do carrossel com os campeões seguintes, sem repetir
* Scroll infinito
* As informações exibidas ficam a critério, por exemplo: nome, descrição, imagens ou outras informações dos campeões

## Versão 1

### Capturas de tela
<img src="docs/images/icone.png" alt="Ícone do app: letra W dourada dentro de um anel, sobre fundo azul-marinho" width="320" />

### Como rodar
Requer o JDK 17 ou superior e o Android SDK com a plataforma 37.

```bash
./gradlew installDebug   # instala no aparelho ou emulador conectado
./gradlew check          # testes, Android Lint e detekt (o mesmo que a CI roda)
```

### Tecnologias
| Área | Bibliotecas e versões |
|------|-----------------------|
| Linguagem e build | Kotlin 2.4.21, Android Gradle Plugin 9.3.3, Gradle 9.5, KSP 2.3.15 |
| Interface | Jetpack Compose (BOM 2026.02.01), Material 3 |
| Arquitetura | ViewModel e Lifecycle 2.11.1, Coroutines 1.11.0 + Flow |
| Injeção de dependência | Hilt 2.61 |
| Rede | Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization 1.13.0 |
| Cache e paginação | Room 2.8.5, Paging 3.5.3 |
| Navegação | Navigation Compose 2.10.2 |
| Imagens | Coil 3.7.0 |
| Testes | JUnit 4, MockK 1.14.13, Turbine 1.2.1, MockWebServer, Robolectric 4.18.1, Compose UI Test |
| Qualidade | Android Lint, detekt 1.23.8 com ktlint (formatting) e Compose Rules 0.4.28, GitHub Actions |

### Próximos passos
A versão 1 cumpre todos os requisitos e diferenciais do desafio. As próximas versões estão detalhadas em [docs/PLANEJAMENTO.md](docs/PLANEJAMENTO.md):
- **Versão 2 (em andamento):** tela de detalhe do campeão (Passo 12), idioma dos dados seguindo o do aparelho (Passo 13), tela inicial com atalhos para as seções (Passo 14), a Fase A da [análise dos dados da Riot](docs/ANALISE-DADOS-RIOT.md) (catálogo de itens no Passo 15; faltam runas, feitiços e atributos por nível) e ordenação baseada em análises (em análise; ver [docs/PLANEJAMENTO.md](docs/PLANEJAMENTO.md#ordenação-por-popularidade-análise-decisão-pendente)).
- **Versão 3:** modularização do projeto.
- **Melhorias futuras:** atualizar AGP, Compose e Kotlin 2.5 juntos, migrar para o detekt 2.0 quando for estável e adicionar testes de screenshot.

## Documentação
Registro de cada etapa do desenvolvimento: o que foi feito, como e por quê. Os passos 0 a 10 foram feitos no repositório anterior, quando o app ainda se chamava "Champions" (pacote `com.gabrielfreire.champions`), e são mantidos como histórico.

### Passo 0: Preparação
- Projeto Android criado no Android Studio com o template *Empty Compose Activity* (Android Gradle Plugin 9, Kotlin 2.2, Material 3).
- `CLAUDE.md` gerado com o comando `/init` do Claude Code e ajustado com o contexto do projeto. Ele orienta as próximas sessões do agente.
- `.gitignore` revisado: ficam fora do repositório as saídas de build, configurações locais e da IDE, artefatos de release e arquivos com chaves.

### Passo 1: Planejamento
- O desenvolvimento foi dividido em etapas e tarefas no documento [docs/PLANEJAMENTO.md](docs/PLANEJAMENTO.md), que também traz a stack, as decisões e o roadmap.
- A fonte de dados escolhida é o **Data Dragon**, a CDN pública da Riot, que não exige chave de API. Como ele devolve todos os campeões de uma vez, o scroll infinito será feito com paginação local sobre um cache no banco de dados. O mesmo cache permite usar o app offline.
- Decisões da versão 1:
  - os campeões aparecem na ordem em que vêm da API;
  - os dados ficam em `pt_BR` fixo;
  - o código fica em um módulo único;
  - a análise estática usa **detekt** (com as regras de formatação do ktlint e as Compose Rules) além do Android Lint. O detekt foi escolhido porque, além de formatação, aponta complexidade e más práticas. Isso ajuda a revisar código escrito por um agente.
- Roadmap: a versão 2 traz a tela de detalhe, a ordenação baseada em análises e a atualização do idioma. A versão 3 traz a modularização.

### Passo 2: Fundação técnica
- **Dependências:** todas as bibliotecas da stack foram adicionadas ao version catalog (`gradle/libs.versions.toml`), nas versões estáveis mais recentes.
- **Kotlin 2.2 → 2.4:** as bibliotecas atuais foram compiladas com Kotlin 2.4/2.5, e o compilador 2.2 do template não conseguia lê-las. O Kotlin 2.5 também foi testado, mas o processador do Hilt ainda não o suporta. Por isso o projeto ficou no 2.4.21.
- **compileSdk 37.1:** exigido pelas versões atuais do Coil e do Compose.
- **Hilt:** configurado com `ChampionsApplication`, `MainActivity` como ponto de entrada e um módulo que fornece o dispatcher de I/O. Esse dispatcher é injetado para poder ser trocado nos testes.
- **detekt:** a versão estável 1.23.8 roda com as regras de formatação (ktlint) e as Compose Rules. Ele faz parte do `./gradlew check`. O código do template foi ajustado para passar nas regras.
- **CI:** um workflow do GitHub Actions roda testes unitários, Android Lint, detekt e o build debug a cada push ou PR para `main` e `develop`.

### Passo 3: Camada de rede
- **Validação da API:** antes de escrever código, as chamadas foram feitas direto no Data Dragon. A versão atual era a 16.24.1, com 173 campeões, e todas as URLs de imagem responderam. O JSON de teste foi recortado dessa resposta real.
- **Cliente:** o Retrofit consome dois endpoints. O `versions.json` traz a versão mais recente do patch, e o `champion.json`, em `pt_BR`, traz todos os campeões.
- **Modelo de domínio:** os DTOs da API são convertidos para um modelo `Champion` próprio do app, com nome, título, resumo, classes, dificuldade e URLs de ícone, splash e loading. Assim a UI não depende do formato da API.
- **Ordem da API:** os campeões chegam como um mapa JSON, e a conversão preserva a ordem original, que é a usada no carrossel e na lista.
- **Tratamento de erros:** toda falha de rede é classificada em três tipos: sem conexão, erro HTTP (com o código) e resposta inválida. As próximas camadas usam essa classificação para escolher a mensagem e oferecer "tentar novamente".
- **Testes:** 9 testes cobrem o caminho feliz, a ordem dos campeões, o idioma pedido, a montagem das URLs, erro HTTP, JSON inválido e falha de conexão, usando um servidor HTTP simulado (MockWebServer).

### Passo 4: Cache offline
- **Banco local (Room):** guarda os campeões, com a posição de cada um na resposta da API, e a versão do patch que está salva. A troca de dados acontece em uma única transação, então a tela nunca vê o cache pela metade.
- **Offline-first:** a tela sempre lê do banco. Ao atualizar, o app consulta só a lista de versões, que é pequena. O `champion.json` (~160 KB) só é baixado de novo quando sai um patch novo ou quando o cache está vazio.
- **Falhas não apagam dados:** sem internet, com erro no servidor ou com resposta inválida (inclusive uma lista vazia), o cache anterior continua intacto. A atualização devolve um resultado (atualizado, já estava em dia ou falhou e por quê) em vez de lançar exceção, para a tela decidir o que mostrar.
- **Migrações:** o schema do banco é exportado e versionado no repositório, preparando futuras mudanças de estrutura.
- **Testes:** 11 testes novos do banco e do repositório. Eles rodam na JVM com **Robolectric** usando um banco em memória, sem emulador, então também rodam na CI. Cobrem a ordem da API, a troca do cache, a atualização quando sai um patch novo, o caso sem atualização e todos os cenários de falha.

### Passo 5: Paginação
- **Paginação local:** como a API entrega todos os campeões de uma vez, a paginação acontece sobre o banco local com o **Paging 3**. A lista carrega 20 campeões por página conforme o usuário rola a tela, o que dá o scroll infinito sem depender da internet.
- **Carrossel e lista sem repetição:** um único caso de uso monta a tela principal. O carrossel recebe os 5 primeiros campeões, e a lista começa exatamente no 6º. As duas partes usam a mesma constante, então não há como um campeão aparecer nas duas.
- **Atualização automática:** carrossel e lista observam o banco. Quando sai um patch novo e o cache é trocado, a tela recebe os dados novos sem precisar recarregar.
- **Testes:** 5 testes novos rodam sobre o banco e o repositório reais, só com a rede simulada. Eles verificam a ordem, a ausência de repetição (carrossel + lista = todos os campeões), o carregamento por páginas, o caso com menos de 5 campeões e a atualização do carrossel. Para confirmar que os testes detectam erros de verdade, a lista foi deslocada em uma posição de propósito, e os testes falharam como esperado.

### Passo 6: Tela principal
- **Carrossel:** mostra a arte (splash) dos 5 primeiros campeões, com nome, título e um indicador de página. Em telas largas, os cards têm largura máxima e os vizinhos ficam visíveis nas laterais.
- **Lista com scroll infinito:** cada item traz ícone, nome, título, classes traduzidas (a API as envia em inglês) e dificuldade. A lista é uma grade adaptativa: 1 coluna no celular em pé e mais colunas em tablets ou na horizontal.
- **Estados da tela:**
  - primeira abertura sem dados salvos: tela de carregamento;
  - falha sem dados salvos: mensagem explicando o motivo (sem conexão, servidor indisponível ou dados inesperados) e um botão "Tentar novamente";
  - com dados salvos: a lista aparece normalmente, mesmo offline. Se a atualização falhar, um aviso (snackbar) informa que os dados exibidos são os salvos, com opção de tentar de novo;
  - também é possível puxar a lista para baixo para atualizar (pull-to-refresh).
- **Cache de imagens:** o Coil guarda as imagens em memória e em disco (até 100 MB), e as imagens já vistas aparecem offline.
- **Telas pequenas e fontes grandes:** os textos têm limite de linhas e reticências, os cards não têm altura fixa e as telas de mensagem rolam se não couberem.
- **Acessibilidade:** títulos de seção marcados como cabeçalhos, cada card lido como um bloco só e cada página do carrossel anunciada como "Destaque X de 5".
- **Validação no aparelho:** o app foi instalado em um celular físico. O carrossel mostra Aatrox, Ahri, Akali, Akshan e Alistar, a lista começa em Ambessa (o 6º) e o scroll infinito vai até Zyra (o 173º).
- **Testes:** 12 testes novos (7 do ViewModel e 5 de interface), totalizando 38. Os testes de interface também rodam na JVM com Robolectric e, por isso, entram na CI.
- **Qualidade:** as Compose Rules do detekt apontaram problemas reais durante o desenvolvimento, como callbacks usados dentro de efeitos sem `rememberUpdatedState` e nomes de parâmetros fora do padrão, e todos foram corrigidos.

### Passo 7: Acabamento
- **Tema próprio:** azul-marinho e dourado, inspirados no jogo, no lugar das cores dinâmicas do Android (que mudariam a cor do app conforme o papel de parede). No modo escuro, o fundo é azul-marinho e o dourado é a cor principal. No modo claro, o dourado claro ficaria ilegível sobre o fundo claro, então o azul-marinho assume os botões e indicadores, e o dourado aparece nas etiquetas de classe.
- **Contraste garantido por teste:** um teste calcula o contraste de cada par de cores usado na tela, nos dois modos, e falha se algum ficar abaixo do padrão WCAG AA. Para confirmar que ele funciona, o dourado claro foi colocado de propósito como cor de botão no modo claro, e o teste falhou (contraste de 2,2, quando o mínimo é 4,5).
- **Acessibilidade:**
  - os pontos do indicador do carrossel ganharam mais contraste;
  - o degradê atrás do texto do carrossel ficou mais escuro, para o nome continuar legível sobre artes claras;
  - as imagens são decorativas, sem descrição, porque o nome do campeão já aparece em texto ao lado. Assim o leitor de tela não repete a informação.
- **Nome e ícone:** o app passou a se chamar "Champions". O ícone é uma letra "C" dourada dentro de um anel, sobre fundo azul-marinho. Ele é adaptativo, tem versão monocromática para os ícones temáticos do Android 13+ e é vetorial também no Android 7.
- **Abertura sem piscar:** a janela usa a cor de fundo do tema (clara ou azul-marinho) antes do Compose desenhar a tela.
- **Limpeza:** foram removidos os recursos e testes de exemplo do template, e corrigidos avisos do Android Lint (rótulo repetido e um falso erro de ortografia, porque o lint assumia textos em inglês).
- **Testes:** 39 no total.

### Passo 8: Previews e estabilidade da CI
- **Previews em todas as telas e componentes:** cada componente (card da lista, carrossel, indicador de página, carregamento e mensagens) tem preview nos modos claro e escuro. A tela principal tem uma preview para cada estado (conteúdo, atualizando, carregando, erro e vazio), também com fonte em 200% e em tablet. Assim dá para conferir o visual no Android Studio sem rodar o app.
- **Como as previews foram organizadas:**
  - duas anotações próprias evitam repetir configuração: `@PreviewThemes` (claro e escuro) para componentes e `@PreviewScreens` (claro, escuro, fonte grande e tablet) para telas;
  - os dados de exemplo ficam em um só lugar e incluem um campeão com nome e título bem longos, para conferir as reticências;
  - as previews não acessam a internet, então as imagens aparecem como um bloco na cor do tema, no tamanho e formato reais.
- **Verificação:** além de compilar no `check`, cada preview foi renderizada com o Robolectric e as imagens foram conferidas uma a uma, nos dois modos.
- **Erro na CI:** uma execução falhou porque o Maven Central recusou um download com HTTP 429 (muitas requisições). A causa era o cache do Gradle nunca ser salvo, porque por padrão ele só é salvo na branch `main`, e todo o trabalho acontece na `develop`. Assim, cada execução baixava todas as dependências do zero. Três mudanças resolvem isso:
  - a `develop` também salva o cache, e os PRs o reaproveitam;
  - downloads que falham são repetidos com espera crescente;
  - as dependências vêm primeiro do espelho oficial do Maven Central mantido pelo Google, com o Maven Central como alternativa;
  - saiu o plugin `foojay-resolver-convention`, que veio do template e não era usado (o projeto não declara toolchain de Java). Ele era o único que só existia no Gradle Plugin Portal.

  As duas últimas mudanças foram necessárias porque, no próprio PR desta etapa, a CI falhou três vezes seguidas ao resolver esse plugin. Só repetir o download não bastava.

### Passo 9: Configuração do repositório
- **Branch padrão `develop`:** é onde está o código atual, então é o README dela que aparece na página do repositório.
- **`develop` protegida:** só recebe mudanças por PR com a CI passando, e não aceita force push nem exclusão. Assim nenhuma mudança entra sem build, testes e análise estática.
- **Limpeza de branches:** as branches das etapas são apagadas automaticamente depois do merge. O histórico continua nos PRs.
- **Dependabot:** avisa sobre vulnerabilidades e abre PRs de atualização das dependências e das GitHub Actions, que só entram se forem revisados e mergeados manualmente. Ele está configurado para não sugerir versões que o projeto ainda não suporta: Kotlin 2.5, que o Hilt ainda não lê, e detekt 2.0 com as Compose Rules novas, que estão em alfa.
- **Licença MIT:** o código fica aberto para estudo e portfólio, e qualquer pessoa pode reutilizá-lo citando o autor.
- **Wiki, Projects e Issues desligados:** a documentação vive no próprio repositório (README, plano e `CLAUDE.md`), e o projeto é mantido só pelo autor.

### Passo 10: Encerramento do Champions
- **Projeto encerrado na versão 1:** ela cumpre todos os requisitos e diferenciais do desafio. As versões 2, 3 e as melhorias futuras passaram para o Wardex.
- **Repositório arquivado:** o desafio-mobile-android ficou somente leitura no GitHub, com o Dependabot desligado, preservando o código e o histórico como entregues.

### Passo 11: Continuação no Wardex
- **Novo repositório:** criado a partir do template *Empty Compose Activity* do Android Studio, com o `.gitignore` do projeto anterior, um commit inicial na `main` e a branch `develop` criada a partir dela.
- **Versão 1 trazida como estava:** código, testes, schema do Room, detekt, CI e documentação vieram do desafio-mobile-android. Mudou só a identidade do app:
  - pacote e `applicationId`: `com.gabrielfreire.champions` → `com.gabrielfreire.wardex`;
  - nome do app: "Champions" → "Wardex";
  - classes com o nome do app: `WardexApplication`, `WardexTheme`, `WardexPreview` e `WardexDatabase` (arquivo `wardex.db`), além do tema `Theme.Wardex` e das cores `wardex_*`;
  - ícone: a letra "C" deu lugar a um "W" dourado, mantendo o anel, as cores, a versão monocromática e a versão vetorial para o Android 7. A imagem do README (`docs/images/icone.png`) foi desenhada com os mesmos caminhos do vetor.

  Os nomes ligados aos campeões (`Champion`, `ChampionRepository`, `GetChampionsFeedUseCase`, a tabela `champions`) continuam iguais, porque descrevem o domínio e não o app.
- **Dependabot de volta:** num projeto ativo, os PRs de atualização voltam a fazer sentido. A configuração é a mesma do Passo 9.
- **Verificação:** `./gradlew check assembleDebug` passa com os mesmos 39 testes, o Android Lint e o detekt.
- **Configuração do repositório:** a mesma do Passo 9: `develop` como branch padrão e protegida (só por PR, com a CI passando, sem force push nem exclusão), branches apagadas depois do merge, alertas e correções de segurança do Dependabot ligados e Wiki, Projects e Issues desligados.

### Passo 12: Tela de detalhe
- **Abrir o detalhe:** tocar em um campeão do carrossel ou da lista abre a tela dele. A navegação usa o Navigation Compose com rotas tipadas, então o id do campeão viaja entre as telas com o tipo conferido na compilação.
- **O que a tela mostra:** a arte do campeão com nome e título, as classes e o recurso (mana, energia etc.), barras de ataque, defesa, magia e dificuldade, a história completa, a passiva e as quatro habilidades (com ícone, tecla, recarga e custo), as skins com a arte da tela de carregamento e dicas para jogar com e contra o campeão.
- **Dados:** vêm do `champion/{id}.json` do Data Dragon. As descrições da API trazem marcações do jogo (`<br>`, `<magicDamage>`), que viram texto comum. Das skins, ficam só as que têm arte própria: as variações de cor (cromas) e de forma não têm imagem e foram descartadas (na Ahri, 82 de 105 entradas).
- **Offline:** o detalhe é salvo no banco na primeira vez que é aberto e depois abre sem internet. Ele segue o mesmo patch da lista e é baixado de novo quando sai um patch novo. Sem detalhe salvo e sem conexão, a tela explica o motivo e oferece "tentar novamente".
- **Migração do banco:** a tabela nova entrou por uma migração automática do Room (versão 1 → 2), para quem já tinha o app instalado não perder o cache. Um teste cria o banco da versão 1 a partir do schema exportado e o abre na versão 2. Para confirmar que ele detecta erros, a migração foi removida de propósito, e o teste falhou.
- **Reaproveitamento:** os estados de carregamento e erro, as etiquetas de classe e a formatação de títulos saíram da tela principal para `ui/components`, e as duas telas usam os mesmos componentes.
- **Previews:** a tela tem preview em todos os estados (conteúdo, carregando e erro), também com fonte em 200% e em tablet, e cada componente novo tem preview nos modos claro e escuro.
- **Testes:** 19 testes novos (rede, repository, migração, ViewModel e interface, incluindo o toque que abre o detalhe), totalizando 58.

### Passo 13: Idioma dos dados
- **A API aceita idioma?** Sim. O Data Dragon recebe o idioma no caminho da URL (`.../data/pt_BR/champion.json`) e tem 28 traduções, listadas em `cdn/languages.json`. Nomes, títulos, histórias, habilidades, skins e dicas vêm traduzidos; as classes dos campeões vêm sempre em inglês e são traduzidas pelo app. Um código fora da lista responde com erro, então o app só pede códigos da lista.
- **Seguindo o aparelho:** o app escolhe a tradução mais próxima do idioma do aparelho. Quando o país não tem tradução própria, usa a variante principal do idioma (português de Portugal recebe a do Brasil, inglês do Canadá recebe a dos EUA); espanhol fora da Espanha recebe a da América Latina, e chinês tradicional recebe a de Taiwan. Idiomas sem tradução recebem inglês.
- **Cache por idioma:** o idioma fica salvo junto com os dados. Se ele muda, a lista é baixada de novo, mesmo sem patch novo, e os detalhes salvos saem para serem baixados no idioma novo. Trocar o idioma com o app aberto já dispara a atualização.
- **Sem download extra para quem já tinha o app:** a coluna de idioma entrou por uma migração automática (versão 2 → 3) que marca o cache existente como português, o idioma que ele já tinha.
- **Interface:** os textos do app continuam em português. Traduzir a interface ficou como melhoria futura.
- **Testes:** 14 testes novos (mapeamento de idiomas, rede, repository, migração e ViewModel), totalizando 72. Um deles confere que todos os idiomas conhecidos pelo Java resultam em um código válido do Data Dragon. Para confirmar que os testes detectam erros, a comparação de idioma do cache foi removida de propósito, e os testes de troca de idioma falharam.

### Passo 14: Tela inicial e slogan
- **Slogan:** "Visão total, na palma da mão." Ele aparece na tela inicial e no topo deste README.
- **Por que uma tela inicial:** o app abria direto na lista de campeões, mas a [análise dos dados da Riot](docs/ANALISE-DADOS-RIOT.md) mostrou que dá para oferecer bem mais (itens, runas, feitiços e, com uma chave, perfil de jogador). A tela inicial passa a ser o ponto de partida, com um atalho para cada seção.
- **O que ela mostra:**
  - logo, nome e slogan;
  - o patch dos dados salvos, para o jogador saber se a informação está atualizada (uma das críticas aos concorrentes, na seção 4 da análise);
  - um cartão por seção: Campeões (com a arte de um campeão e quantos há) e as seções da Fase A, marcadas como "Em breve" até ganharem tela;
  - o aviso legal exigido pela Riot de que o app não é endossado por ela.
- **Campeões virou uma seção:** a antiga tela principal (carrossel e lista infinita) agora abre pelo cartão de campeões e ganhou o botão de voltar. O código mudou de `ui/home` para `ui/champions`. Os requisitos do desafio continuam cumpridos por ela.
- **Atualização em segundo plano:** a tela inicial já atualiza os dados ao abrir, então a lista costuma abrir pronta. Como ela e a lista podem pedir a atualização ao mesmo tempo, o repository passou a rodar uma de cada vez: a segunda encontra os dados em dia e não baixa tudo de novo.
- **Testes:** 11 testes novos (ViewModel e interface da tela inicial, e no repository a versão dos dados e as atualizações simultâneas), totalizando 83.

### Passo 15: Catálogo de itens
Primeira entrega da Fase A da [análise dos dados da Riot](docs/ANALISE-DADOS-RIOT.md), aberta pelo cartão "Itens" da tela inicial.
- **Quais itens:** o `item.json` do Data Dragon traz 863 entradas de todos os mapas e modos. O app mostra só o que o jogador encontra na loja do Summoner's Rift (cerca de 210 itens):
  - fora: itens de outros mapas, exclusivos de um campeão, escondidos ou que não se compram;
  - fora: as cópias com id de 6 dígitos (ex.: 323003), que são versões de outros modos e missões com o mesmo nome do original;
  - fora: variantes com o mesmo nome, como os mascotes da selva (fica uma).
- **Categorias:** a API não diz se um item é inicial, básico, épico ou lendário, então o app deduz pela receita:
  - **Iniciais:** não vêm de outros itens nem viram outros (ex.: Lâmina de Doran);
  - **Básicos:** não vêm de outros, mas viram outros (ex.: Espada Longa);
  - **Épicos:** vêm de outros e viram outros;
  - **Lendários:** vêm de outros e não viram mais nada;
  - **Botas** e **Consumíveis** (poções, elixires e sentinelas) vêm das tags do próprio item.
- **Catálogo:** busca por nome ou apelido (ex.: "IE", ignorando acentos e maiúsculas), filtro por categoria e lista agrupada na ordem da loja, com ícone, resumo e preço.
- **Detalhe do item:**
  - preço total, custo da última combinação e valor de venda;
  - atributos separados dos efeitos (a descrição da API mistura os dois com marcação do jogo);
  - **árvore de receita** com todos os níveis de componentes e o preço de cada um;
  - itens em que ele se transforma.

  Tocar num componente ou numa evolução abre o detalhe dele.
- **Offline:** os itens ficam no Room (tabelas `items` e `dataset_info`, migração automática 3 → 4) com o patch e o idioma, e são baixados de novo quando um dos dois muda, como os campeões. A tela inicial já os atualiza em segundo plano, então a seção abre sem internet depois do primeiro uso.
- **Testes:** 33 testes novos (conversão do `item.json` com um recorte real que tem um exemplo de cada regra, rede, repository, migração, busca e receita, ViewModels e interface), totalizando 116. Para confirmar que os testes de conversão detectam erros, a remoção de nomes repetidos foi desligada de propósito, e eles falharam.

### Passo 16: Busca de campeões
- **Busca e filtro:** a seção de campeões ganhou um campo de busca por nome ou título (ignorando acentos e maiúsculas, ex.: "vazio" encontra Kai'Sa) e filtros por classe (assassino, lutador, mago, atirador, suporte e tanque), como os filtros de categoria dos itens.
- **Como a lista muda:** sem busca nem filtro, a tela continua com o carrossel e a lista infinita, que cumprem os requisitos do desafio. Com busca ou filtro, ela mostra só os campeões encontrados, sem carrossel. São menos de 200 campeões, então a busca filtra em memória a lista inteira salva no Room, sem paginação.
- **Campo de busca compartilhado:** o campo virou um componente comum (`SearchField`), usado pelos campeões e pelos itens, e as regras de busca (sem acentos) ficaram em um só lugar no domínio.
- **Atalho de itens com imagem:** o cartão "Itens" da tela inicial ganhou fundo, como o de campeões, com o ícone do primeiro item da resposta da API (o de menor id, hoje as Botas).
- **Testes:** 11 testes novos (busca no domínio, ViewModel, interface e o item do atalho), totalizando 127.

## Licença
Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).

## Importante
**Este projeto é de uso acadêmico e pessoal e não tem nenhuma relação com a empresa responsável pelo repositório original nem com qualquer outra organização privada ou pública.**
