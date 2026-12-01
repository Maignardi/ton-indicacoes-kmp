# AGENTS.md

## Contexto
App KMP (Android + iOS) com Compose Multiplatform implementando a tela de Indicações (Ton), lendo dados locais de `shared/src/commonMain/composeResources/files/statements.json`.

## Estrutura
- `:androidApp`: `IndicacoesApplication` (inicia Koin) e `MainActivity` (edge-to-edge).
- `:iosApp`: `ContentView` hospedando `MainViewController` (inicia Koin).
- `:shared` (`br.com.maignardi.indicacoes`):
  - `domain/model`: modelos puros (`Referral`, `ReferralFilter`, `ReferralGroup`, `ReferralSummary`).
  - `domain/repository`: `ReferralRepository` (`getReferrals`, `getReferralById`).
  - `domain/usecase`: `FilterReferralsUseCase`, `GroupReferralsByDateUseCase`, `CalculateReferralSummaryUseCase`.
  - `data`: `StatementDto`, `StatementMapper`, `StatementsDataSource`, `ReferralRepositoryImpl` (cache em memória).
  - `platform`: `LocaleFormatter` (`expect`/`actual` Android e iOS).
  - `di`: `AppModule` (Koin: `AppConfig`, `appModule` e `initKoin`).
  - `presentation`: `theme`, `components`, `referrals` (`ReferralsViewModel`, `ReferralsScreen`, `ReferralItemCard`, `ReferralsLoadingSkeleton`, `ReferralsFeedbackState`), `detail` e `navigation` (`AppNavHost`).

## Regras importantes
1. `domain/` não pode ter imports `androidx.*`.
2. Valores monetários trafegam e são somados em centavos (`amountCents: Long`), convertidos em `StatementMapper` com `(amount * 100.0).roundToLong()`.
3. Timestamps do JSON são UTC (`Z`); sempre converter para o `TimeZone` injetado (`America/Sao_Paulo` por padrão) antes de extrair `LocalDate`.
4. `CalculateReferralSummaryUseCase` soma apenas indicações `ReferralStatus.VALID` dentro da lista filtrada atual.
5. `ReferralDetailViewModel` carrega o item por ID via `ReferralRepository.getReferralById(id)` para sobreviver a *process death*.

## Convenções
- UDF com `StateFlow` nos ViewModels e separação `*RouteScreen` (stateful) / `*Screen` (stateless).
- Não usar operador `!!` nem colocar regra de negócio em composables.
- Manter acessibilidade (`heading()`, `semantics(mergeDescendants = true)`, `contentDescription = "Valor oculto"` quando mascarado).
- Manter o escopo proporcional ao dataset local, sem cache cifrado em disco, paginação artificial, hardening de runtime ou campos inventados fora de `statements.json`.

## Comandos úteis
- Testes Android (Host JVM): `./gradlew :shared:testAndroidHostTest`
- Testes iOS (Unit + Integração + UI Compose): `./gradlew :shared:iosSimulatorArm64Test`
- Build Android Debug: `./gradlew :androidApp:assembleDebug`
- Build Framework iOS: `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 :shared:compileKotlinIosArm64`
