package com.gaen17.admez.presentation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gaen17.admez.R
import com.gaen17.admez.ui.theme.*

@Composable
fun Apariencia(modo:Modo,paleta:Paleta,alModo:(Modo)->Unit,alColor:(Paleta)->Unit,cerrar:()->Unit) {
    AlertDialog(onDismissRequest=cerrar,title={Text("Apariencia")},text={
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("Tema",fontWeight=FontWeight.Bold)
            Modo.entries.forEach { m ->
                Row(Modifier.fillMaxWidth().clickable { alModo(m) }.heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                    RadioButton(m==modo,null)
                    Text(m.titulo,Modifier.padding(start=12.dp))
                }
            }
            HorizontalDivider()
            Text("Color",Modifier.padding(vertical=12.dp),fontWeight=FontWeight.Bold)
            Paleta.entries.chunked(2).forEach { fila ->
                Row(Modifier.fillMaxWidth().padding(bottom=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    fila.forEach { p ->
                        val activo = p==paleta
                        val forma=RoundedCornerShape(12.dp)
                        Column(Modifier.weight(1f).clip(forma).border(if(activo) 2.dp else 1.dp,
                            if(activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,forma)
                            .clickable { alColor(p) }.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            Row {
                                Box(Modifier.size(23.dp).background(p.acento,CircleShape))
                                Box(Modifier.size(23.dp).background(p.suave,CircleShape))
                            }
                            Text((if(activo) "✓ " else "")+p.titulo,Modifier.padding(top=5.dp),fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
        }
    },confirmButton={TextButton(cerrar){Text("Listo")}})
}

@Composable
fun Marca(grande:Boolean=false) {
    val color=MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(if(grande) 74.dp else 28.dp)) {
        val w=size.width
        for(j in 0..2) {
            val x=w*(0.14f+j*0.31f)
            drawLine(color.copy(alpha=if(grande) .34f+j*.33f else 1f),
                Offset(x,w*(.84f-.07f*j)),Offset(x+w*(.08f+.06f*j),w*(.61f-.23f*j)),
                w*.19f,StrokeCap.Round)
        }
    }
}

@Composable
fun Cabecera(i:Int) {
    val c=MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(vertical=5.dp)) {
            Text(listOf("SERVICIOS","TU CARRITO","SERVICIOS","PANEL","PEDIDOS","PERFIL")[i],
                Modifier.rotate(-2f).background(c.primaryContainer,RoundedCornerShape(3.dp)).padding(horizontal=9.dp,vertical=4.dp),
                color=c.onPrimaryContainer,fontWeight=FontWeight.Black,fontSize=27.sp,lineHeight=32.sp,letterSpacing=(-.6).sp)
            if(i==0) Text("para tu negocio",Modifier.padding(top=7.dp,start=3.dp),fontWeight=FontWeight.Bold,color=c.onSurfaceVariant)
        }
        Marca(true)
    }
}

@Composable
fun Ficha(tipo:String,nombre:String,descripcion:String,precio:String,acciones:@Composable ()->Unit) {
    val c=MaterialTheme.colorScheme
    val oscuro=c.background.luminance()<.5f
    val forma=RoundedCornerShape(14.dp)
    val (icono,tono)=when {
        tipo.contains("plan",true) && !tipo.contains("plantilla",true) -> R.drawable.ic_panel to c.primaryContainer
        tipo.contains("plantilla",true) -> R.drawable.ic_stock to Color(0xffffce78)
        else -> R.drawable.ic_chat to Color(0xffc8bcff)
    }
    val fondo=Brush.linearGradient(listOf(tono.copy(alpha=if(oscuro) .12f else 0f).compositeOver(c.surface),c.surface))
    Box(Modifier.fillMaxWidth().padding(end=4.dp,bottom=4.dp)) {
        Box(Modifier.matchParentSize().offset(4.dp,4.dp).background(if(oscuro) Color.Black else c.onSurface,forma))
        Column(Modifier.fillMaxWidth().background(fondo,forma).border(if(oscuro) 1.dp else 1.7.dp,c.outline,forma).padding(15.dp,13.dp,15.dp,8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Icon(painterResource(icono),tipo,Modifier.size(43.dp).background(tono,RoundedCornerShape(10.dp))
                    .border(1.5.dp,Color(0xff102e26),RoundedCornerShape(10.dp)).padding(9.dp),tint=Color(0xff102e26))
                Column(Modifier.weight(1f).padding(start=11.dp)) {
                    Text(nombre,fontSize=18.sp,lineHeight=22.sp,fontWeight=FontWeight.Black)
                    Text(descripcion,Modifier.padding(top=4.dp),color=c.onSurfaceVariant,fontSize=14.sp,lineHeight=18.sp)
                }
            }
            HorizontalDivider(Modifier.padding(top=12.dp,bottom=5.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val grande=maxWidth<255.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale>1.18f || precio.length>10
                if(grande) Column {
                    Text(precio,fontWeight=FontWeight.Black,fontSize=21.sp)
                    acciones()
                } else Row(verticalAlignment=Alignment.CenterVertically) {
                    Text(precio,Modifier.weight(1f),fontWeight=FontWeight.Black,fontSize=21.sp)
                    acciones()
                }
            }
        }
    }
}
