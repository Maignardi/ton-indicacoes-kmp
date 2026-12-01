package br.com.maignardi.indicacoes.data.datasource

import br.com.maignardi.indicacoes.resources.Res
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface StatementsDataSource {
    suspend fun fetchStatementsJson(): String
}

class LocalStatementsDataSource(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : StatementsDataSource {

    override suspend fun fetchStatementsJson(): String = withContext(dispatcher) {
        Res.readBytes(STATEMENTS_PATH).decodeToString()
    }

    private companion object {
        const val STATEMENTS_PATH = "files/statements.json"
    }
}
