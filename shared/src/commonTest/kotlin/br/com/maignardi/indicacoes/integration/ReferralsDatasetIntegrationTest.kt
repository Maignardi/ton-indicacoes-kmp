package br.com.maignardi.indicacoes.integration

import br.com.maignardi.indicacoes.data.datasource.StatementsDataSource
import br.com.maignardi.indicacoes.data.mapper.StatementMapper
import br.com.maignardi.indicacoes.data.repository.ReferralRepositoryImpl
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.usecase.CalculateReferralSummaryUseCase
import br.com.maignardi.indicacoes.domain.usecase.FilterReferralsUseCase
import br.com.maignardi.indicacoes.domain.usecase.GroupReferralsByDateUseCase
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsContentState
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsUiEvent
import br.com.maignardi.indicacoes.presentation.referrals.ReferralsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class ReferralsDatasetIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()
    private val brt = TimeZone.of("America/Sao_Paulo")
    private val referenceDate = LocalDate(2026, 3, 12)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun marchCurrentMonthMatchesReferenceScreenCountsAndDayGrouping() = runTest(testDispatcher) {
        val repository = ReferralRepositoryImpl(
            dataSource = object : StatementsDataSource {
                override suspend fun fetchStatementsJson(): String = MARCH_AND_FEB_BOUNDARY_JSON
            },
            mapper = StatementMapper(),
        )

        val viewModel = ReferralsViewModel(
            repository = repository,
            filterReferrals = FilterReferralsUseCase(),
            groupReferralsByDate = GroupReferralsByDateUseCase(),
            calculateSummary = CalculateReferralSummaryUseCase(),
            referenceDate = referenceDate,
            timeZone = brt,
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(4, state.summary.validCount)
        assertEquals(366000L, state.summary.validTotalCents)

        val loaded = assertIs<ReferralsContentState.Loaded>(state.content)
        val todayGroup = loaded.groups[0]
        assertEquals(LocalDate(2026, 3, 12), todayGroup.date)
        assertTrue(todayGroup.isToday)
        assertEquals(
            listOf("ind_001", "ind_002", "ind_003", "ind_004"),
            todayGroup.items.map { it.id },
        )

        val march11Group = loaded.groups[1]
        assertEquals(LocalDate(2026, 3, 11), march11Group.date)
        assertEquals(
            listOf("ind_005", "ind_006", "ind_007", "ind_008"),
            march11Group.items.map { it.id },
        )

        viewModel.onEvent(ReferralsUiEvent.SelectPeriod(PeriodFilter.PREVIOUS_MONTH))
        val febState = viewModel.uiState.value
        assertEquals(1, febState.summary.validCount)
        assertEquals(31000L, febState.summary.validTotalCents)
        val febLoaded = assertIs<ReferralsContentState.Loaded>(febState.content)
        assertEquals(listOf("ind_019"), febLoaded.groups.flatMap { it.items }.map { it.id })
    }

    private companion object {
        val MARCH_AND_FEB_BOUNDARY_JSON = """
            [
              {"id":"ind_001","name":"Gabrielle V","product":"T3 Ton Max","channel":"REFERRAL_LINK","paymentMethod":"BOLETO","amount":310.0,"status":"VALID","createdAt":"2026-03-12T14:42:10Z"},
              {"id":"ind_002","name":"Joca C","product":"T3 Ton Max","channel":"REFERRAL_LINK","paymentMethod":"CARD","amount":310.0,"status":"PENDING","createdAt":"2026-03-12T13:15:33Z"},
              {"id":"ind_003","name":"Thay S","product":"T3 Ton Max","channel":"REFERRAL_LINK","paymentMethod":"BOLETO","amount":310.0,"status":"PENDING","createdAt":"2026-03-12T12:05:48Z"},
              {"id":"ind_004","name":"Uira S","product":"T3 Ton Max","channel":"READY_DELIVERY","paymentMethod":"CARD","amount":310.0,"status":"IN_REVIEW","createdAt":"2026-03-12T03:20:05Z"},
              {"id":"ind_005","name":"Igor C","product":"T3 Ton Max","channel":"READY_DELIVERY","paymentMethod":"BOLETO","amount":310.0,"status":"REVERSED","createdAt":"2026-03-12T01:40:12Z"},
              {"id":"ind_006","name":"Maria A","product":"T3 Ton Max","channel":"READY_DELIVERY","paymentMethod":"CARD","amount":310.0,"status":"REVERSED","createdAt":"2026-03-12T00:15:50Z"},
              {"id":"ind_007","name":"João B","product":"T3 Ton Max","channel":"TON_IN_HAND","paymentMethod":"BOLETO","amount":310.0,"status":"VALID","createdAt":"2026-03-11T20:32:00Z"},
              {"id":"ind_008","name":"Lucas D","product":"T3 Ton Max","channel":"TON_IN_HAND","paymentMethod":"CARD","amount":310.0,"status":"INVALID","createdAt":"2026-03-11T17:08:27Z"},
              {"id":"ind_012","name":"Bruno T","product":"Capital de Giro","channel":"REFERRAL_LINK","paymentMethod":"BOLETO","amount":2200.0,"status":"VALID","createdAt":"2026-03-06T22:55:21Z"},
              {"id":"ind_014","name":"Diego F","product":"Maquininha Pro","channel":"TON_IN_HAND","paymentMethod":"BOLETO","amount":840.0,"status":"VALID","createdAt":"2026-03-04T13:27:13Z"},
              {"id":"ind_019","name":"Vanessa Q","product":"T3 Ton Max","channel":"REFERRAL_LINK","paymentMethod":"CARD","amount":310.0,"status":"VALID","createdAt":"2026-03-01T01:30:17Z"}
            ]
        """.trimIndent()
    }
}
