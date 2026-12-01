package br.com.maignardi.indicacoes

import androidx.compose.runtime.Composable
import br.com.maignardi.indicacoes.presentation.navigation.AppNavHost
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

@Composable
fun App() {
    TonTheme {
        AppNavHost()
    }
}
