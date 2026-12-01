package br.com.maignardi.indicacoes

import androidx.compose.ui.window.ComposeUIViewController
import br.com.maignardi.indicacoes.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}
