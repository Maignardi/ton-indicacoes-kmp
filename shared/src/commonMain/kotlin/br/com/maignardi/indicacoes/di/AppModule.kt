package br.com.maignardi.indicacoes.di

import br.com.maignardi.indicacoes.data.datasource.LocalStatementsDataSource
import br.com.maignardi.indicacoes.data.datasource.StatementsDataSource
import br.com.maignardi.indicacoes.data.mapper.StatementMapper
import br.com.maignardi.indicacoes.data.repository.ReferralRepositoryImpl
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import br.com.maignardi.indicacoes.domain.usecase.CalculateReferralSummaryUseCase
import br.com.maignardi.indicacoes.domain.usecase.FilterReferralsUseCase
import br.com.maignardi.indicacoes.domain.usecase.GroupReferralsByDateUseCase
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.platform.createLocaleFormatter
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailViewModel
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

data class AppConfig(
    val referenceDate: LocalDate = LocalDate(2026, 3, 12),
    val timeZone: TimeZone = TimeZone.of("America/Sao_Paulo"),
)

val appModule = module {
    single { AppConfig() }
    single<LocaleFormatter> { createLocaleFormatter() }
    single<Json> { Json { ignoreUnknownKeys = true } }

    single<StatementsDataSource> { LocalStatementsDataSource() }
    singleOf(::StatementMapper)
    singleOf(::ReferralRepositoryImpl) { bind<ReferralRepository>() }

    factoryOf(::FilterReferralsUseCase)
    factoryOf(::GroupReferralsByDateUseCase)
    factoryOf(::CalculateReferralSummaryUseCase)

    viewModel {
        val config = get<AppConfig>()
        ReferralsViewModel(
            repository = get(),
            filterReferrals = get(),
            groupReferralsByDate = get(),
            calculateSummary = get(),
            referenceDate = config.referenceDate,
            timeZone = config.timeZone,
        )
    }
    viewModel { (referralId: String) ->
        ReferralDetailViewModel(
            referralId = referralId,
            repository = get(),
        )
    }
}

fun initKoin(config: KoinAppDeclaration? = null) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        config?.invoke(this)
        modules(appModule)
    }
}
