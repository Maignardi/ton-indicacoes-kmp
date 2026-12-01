package br.com.maignardi.indicacoes.presentation

import app.cash.turbine.test
import br.com.maignardi.indicacoes.domain.model.DateRange
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.PeriodFilter
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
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
class ReferralsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val brt = TimeZone.of("America/Sao_Paulo")
    private val referenceDate = LocalDate(2026, 3, 12)

    private val sampleReferrals = listOf(
        Referral(
            id = "ind_001",
            name = "Gabrielle V",
            product = "T3 Ton Max",
            channel = ReferralChannel.REFERRAL_LINK,
            paymentMethod = PaymentMethod.BOLETO,
            amountCents = 31000L,
            status = ReferralStatus.VALID,
            createdAt = Instant.parse("2026-03-12T14:42:10Z"),
        ),
        Referral(
            id = "ind_002",
            name = "Joca C",
            product = "T3 Ton Max",
            channel = ReferralChannel.REFERRAL_LINK,
            paymentMethod = PaymentMethod.CARD,
            amountCents = 31000L,
            status = ReferralStatus.PENDING,
            createdAt = Instant.parse("2026-03-12T13:15:33Z"),
        ),
        Referral(
            id = "ind_012",
            name = "Bruno T",
            product = "Capital de Giro",
            channel = ReferralChannel.REFERRAL_LINK,
            paymentMethod = PaymentMethod.BOLETO,
            amountCents = 220000L,
            status = ReferralStatus.VALID,
            createdAt = Instant.parse("2026-03-06T22:55:21Z"),
        ),
        Referral(
            id = "ind_019",
            name = "Vanessa Q",
            product = "T3 Ton Max",
            channel = ReferralChannel.REFERRAL_LINK,
            paymentMethod = PaymentMethod.CARD,
            amountCents = 31000L,
            status = ReferralStatus.VALID,
            createdAt = Instant.parse("2026-03-01T01:30:17Z"),
        ),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: ReferralRepository): ReferralsViewModel {
        return ReferralsViewModel(
            repository = repository,
            filterReferrals = FilterReferralsUseCase(),
            groupReferralsByDate = GroupReferralsByDateUseCase(),
            calculateSummary = CalculateReferralSummaryUseCase(),
            referenceDate = referenceDate,
            timeZone = brt,
        )
    }

    @Test
    fun loadsCurrentMonthAndComputesCoherentSummary() = runTest {
        val repository = FakeReferralRepository(Result.success(sampleReferrals))
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            assertEquals(ReferralsContentState.Loading, awaitItem().content)

            val loadedState = awaitItem()
            val content = assertIs<ReferralsContentState.Loaded>(loadedState.content)
            assertEquals(2, content.groups.size)
            assertEquals(2, loadedState.summary.validCount)
            assertEquals(251000L, loadedState.summary.validTotalCents)
        }
    }

    @Test
    fun updatesSummaryAndGroupsWhenFilteringByStatusAndPeriod() = runTest {
        val repository = FakeReferralRepository(Result.success(sampleReferrals))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(ReferralsUiEvent.ToggleStatus(ReferralStatus.PENDING))

        val pendingState = viewModel.uiState.value
        val pendingContent = assertIs<ReferralsContentState.Loaded>(pendingState.content)
        assertEquals(1, pendingContent.groups.size)
        assertEquals(listOf("ind_002"), pendingContent.groups.first().items.map { it.id })
        assertEquals(0, pendingState.summary.validCount)
        assertEquals(0L, pendingState.summary.validTotalCents)

        viewModel.onEvent(ReferralsUiEvent.SelectPeriod(PeriodFilter.PREVIOUS_MONTH))
        assertEquals(ReferralsContentState.EmptyFilterResult, viewModel.uiState.value.content)

        viewModel.onEvent(ReferralsUiEvent.ClearFilters)
        val resetState = viewModel.uiState.value
        assertEquals(PeriodFilter.CURRENT_MONTH, resetState.filter.period)
        assertTrue(resetState.filter.statuses.isEmpty())
        assertEquals(2, resetState.summary.validCount)
        assertEquals(1, repository.forceRefreshCalls.size)
    }

    @Test
    fun appliesCustomDateRangeAndPreservesPeriodAndStatusWhenClearingExtraFilters() = runTest {
        val repository = FakeReferralRepository(Result.success(sampleReferrals))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        val customRange = DateRange(
            start = LocalDate(2026, 2, 28),
            end = LocalDate(2026, 3, 6),
        )
        viewModel.onEvent(ReferralsUiEvent.SelectCustomDateRange(customRange))
        viewModel.onEvent(ReferralsUiEvent.ToggleStatus(ReferralStatus.VALID))

        val customState = viewModel.uiState.value
        assertEquals(PeriodFilter.CUSTOM, customState.filter.period)
        assertEquals(customRange, customState.filter.customDateRange)
        assertEquals(2, customState.summary.validCount)
        assertEquals(251000L, customState.summary.validTotalCents)

        viewModel.onEvent(
            ReferralsUiEvent.ApplyExtraFilters(
                channels = setOf(ReferralChannel.REFERRAL_LINK),
                paymentMethods = setOf(PaymentMethod.CARD),
            ),
        )
        assertEquals(1, viewModel.uiState.value.summary.validCount)
        assertEquals(31000L, viewModel.uiState.value.summary.validTotalCents)

        viewModel.onEvent(ReferralsUiEvent.ClearExtraFilters)
        val afterClearExtra = viewModel.uiState.value
        assertEquals(PeriodFilter.CUSTOM, afterClearExtra.filter.period)
        assertEquals(setOf(ReferralStatus.VALID), afterClearExtra.filter.statuses)
        assertTrue(afterClearExtra.filter.channels.isEmpty())
        assertTrue(afterClearExtra.filter.paymentMethods.isEmpty())
        assertEquals(2, afterClearExtra.summary.validCount)
    }

    @Test
    fun handlesErrorAndRecoversOnRetry() = runTest {
        val repository = FakeReferralRepository(Result.failure(IllegalStateException("boom")))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertIs<ReferralsContentState.Error>(viewModel.uiState.value.content)
        assertEquals(0, viewModel.uiState.value.summary.validCount)

        repository.nextResult = Result.success(sampleReferrals)
        viewModel.onEvent(ReferralsUiEvent.Retry)
        advanceUntilIdle()

        assertIs<ReferralsContentState.Loaded>(viewModel.uiState.value.content)
        assertEquals(2, viewModel.uiState.value.summary.validCount)
    }

    @Test
    fun emitsEmptyDatasetWhenRepositoryReturnsEmptyList() = runTest {
        val repository = FakeReferralRepository(Result.success(emptyList()))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertEquals(ReferralsContentState.EmptyDataset, viewModel.uiState.value.content)
    }

    @Test
    fun togglesValuesVisibility() = runTest {
        val repository = FakeReferralRepository(Result.success(sampleReferrals))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isValuesVisible)
        viewModel.onEvent(ReferralsUiEvent.ToggleValuesVisibility)
        assertFalse(viewModel.uiState.value.isValuesVisible)
        viewModel.onEvent(ReferralsUiEvent.ToggleValuesVisibility)
        assertTrue(viewModel.uiState.value.isValuesVisible)
    }

    @Test
    fun triggersForceRefreshWithoutClearingLoadedContent() = runTest {
        val repository = FakeReferralRepository(Result.success(sampleReferrals))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertEquals(listOf(false), repository.forceRefreshCalls)

        viewModel.onEvent(ReferralsUiEvent.Refresh)
        advanceUntilIdle()

        assertEquals(listOf(false, true), repository.forceRefreshCalls)
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertIs<ReferralsContentState.Loaded>(viewModel.uiState.value.content)
        assertEquals(2, viewModel.uiState.value.summary.validCount)
    }

    private class FakeReferralRepository(
        var nextResult: Result<List<Referral>>,
    ) : ReferralRepository {
        val forceRefreshCalls = mutableListOf<Boolean>()

        override suspend fun getReferrals(forceRefresh: Boolean): Result<List<Referral>> {
            forceRefreshCalls += forceRefresh
            return nextResult
        }

        override suspend fun getReferralById(id: String): Result<Referral?> {
            return nextResult.map { list -> list.firstOrNull { it.id == id } }
        }
    }
}
