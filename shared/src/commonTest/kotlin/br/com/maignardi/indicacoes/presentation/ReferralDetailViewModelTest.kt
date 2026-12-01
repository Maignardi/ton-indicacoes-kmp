package br.com.maignardi.indicacoes.presentation

import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailUiState
import br.com.maignardi.indicacoes.presentation.detail.ReferralDetailViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ReferralDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleReferral = Referral(
        id = "ind_001",
        name = "Gabrielle V",
        product = "T3 Ton Max",
        channel = ReferralChannel.REFERRAL_LINK,
        paymentMethod = PaymentMethod.BOLETO,
        amountCents = 31000L,
        status = ReferralStatus.VALID,
        createdAt = Instant.parse("2026-03-12T14:42:10Z"),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsReferralByIdFromRepository() = runTest {
        val repository = FakeRepository(Result.success(listOf(sampleReferral)))
        val viewModel = ReferralDetailViewModel("ind_001", repository)

        assertEquals(ReferralDetailUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        val loaded = assertIs<ReferralDetailUiState.Loaded>(viewModel.uiState.value)
        assertEquals(sampleReferral, loaded.referral)
    }

    @Test
    fun emitsNotFoundWhenReferralDoesNotExist() = runTest {
        val repository = FakeRepository(Result.success(listOf(sampleReferral)))
        val viewModel = ReferralDetailViewModel("ind_999", repository)
        advanceUntilIdle()

        assertEquals(ReferralDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun emitsErrorAndRecoversOnRetry() = runTest {
        val repository = FakeRepository(Result.failure(IllegalStateException("failure")))
        val viewModel = ReferralDetailViewModel("ind_001", repository)
        advanceUntilIdle()

        assertEquals(ReferralDetailUiState.Error, viewModel.uiState.value)

        repository.result = Result.success(listOf(sampleReferral))
        viewModel.retry()
        advanceUntilIdle()

        val loaded = assertIs<ReferralDetailUiState.Loaded>(viewModel.uiState.value)
        assertEquals("ind_001", loaded.referral.id)
    }

    private class FakeRepository(
        var result: Result<List<Referral>>,
    ) : ReferralRepository {
        override suspend fun getReferrals(forceRefresh: Boolean): Result<List<Referral>> = result
        override suspend fun getReferralById(id: String): Result<Referral?> =
            result.map { list -> list.firstOrNull { it.id == id } }
    }
}
