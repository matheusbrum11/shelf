# Shelf

App de demonstração para o processo seletivo: um catálogo de varejo offline-first construído com Jetpack Compose e o [MNS Design System](https://github.com/matheusbrum11/mns-design-system) publicado no Maven Central (`io.github.matheusbrum11:mns-design-system:0.1.0`).

## Rodando o projeto

```bash
./gradlew installDebug
./gradlew testDebugUnitTest
```

Tudo roda offline. A API REST é simulada pelo `LocalApiInterceptor`, que responde as chamadas `GET v1/products` através do arquivo `app/src/main/assets/api/v1/products.json`. Para usar um backend real, hospede o JSON em qualquer lugar e altere o `API_BASE_URL` e `USE_LOCAL_API = false` dentro de `app/build.gradle.kts`.

## Arquitetura

```
app
├── domain        modelos, contratos de repositório, casos de uso (puro Kotlin)
├── data
│   ├── remote    API Retrofit, DTOs, interceptor da API local
│   ├── local     banco de dados Room (produtos + favoritos)
│   ├── preferences DataStore de configurações
│   └── repository repositório offline-first + mappers
├── di            módulos do Hilt
└── ui            Telas MVVM (Estado da UI com StateFlow + eventos isolados/one-shot)
core/designsystem Camada do Shelf em cima do MNS Design System
```

- **Offline-first**: O banco de dados Room é a fonte única de verdade (Single Source of Truth). A interface observa o Room via `Flow`; ao chamar `refresh()`, a API é consumida e os dados são atualizados (upsert). Os itens favoritados ficam em uma tabela própria para não serem apagados na sincronização.
- **Tratamento de erros**: falhas de rede, HTTP e conversão são mapeadas para a classe `AppError`. Se a tela estiver sem cache, você verá uma tela inteira de erro com botão de recarregar; se já houver cache, verá apenas um banner indicando uso offline e um snackbar.
- **Registro de produtos**: o app conta com um formulário validado (`ValidateProductDraftUseCase`) com preview ao vivo, que cria produtos armazenados apenas no dispositivo. Eles são marcados como `isLocal`, ou seja, não são apagados pela sincronização.
- **Controle de estoque**: as movimentações de estoque são armazenadas em um livro-razão (ledger) na tabela `stock_movements`. O estoque real do app = estoque original no servidor + soma dos movimentos locais calculada no SQL. Graças a isso, alterações de estoque não se perdem ao sincronizar e o histórico local é exibido na tela de detalhes. O Room DAO executa movimentações de estoque em _transactions_ e impede de ter o saldo negativo.
- **Migração de Banco de Dados**: Foi adicionada uma transição do Room v1 → v2 (`MIGRATION_1_2`) que introduz novas colunas e tabelas sem perder os dados já armazenados. Esta etapa possui uma cobertura de teste (`ShelfDatabaseMigrationTest`).
- **Simular Uso Offline (Configurações)**: Existe uma opção nativa nas configurações que falha intencionalmente qualquer nova solicitação a API local, ideal para testar como o app reage sem rede.
- **Segurança e performance**: O tráfego não criptografado é bloqueado, backup desabilitado por segurança, redução e minimização do código (R8 + Resource Shrinking) configurados na versão *release*, uso de chaves estáveis no lazy lists, animações `animateItem`, e o uso focado de compartilhamento do estado (`WhileSubscribed`).

## Módulo do Design System

O `core:designsystem` expõe as bibliotecas base (`api`) do MNS e adiciona diversos componentes baseados nos designs do React Bits, portados totalmente para Jetpack Compose:

| Componente | Inspiração | Usado Em |
|---|---|---|
| `AuroraBackground` | Aurora | Cabeçalho do Catálogo |
| `RevealText` | SplitText | Saudação no Catálogo |
| `ShinyText` | ShinyText | Títulos (Taglines) |
| `CountUpCurrency` | CountUp | Animação do Preço |
| `Modifier.sparkBurst` + `FavoriteButton` | ClickSpark | Botão de Favoritar |
| `Modifier.spotlight` | SpotlightCard | Cards de Produtos |
| `Modifier.staggeredEntrance` | AnimatedList | Listas e Sessões de detalhes |
| `Modifier.bounceClick` | — | Cartões (Cards) e Botões |
| `Modifier.shake` | — | Em erros de validação no form |
| `ShelfStateSwitcher` | — | Loading / erros / transição de estados |

O sistema de navegação utiliza rotas baseadas em tipagem segura (type-safe) em conjunto com transições de elementos compartilhados (shared element transitions) nos cards de produto.

## Testes

- `FilterCatalogUseCaseTest`: lógica e filtros puramente de domínio.
- `CatalogViewModelTest`: máquina de estados da UI junto a um repositório fake, consumindo coroutines-test e o Turbine.
- `ValidateProductDraftUseCaseTest`: checagem das regras de formulário de novo produto.
- `ProductFormViewModelTest`: fluxo de eventos na criação/salvamento do form.
- `OfflineFirstProductRepositoryTest`: teste completo de integração utilizando o Robolectric, Room *in-memory* e MockWebServer (fluxo de erros, ledger de estoque, banco sqlite).
- `ShelfDatabaseMigrationTest`: validação de leitura e acesso testando diretamente na base de dados antiga v1 subindo com os esquemas e *queries* da v2.
