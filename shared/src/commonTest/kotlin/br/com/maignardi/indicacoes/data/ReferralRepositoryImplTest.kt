package br.com.maignardi.indicacoes.data

import br.com.maignardi.indicacoes.data.datasource.StatementsDataSource
import br.com.maignardi.indicacoes.data.mapper.StatementMapper
import br.com.maignardi.indicacoes.data.repository.ReferralRepositoryImpl
import br.com.maignardi.indicacoes.domain.model.PaymentMethod
import br.com.maignardi.indicacoes.domain.model.ReferralChannel
import br.com.maignardi.indicacoes.domain.model.ReferralStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ReferralRepositoryImplTest {

    @Test
    fun parsesValidJsonAndIgnoresUnknownFields() = runTest {
        val rawJson = """
            [
              {
                "id": "ind_001",
                "name": "Gabrielle V",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z",
                "unexpectedField": "ignored"
              }
            ]
        """.trimIndent()

        val repository = ReferralRepositoryImpl(
            dataSource = FakeDataSource(rawJson = rawJson),
            mapper = StatementMapper(),
        )

        val items = repository.getReferrals().getOrThrow()
        assertEquals(1, items.size)
        assertEquals("ind_001", items[0].id)
        assertEquals(ReferralChannel.REFERRAL_LINK, items[0].channel)
        assertEquals(PaymentMethod.BOLETO, items[0].paymentMethod)
        assertEquals(ReferralStatus.VALID, items[0].status)
        assertEquals(31000L, items[0].amountCents)
    }

    @Test
    fun cachesInMemoryAndReloadsOnForceRefresh() = runTest {
        val dataSource = FakeDataSource(rawJson = VALID_ITEM_V1)
        val repository = ReferralRepositoryImpl(
            dataSource = dataSource,
            mapper = StatementMapper(),
        )

        assertEquals(1, repository.getReferrals().getOrThrow().size)
        assertEquals(1, repository.getReferrals().getOrThrow().size)
        assertEquals(1, dataSource.fetchCalls)

        dataSource.rawJson = VALID_ITEMS_V2
        assertEquals(2, repository.getReferrals(forceRefresh = true).getOrThrow().size)
        assertEquals(2, dataSource.fetchCalls)
    }

    @Test
    fun discardsInvalidRecordsWhileKeepingValidOnes() = runTest {
        val mixedJson = """
            [
              {
                "id": "ind_001",
                "name": "Gabrielle V",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              },
              {
                "id": "ind_bad",
                "name": "Invalid",
                "product": "T3 Ton Max",
                "channel": "UNKNOWN_CHANNEL",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        val repository = ReferralRepositoryImpl(
            dataSource = FakeDataSource(rawJson = mixedJson),
            mapper = StatementMapper(),
        )

        val items = repository.getReferrals().getOrThrow()
        assertEquals(listOf("ind_001"), items.map { it.id })
    }

    @Test
    fun returnsFailureForMalformedJson() = runTest {
        val repository = ReferralRepositoryImpl(
            dataSource = FakeDataSource(rawJson = "{invalid json"),
            mapper = StatementMapper(),
        )

        assertTrue(repository.getReferrals().isFailure)
    }

    @Test
    fun returnsFailureWhenDataSourceThrows() = runTest {
        val repository = ReferralRepositoryImpl(
            dataSource = FakeDataSource(rawJson = "[]", shouldThrow = true),
            mapper = StatementMapper(),
        )

        assertTrue(repository.getReferrals().isFailure)
    }

    @Test
    fun findsReferralByIdOrReturnsNullWhenNotFound() = runTest {
        val dataSource = FakeDataSource(rawJson = VALID_ITEMS_V2)
        val repository = ReferralRepositoryImpl(
            dataSource = dataSource,
            mapper = StatementMapper(),
        )

        val found = repository.getReferralById("ind_002").getOrThrow()
        assertEquals("Joca C", found?.name)
        assertEquals(null, repository.getReferralById("ind_999").getOrThrow())
        assertEquals(1, dataSource.fetchCalls)
    }

    private class FakeDataSource(
        var rawJson: String,
        var shouldThrow: Boolean = false,
    ) : StatementsDataSource {
        var fetchCalls: Int = 0

        override suspend fun fetchStatementsJson(): String {
            fetchCalls++
            if (shouldThrow) throw IllegalStateException("source unavailable")
            return rawJson
        }
    }

    private companion object {
        val VALID_ITEM_V1 = """
            [
              {
                "id": "ind_001",
                "name": "Gabrielle V",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              }
            ]
        """.trimIndent()

        val VALID_ITEMS_V2 = """
            [
              {
                "id": "ind_001",
                "name": "Gabrielle V",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "BOLETO",
                "amount": 310.0,
                "status": "VALID",
                "createdAt": "2026-03-12T14:42:10Z"
              },
              {
                "id": "ind_002",
                "name": "Joca C",
                "product": "T3 Ton Max",
                "channel": "REFERRAL_LINK",
                "paymentMethod": "CARD",
                "amount": 310.0,
                "status": "PENDING",
                "createdAt": "2026-03-12T13:15:33Z"
              }
            ]
        """.trimIndent()
    }
}
