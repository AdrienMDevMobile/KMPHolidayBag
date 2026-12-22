package m.adrien.kmpholiday

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import m.adrien.kmpholiday.di.initKoin

//Cliquer ici pour run la config JVM
fun main() {
    // Initialize Koin
    initKoin()
    
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Sac de voyage",
        ) {
            App()
        }
    }
}