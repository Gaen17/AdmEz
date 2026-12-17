package com.gaen17.admez.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.ui.text.font.*
import com.gaen17.admez.R

val Lato = FontFamily(Font(R.font.lato_regular),Font(R.font.lato_bold,FontWeight.Bold),Font(R.font.lato_black,FontWeight.Black))
private val fuentes = Typography().let { it.copy(
    bodyLarge=it.bodyLarge.copy(fontFamily=Lato),
    bodyMedium=it.bodyMedium.copy(fontFamily=Lato),
    titleLarge=it.titleLarge.copy(fontFamily=Lato,fontWeight=FontWeight.Black),
    labelLarge=it.labelLarge.copy(fontFamily=Lato,fontWeight=FontWeight.Bold),
    labelMedium=it.labelMedium.copy(fontFamily=Lato,fontWeight=FontWeight.Bold)
) }

enum class Modo(val titulo: String) { SISTEMA("Sistema"), CLARO("Claro"), OSCURO("Oscuro") }

@Composable
fun AdmEzTheme(modo: Modo, paleta: Paleta, content: @Composable () -> Unit) {
    val oscuro = when(modo) {
        Modo.SISTEMA -> isSystemInDarkTheme()
        Modo.OSCURO -> true
        Modo.CLARO -> false
    }
    val vista = LocalView.current
    SideEffect {
        val ventana = (vista.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(ventana,vista).apply {
            isAppearanceLightStatusBars = !oscuro
            isAppearanceLightNavigationBars = !oscuro
        }
    }
    MaterialTheme(colorScheme=paleta.colores(oscuro),typography=fuentes,content=content)
}

