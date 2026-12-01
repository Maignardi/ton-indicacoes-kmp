package br.com.maignardi.indicacoes.data.repository

import br.com.maignardi.indicacoes.data.datasource.StatementsDataSource
import br.com.maignardi.indicacoes.data.dto.StatementDto
import br.com.maignardi.indicacoes.data.mapper.StatementMapper
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

class ReferralRepositoryImpl(
    private val dataSource: StatementsDataSource,
    private val mapper: StatementMapper,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : ReferralRepository {

    private var cachedReferrals: List<Referral>? = null

    override suspend fun getReferrals(forceRefresh: Boolean): Result<List<Referral>> {
        val current = cachedReferrals
        if (!forceRefresh && current != null) {
            return Result.success(current)
        }

        return try {
            val rawJson = dataSource.fetchStatementsJson()
            val referrals = json.decodeFromString<List<StatementDto>>(rawJson)
                .mapNotNull(mapper::toDomainOrNull)
            cachedReferrals = referrals
            Result.success(referrals)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReferralById(id: String): Result<Referral?> {
        return getReferrals().map { referrals ->
            referrals.firstOrNull { it.id == id }
        }
    }
}
