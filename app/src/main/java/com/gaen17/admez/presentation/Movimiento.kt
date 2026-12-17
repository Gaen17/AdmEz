package com.gaen17.admez.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
internal fun IconoMenu(recurso:Int, seleccionado:Boolean, cantidad:Int) {
    val escala=animateFloatAsState(if(seleccionado) 1.08f else 1f,
        spring(dampingRatio=.68f,stiffness=490f),label="Pestaña")
    val impulso=remember { Animatable(1f) }
    var previo by remember { mutableIntStateOf(cantidad) }
    LaunchedEffect(cantidad) {
        val sube=cantidad>previo
        previo=cantidad
        if(sube) impulso.animateTo(1.19f,tween(90))
        impulso.animateTo(1f,spring(dampingRatio=.6f,stiffness=460f))
    }
    Icon(painterResource(recurso),null,Modifier.graphicsLayer {
        scaleX=escala.value*impulso.value
        scaleY=scaleX
    })
}

@Composable
internal fun Cifra(valor:Long, total:Boolean=false) {
    AnimatedContent(valor,transitionSpec={
        val sentido=if(targetState>initialState) 1 else -1
        (slideInVertically(tween(190)) { sentido*it/2 } + fadeIn(tween(140))) togetherWith
            (slideOutVertically(tween(135)) { -sentido*it/2 } + fadeOut(tween(105)))
    },label="Importe y cantidad") { n ->
        if(total) Text(dinero(n/100.0),color=MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize=24.sp,fontWeight=FontWeight.Bold)
        else Text(" $n ",fontWeight=FontWeight.Bold)
    }
}
