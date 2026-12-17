package com.gaen17.admez.presentation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.*
import com.gaen17.admez.domain.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@Composable
private fun Bloque(content:@Composable ColumnScope.()->Unit) {
    val c=MaterialTheme.colorScheme
    val forma=RoundedCornerShape(14.dp)
    Box(Modifier.fillMaxWidth().padding(end=4.dp,bottom=4.dp)) {
        Box(Modifier.matchParentSize().offset(4.dp,4.dp).background(c.onBackground.copy(alpha=.65f),forma))
        Column(Modifier.fillMaxWidth().background(c.surface,forma).border(1.5.dp,c.outline,forma).padding(16.dp),
            verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
    }
}

@Composable
fun Panel(vm:TiendaVM) {
    val resumen=remember(vm.ordenes){Resumen(vm.ordenes)}
    val c=MaterialTheme.colorScheme
    Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
        if(vm.historial.isNotEmpty()) Text(vm.historial)
        Bloque {
            Text("Ventas completadas",fontWeight=Bold)
            Text(dinero(resumen.ventas),fontWeight=Bold,fontSize=31.sp,lineHeight=38.sp,color=c.primary)
            Text("Importe de pedidos completados, sin verificar pagos.",fontSize=13.sp,lineHeight=18.sp,color=c.onSurfaceVariant)
            HorizontalDivider()
            val filas=listOf("Recibidos" to vm.ordenes.size,"Pendientes" to resumen.pendientes,
                "Completados" to resumen.completados.size,"Cancelados" to vm.ordenes.count { it.estado=="cancelado" })
            filas.forEach { (label,num) ->
                Row { Text(label,Modifier.weight(1f)); Text(num.toString(),fontWeight=Bold) }
            }
        }
        Bloque {
            Text("Más solicitados",fontSize=19.sp,fontWeight=Bold)
            Text("Unidades en pedidos pendientes y completados",fontSize=13.sp,lineHeight=18.sp)
            val max=resumen.populares.firstOrNull()?.second ?: 1
            if(resumen.populares.isEmpty()) Text("Aún no hay solicitudes.")
            resumen.populares.take(5).forEach { (nombre,n) ->
                Row { Text(nombre,Modifier.weight(1f)); Text(n.toString(),fontWeight=Bold) }
                LinearProgressIndicator(progress={n.toFloat()/max},modifier=Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun Registro(vm:TiendaVM,o:Orden) {
    var decision by remember { mutableStateOf("") }
    val c=MaterialTheme.colorScheme
    val fecha=remember(o.fecha){ SimpleDateFormat("dd MMM yyyy · HH:mm",Locale.forLanguageTag("es-PE")).format(Date(o.fecha)) }
    Bloque {
        Text(o.estado.replaceFirstChar { it.uppercase() },Modifier.background(c.primaryContainer,RoundedCornerShape(7.dp)).padding(9.dp,4.dp),color=c.onPrimaryContainer,fontWeight=Bold)
        Text(fecha,fontWeight=Bold)
        Text("Pedido "+o.id,fontSize=13.sp,color=c.onSurfaceVariant)
        HorizontalDivider()
        o.items.forEach { linea ->
            Row {
                Text(linea.cantidad.toString()+" × "+linea.servicio.nombre,Modifier.weight(1f))
                Text(dinero(linea.subtotal/100.0))
            }
        }
        Row { Text("Total",Modifier.weight(1f),fontWeight=Bold);Text(dinero(o.total),fontWeight=Bold) }
        if(vm.admin && o.estado=="pendiente"){
            Button({decision="completado"},Modifier.fillMaxWidth(),enabled=!vm.ocupado,shape=RoundedCornerShape(10.dp)){Text("Marcar como completado")}
            TextButton({decision="cancelado"},enabled=!vm.ocupado){Text("Cancelar pedido",color=c.error)}
        }
    }
    if(decision.isNotEmpty()) AlertDialog(onDismissRequest={decision=""},
        title={Text("¿Marcar como "+decision+"?")},text={Text("Pedido "+o.id+" por "+dinero(o.total)+". Este cambio es definitivo.")},
        confirmButton={TextButton({vm.estado(o,decision);decision=""}){Text("Confirmar")}},
        dismissButton={TextButton({decision=""}){Text("Volver")}})
}

@Composable
fun Perfil(vm:TiendaVM,apariencia:()->Unit){
    val s=vm.sesion
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    if(s==null){Text("Sin sesión. Pulsa Actualizar para conectar.");return}
    var nombre by remember(s.uid,s.nombre){mutableStateOf(s.nombre)}
    var salir by remember { mutableStateOf(false) }
    Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Bloque {
            Text(if(vm.admin)"Administrador" else if(vm.modoCliente)"Vista de cliente" else "Cliente",fontWeight=Bold,fontSize=20.sp)
            Text(s.correo ?: "Sesión de invitado")
            OutlinedTextField(nombre,{if(it.length<=50) nombre=it},label={Text("Nombre para mostrar")},singleLine=true,modifier=Modifier.fillMaxWidth())
            TextButton({vm.alias(nombre)},enabled=!vm.ocupado && nombre.isNotBlank() && nombre.trim()!=s.nombre){Text("Guardar nombre")}
            if(s.administra) OutlinedButton({vm.alternar()},Modifier.fillMaxWidth(),enabled=!vm.ocupado) {
                Text(if(vm.admin)"Ver como cliente" else "Volver a administración")
            }
            TextButton(apariencia){Text("Cambiar apariencia")}
        }
        Bloque {
            if(s.anonimo) {
                Text("Conserva tu acceso",fontWeight=Bold)
                Text(if(s.administra) "Vincula únicamente tu propia cuenta. Obtendrá acceso de administrador y a tus pedidos."
                     else "Vincula Google para recuperar tus pedidos desde otro dispositivo.")
                Button({scope.launch { elegirGoogle(ctx,vm,false) }},Modifier.fillMaxWidth(),enabled=!vm.ocupado){Text("Continuar con Google")}
            } else {
                Text("Cuenta vinculada con Google")
                OutlinedButton({salir=true},enabled=!vm.ocupado){Text("Cerrar sesión")}
            }
        }
    }
    if(vm.conflicto) AlertDialog(onDismissRequest={vm.conflicto=false},title={Text("La cuenta ya existe")},
        text={Text(if(s.administra) "Elige otra cuenta sin vincular para conservar la administración de este dispositivo."
            else "Entrar en esa cuenta dejará atrás los pedidos y el perfil de invitado de esta instalación. Puedes cancelar y vincular otra cuenta.")},
        confirmButton={TextButton({vm.conflicto=false;if(!s.administra)scope.launch { elegirGoogle(ctx,vm,true) }}){Text(if(s.administra)"Entendido" else "Entrar en cuenta existente")}},
        dismissButton={TextButton({vm.conflicto=false}){Text("Cancelar")}})
    if(salir) AlertDialog(onDismissRequest={salir=false},title={Text("¿Cerrar sesión?")},text={Text("Volverás como invitado y se vaciará el carrito local.")},
        confirmButton={TextButton({salir=false;vm.salir()}){Text("Cerrar sesión")}},dismissButton={TextButton({salir=false}){Text("Volver")}})
}
