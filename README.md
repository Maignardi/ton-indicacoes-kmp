# Indicações (Ton)

App em Kotlin Multiplatform (Android e iOS) com Compose Multiplatform para acompanhar indicações e valores a receber, consumindo os dados locais de [`statements.json`](shared/src/commonMain/composeResources/files/statements.json).

## Telas

| Android (Mês atual) | Android (Filtro: Válida) | iOS (Mês atual) |
| :---: | :---: | :---: |
| <img src="docs/android.png" width="240" alt="Android - Mês atual" /> | <img src="docs/android-filtered.png" width="240" alt="Android - Filtro Válida" /> | <img src="docs/ios.png" width="240" alt="iOS - Mês atual" /> |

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
- `presentation`: telas em Compose Multiplatform com UDF (`ReferralsViewModel` e `ReferralDetailViewModel`), navegação tipada (`AppNavHost`), mensagens de erro em Compose Resources (`strings.xml`) e acessibilidade (`heading`, `mergeDescendants` e leitura "Valor oculto" quando os valores estão mascarados).
- `platform`: `expect`/`actual` para `LocaleFormatter`, usando `NumberFormat`/`SimpleDateFormat` (`pt-BR`) no Android e `NSNumberFormatter`/`NSDateFormatter` (`pt_BR`) no iOS.
- `di`: injeção de dependências com **Koin** (`appModule`, `AppConfig` e `initKoin`), escolhido por ser o padrão em KMP e integrar direto com `koinViewModel` no Compose Multiplatform. Inicializado em `IndicacoesApplication` no Android e em `MainViewController` no iOS.

## Principais decisões

- **Centavos em `Long`**: como o JSON traz valores decimais, a conversão `(dto.amount * 100.0).roundToLong()` acontece na entrada (`StatementMapper`). Todas as somas no domínio usam `Long` para evitar erro de ponto flutuante.
- **Formatação fixa em `pt-BR`**: como os textos da interface estão apenas em português do Brasil, o `LocaleFormatter` formata moeda (`R$ 3.660,00`) e datas (`12 MARÇO 2026`) em `pt-BR` nas duas plataformas (e o prefixo `HOJE, %1$s` vive em `strings.xml`), evitando misturar idiomas em aparelhos configurados em inglês. Com i18n completo no futuro, traduções e `LocaleFormatter` passariam juntos a seguir o locale do dispositivo.
- **Timezone explícito (`America/Sao_Paulo`) e `AppConfig`**: os timestamps em `statements.json` estão em UTC (`Z`). Converter para o fuso do Brasil antes de extrair a data evita deslocar registros da madrugada UTC para o dia seguinte (caso de `ind_005` e `ind_006` em 11/03 e `ind_019` em 28/02). A data de referência (`2026-03-12`) e o fuso são encapsulados em `AppConfig` no Koin em vez de registrar tipos crus (`LocalDate` / `TimeZone`) no grafo, evitando colisões futuras.
- **Resumo sincronizado com o filtro**: o card do topo recalcula sempre sobre a lista filtrada atual, somando apenas itens com status `VALID` para mostrar o valor real a receber.
- **Parser tolerante a dados inválidos**: `StatementMapper.toDomainOrNull` descarta itens malformados ou com enums desconhecidos em vez de quebrar a tela inteira.
- **Filtros em memória e sem pull-to-refresh artificial**: como a base local tem 40 registros empacotados no app, o `ReferralsViewModel` carrega uma vez e reaplica filtro, resumo e agrupamento em memória, sem paginação ou pull-to-refresh artificial sobre arquivo estático (o `forceRefresh` já fica no contrato do repositório para o fluxo de `Retry` e para uma API futura).
- **Detalhe carregado por ID**: a rota `ReferralDetailDestination(referralId)` possui seu próprio `ReferralDetailViewModel` buscando o registro via `repository.getReferralById(id)` com estados `Loading`, `Loaded`, `NotFound` e `Error`, sobrevivendo a *process death* no Android.
- **Visibilidade de valores (`isValuesVisible`)**: mantida como estado de sessão compartilhado entre lista e detalhe; em produção, seria persistida em uma preferência/store dedicada.
- **Separação dos filtros na UI**: Período e Status ficam nos chips principais; o botão de funil concentra Canal e Forma de pagamento, sem repetir Status.
- **Detalhe fiel aos dados**: exibe apenas os campos presentes no JSON, acompanhados de uma nota curta explicando se o status atual entra ou não no valor total a receber.

## O que mudaria em produção

- Paginação *keyset* server-side (data + ID) com o resumo já vindo agregado da API.
- Persistência local (Room KMP ou SQLDelight) com invalidação e pull-to-refresh conectado ao back-end (com feedback em snackbar em caso de erro).
- Preferência persistida para `isValuesVisible` (DataStore / UserDefaults).
- Logs e métricas não sensíveis para registros descartados no parser e falhas de carregamento.
- Proteção de tela (`FLAG_SECURE` no Android / blur no App Switcher no iOS) e armazenamento cifrado para dados reais autenticados.
- Uso dos tokens do design system oficial e testes de screenshot no CI.

## Uso de IA

Usei **Gemini no Android Studio** e **Claude** como apoio durante o desenvolvimento para acelerar boilerplate de Compose Multiplatform, gerar testes de casos de borda, montar previews e revisar a arquitetura.

Na primeira versão gerada com apoio de IA, acabaram entrando abstrações exageradas para o escopo do desafio: cache cifrado em disco com SHA-256, paginação *keyset* sobre o JSON local, checagens de integridade de runtime (`FLAG_SECURE`, anti-tampering) e uma linha do tempo inventada na tela de detalhe. Na revisão, removi tudo isso e reorganizei o repositório para deixar uma solução simples, proporcional aos 40 registros locais e alinhada ao enunciado. As diretrizes usadas com o agente estão em [`AGENTS.md`](AGENTS.md).
