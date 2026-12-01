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
import java.io.File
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
class RealStatementsJsonTest {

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
    fun realStatementsJsonMatchesReferenceScreenAndTimezoneBoundaries() = runTest(testDispatcher) {
        val jsonFile = File("src/commonMain/composeResources/files/statements.json")
        assertTrue(jsonFile.exists(), "statements.json should exist at ${jsonFile.absolutePath}")

        val repository = ReferralRepositoryImpl(
            dataSource = object : StatementsDataSource {
                override suspend fun fetchStatementsJson(): String = jsonFile.readText()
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

        val marchState = viewModel.uiState.value
        assertEquals(4, marchState.summary.validCount)
        assertEquals(366000L, marchState.summary.validTotalCents)

        val marchLoaded = assertIs<ReferralsContentState.Loaded>(marchState.content)
        assertEquals(18, marchLoaded.groups.sumOf { it.items.size })

        val todayGroup = marchLoaded.groups[0]
        assertEquals(LocalDate(2026, 3, 12), todayGroup.date)
        assertTrue(todayGroup.isToday)
        assertEquals(
            listOf("Gabrielle V", "Joca C", "Thay S", "Uira S"),
            todayGroup.items.map { it.name },
        )

        val march11Group = marchLoaded.groups[1]
        assertEquals(LocalDate(2026, 3, 11), march11Group.date)
        assertTrue(march11Group.isYesterday)
        assertEquals(
            listOf("Igor C", "Maria A", "João B", "Lucas D"),
            march11Group.items.map { it.name },
        )

        viewModel.onEvent(ReferralsUiEvent.SelectPeriod(PeriodFilter.PREVIOUS_MONTH))
        val febState = viewModel.uiState.value
        assertEquals(11, febState.summary.validCount)
        assertEquals(341000L, febState.summary.validTotalCents)
        val febLoaded = assertIs<ReferralsContentState.Loaded>(febState.content)
        assertEquals(22, febLoaded.groups.sumOf { it.items.size })
        assertEquals(LocalDate(2026, 2, 28), febLoaded.groups.first().date)
        assertEquals(listOf("ind_019"), febLoaded.groups.first().items.map { it.id })

        viewModel.onEvent(ReferralsUiEvent.SelectPeriod(PeriodFilter.ALL))
        val allState = viewModel.uiState.value
        assertEquals(15, allState.summary.validCount)
        assertEquals(707000L, allState.summary.validTotalCents)
        val allLoaded = assertIs<ReferralsContentState.Loaded>(allState.content)
        assertEquals(40, allLoaded.groups.sumOf { it.items.size })
    }
}
