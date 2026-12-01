package br.com.maignardi.indicacoes

import android.app.Application
import br.com.maignardi.indicacoes.di.initKoin

class IndicacoesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
