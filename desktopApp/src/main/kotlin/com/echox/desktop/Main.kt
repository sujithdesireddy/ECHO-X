package com.echox.desktop
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.echox.app.EchoXApp
fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "EchoX") { EchoXApp() }
}
