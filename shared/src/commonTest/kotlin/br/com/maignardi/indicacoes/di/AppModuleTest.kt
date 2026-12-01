package br.com.maignardi.indicacoes.di

import br.com.maignardi.indicacoes.data.datasource.StatementsDataSource
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import br.com.maignardi.indicacoes.domain.usecase.CalculateReferralSummaryUseCase
import br.com.maignardi.indicacoes.domain.usecase.FilterReferralsUseCase
import br.com.maignardi.indicacoes.domain.usecase.GroupReferralsByDateUseCase
import br.com.maignardi.indicacoes.platform.LocaleFormatter
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailViewModel
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class AppModuleTest : KoinTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        stopKoin()
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun appModuleResolvesAllProductionDependenciesWithoutOverrides() {
        startKoin {
            modules(appModule)
        }

        val config = get<AppConfig>()
        assertEquals(TimeZone.of("America/Sao_Paulo"), config.timeZone)
        assertEquals(LocalDate(2026, 3, 12), config.referenceDate)
        assertNotNull(get<LocaleFormatter>())
        assertNotNull(get<Json>())
        assertNotNull(get<StatementsDataSource>())

        val repo1 = get<ReferralRepository>()
        val repo2 = get<ReferralRepository>()
        assertSame(repo1, repo2)

        assertNotNull(get<FilterReferralsUseCase>())
        assertNotNull(get<GroupReferralsByDateUseCase>())
        assertNotNull(get<CalculateReferralSummaryUseCase>())
        assertNotNull(get<ReferralsViewModel>())
        assertNotNull(get<ReferralDetailViewModel> { parametersOf("ind_001") })
    }
}
