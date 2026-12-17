package com.gaen17.admez.ui.theme

import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color

enum class Paleta(val titulo: String, val tinta: Color, val acento: Color, val suave: Color, val fondo: Color) {
    JADE("Jade",Color(0xff102e26),Color(0xff006951),Color(0xff8bedbd),Color(0xfff8faf3)),
    AZUL("Azul",Color(0xff112948),Color(0xff1855ab),Color(0xff93ceff),Color(0xfff4f8ff)),
    VIOLETA("Violeta",Color(0xff2c1b47),Color(0xff6536aa),Color(0xffcfb4ff),Color(0xfffaf6ff)),
    CORAL("Coral",Color(0xff451d23),Color(0xffad3541),Color(0xffffafa0),Color(0xfffff7f3));

    fun colores(oscuro:Boolean): ColorScheme {
        val base = if(oscuro) darkColorScheme(
            primary=suave,onPrimary=tinta,background=Color(0xff111414),onBackground=Color(0xfff7f6ec),
            surface=Color(0xff1d2221),onSurface=Color(0xfff7f6ec),onSurfaceVariant=Color(0xffbdc9c4),
            surfaceContainer=Color(0xff1d2221),surfaceContainerHigh=Color(0xff272b2c),
            outline=Color(0xff84938e),outlineVariant=Color(0xff495650)
        ) else lightColorScheme(
            primary=acento,onPrimary=Color.White,background=fondo,onBackground=tinta,
            surface=Color.White,onSurface=tinta,onSurfaceVariant=Color(0xff465556),
            surfaceContainer=Color.White,surfaceContainerHigh=fondo,
            outline=tinta,outlineVariant=Color(0xffc5d3cb)
        )
        return base.copy(primaryContainer=suave,onPrimaryContainer=tinta,
            secondaryContainer=suave,onSecondaryContainer=tinta)
    }
}
