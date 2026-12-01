# Indicações (Ton)

App em Kotlin Multiplatform (Android e iOS) com Compose Multiplatform para acompanhar indicações e valores a receber, usando os dados locais de [`statements.json`](shared/src/commonMain/composeResources/files/statements.json).

## Como rodar

### Pré-requisitos
- JDK 17+
- Android Studio atualizado com Android SDK 37
- Para iOS: macOS com Xcode 16+ e simulador instalado

### Android
```bash
./gradlew :androidApp:assembleDebug
```
Ou abra o projeto no Android Studio e rode a configuração `androidApp`.

### iOS
Gere o framework compartilhado (o Xcode também dispara essa etapa no build):
```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```
Depois abra `iosApp/iosApp.xcodeproj` no Xcode e rode o scheme `iosApp` em um simulador.

### Testes
```bash
# Testes unitários e de integração (JVM / Android host)
./gradlew :shared:testAndroidHostTest

# Testes unitários, integração e UI Compose no simulador iOS
./gradlew :shared:iosSimulatorArm64Test
```

## Organização do projeto

O código compartilhado fica no módulo `:shared` (`br.com.maignardi.indicacoes`):

- `domain`: Kotlin puro (sem imports `androidx.*`), com modelos (`Referral`, `ReferralFilter`, `ReferralGroup`, `ReferralSummary`), contrato `ReferralRepository` e casos de uso (`FilterReferralsUseCase`, `GroupReferralsByDateUseCase`, `CalculateReferralSummaryUseCase`).
- `data`: leitura de `statements.json` via Compose Resources (`LocalStatementsDataSource`), mapeamento defensivo em `StatementMapper` e cache em memória em `ReferralRepositoryImpl`.
- `presentation`: telas em Compose Multiplatform com UDF (`ReferralsViewModel` e `ReferralDetailViewModel`), navegação tipada (`AppNavHost`) e suporte a acessibilidade (`heading`, `mergeDescendants` e leitura "Valor oculto" quando os valores estão mascarados).
- `platform`: `expect`/`actual` para `LocaleFormatter`, usando `NumberFormat`/`SimpleDateFormat` no Android e `NSNumberFormatter`/`NSDateFormatter` no iOS.
- `di`: injeção de dependências com Koin (`appModule` e `initKoin`), inicializado em `IndicacoesApplication` no Android e em `MainViewController` no iOS.

## Principais decisões

- **Centavos em `Long`**: como o JSON traz valores decimais, a conversão `(dto.amount * 100.0).roundToLong()` acontece na entrada (`StatementMapper`). Todas as somas no domínio usam `Long` para evitar erro de ponto flutuante.
- **Timezone explícito (`America/Sao_Paulo`)**: os timestamps em `statements.json` estão em UTC (`Z`). Converter para o fuso do Brasil antes de extrair a data evita jogar registros da madrugada UTC para o dia seguinte (caso de `ind_005` e `ind_006` em 11/03 e `ind_019` em 28/02). A data de referência (`2026-03-12`) vem injetada via Koin para o filtro inicial "Mês atual" abrir populado com o dataset estático.
- **Resumo sincronizado com o filtro**: o card do topo recalcula sempre sobre a lista filtrada atual, somando apenas itens com status `VALID` para mostrar o valor real a receber.
- **Parser tolerante a dados inválidos**: `StatementMapper.toDomainOrNull` descarta itens malformados ou com enums desconhecidos em vez de quebrar a tela inteira.
- **Filtros em memória**: para um JSON local de 40 registros, o `ReferralsViewModel` carrega a lista uma vez e reaplica filtro, resumo e agrupamento em memória, evitando paginação artificial.
- **Detalhe carregado por ID**: a rota `ReferralDetailDestination(referralId)` possui seu próprio `ReferralDetailViewModel` buscando o registro via `repository.getReferralById(id)` com estados `Loading`, `Loaded`, `NotFound` e `Error`. Assim a tela continua funcionando após *process death* no Android.
- **Separação dos filtros na UI**: Período e Status ficam nos chips principais; o botão de funil concentra Canal e Forma de pagamento, sem repetir Status.
- **Detalhe fiel aos dados**: a tela de detalhe exibe apenas os campos presentes no JSON, com uma nota curta explicando se o status atual entra ou não no valor total a receber.

## O que mudaria em produção

- Paginação *keyset* server-side (data + ID) com o resumo já vindo agregado da API.
- Persistência local (Room KMP ou SQLDelight) com invalidação e *pull-to-refresh* conectado ao back-end.
- Logs e métricas não sensíveis para registros descartados no parser e erros de carregamento.
- Proteção de tela (`FLAG_SECURE` no Android / blur no App Switcher no iOS) e armazenamento cifrado para dados reais autenticados.
- Uso dos tokens do design system oficial e testes de screenshot no CI.

## Uso de IA

Usei ferramentas de IA como apoio para agilizar boilerplate de Compose, montar casos de teste de borda, criar previews e revisar refatorações. As regras de negócio (timezone, valores em centavos, coerência do resumo, sobrevivência a *process death*), a organização das camadas e a validação final em Android e iOS foram revisadas e decididas manualmente, mantendo o escopo enxuto para o problema proposto. As diretrizes de contexto estão documentadas em [`AGENTS.md`](AGENTS.md).
