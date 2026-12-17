package com.gaen17.admez.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.*
import androidx.navigation.compose.*
import com.gaen17.admez.domain.*
import java.util.Locale

import com.gaen17.admez.R
import com.gaen17.admez.ui.theme.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

internal fun dinero(n: Double) = "S/ %.2f".format(Locale.US,n)

@Composable
fun TiendaApp(vm: TiendaVM) {
    key(vm.admin,vm.sesion?.uid) { Contenido(vm) }
}

@Composable
private fun Contenido(vm:TiendaVM) {
    val nav = rememberNavController()
    val tabs = if(vm.admin) listOf("Panel","Servicios","Pedidos","Perfil") else listOf("Catálogo","Carrito","Pedidos","Perfil")
    val iconos=if(vm.admin) listOf(R.drawable.ic_panel,R.drawable.gestion,R.drawable.ic_pedidos,R.drawable.ic_perfil)
        else listOf(R.drawable.catalogo,R.drawable.carrito,R.drawable.ic_pedidos,R.drawable.ic_perfil)
    val pagina = nav.currentBackStackEntryAsState().value?.destination?.route ?: tabs.first()
    var editar by remember { mutableStateOf<Servicio?>(null) }
    var borrar by remember { mutableStateOf<Servicio?>(null) }
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("apariencia",0) }
    var modo by remember { mutableStateOf(Modo.entries.find { it.name == prefs.getString("tema",null) } ?: Modo.SISTEMA) }
    var menu by remember { mutableStateOf(false) }
    var paleta by remember { mutableStateOf(Paleta.entries.find { it.name==prefs.getString("color",null) } ?: Paleta.JADE) }
    AdmEzTheme(modo,paleta) {
        if(menu) Apariencia(modo,paleta,{
            modo=it
            prefs.edit().putString("tema",it.name).apply()
        },{
            paleta=it
            prefs.edit().putString("color",it.name).apply()
        },{menu=false})
        val colores = MaterialTheme.colorScheme
        val teal = colores.primary
        val ink = colores.onSurface
        Scaffold(bottomBar = {
            NavigationBar(containerColor=colores.surface) {
                tabs.forEachIndexed { i,t ->
                    NavigationBarItem(selected=pagina==t, onClick={
                        nav.navigate(t) { popUpTo(tabs.first()); launchSingleTop=true }
                    }, icon={ IconoMenu(iconos[i],pagina==t,if(t=="Carrito") vm.carrito.sumOf { it.cantidad } else 0) },
                        label={ Text(if(!vm.admin && i==1 && vm.carrito.isNotEmpty()) "Carrito ("+vm.carrito.sumOf { it.cantidad }+")" else t) },
                        colors=NavigationBarItemDefaults.colors(indicatorColor=colores.secondaryContainer))
                }
            }
        }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().wrapContentWidth().widthIn(max=640.dp).fillMaxWidth().padding(horizontal=18.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Marca()
                    Text("AdmEz",Modifier.weight(1f).padding(start=7.dp),fontSize=23.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Black,color=ink)
                    IconButton({menu=true}) { Icon(painterResource(R.drawable.tema),"Apariencia") }
                    IconButton({vm.cargar()},enabled=!vm.ocupado) { Icon(painterResource(R.drawable.recargar),"Actualizar") }
                }
                Box(Modifier.fillMaxWidth().height(4.dp)) {
                    androidx.compose.animation.AnimatedVisibility(vm.ocupado,enter=fadeIn(tween(100)),exit=fadeOut(tween(120))) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
                NavHost(nav,tabs.first(),
                    enterTransition={
                        val avance=tabs.indexOf(targetState.destination.route)-tabs.indexOf(initialState.destination.route)
                        fadeIn(tween(190)) + slideInHorizontally(tween(240)) { if(avance>0) it/12 else -it/12 }
                    },
                    exitTransition={ fadeOut(tween(115)) + scaleOut(tween(155),targetScale=.985f) }
                ) {
                    tabs.forEach { t -> composable(t) {
                        val i=when(t) { "Catálogo"->0; "Carrito"->1; "Servicios"->2; "Panel"->3; "Pedidos"->4; else->5 }
                        LazyColumn(verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(vertical=12.dp)) {
                            item {
                                Column(Modifier.fillMaxWidth().padding(vertical=4.dp)) {
                                    Cabecera(i)
                                    if(i==1) {
                                        Row(Modifier.fillMaxWidth().padding(top=12.dp).background(colores.primaryContainer,RoundedCornerShape(16.dp)).padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                                            Text("Total",Modifier.weight(1f),color=colores.onPrimaryContainer)
                                            Cifra(vm.carrito.sumOf { it.subtotal },true)
                                        }
                                    }
                                }
                            }
                            if(i>=3) {
                                when(i) {
                                    3 -> item { Panel(vm) }
                                    4 -> {
                                        if(vm.historial.isNotEmpty()) item { Text(vm.historial) }
                                        items(vm.ordenes,key={it.id}) { Box(Modifier.animateItem()) { Registro(vm,it) } }
                                    }
                                    else -> item { Perfil(vm){menu=true} }
                                }
                                return@LazyColumn
                            }
                            if(vm.omitidos>0) item { Text("Servicios que no se pudieron cargar: "+vm.omitidos,color=colores.error) }
                            if(vm.error && !vm.ocupado) item { Text("Catálogo sin actualizar. Pulsa Actualizar para reintentar.") }
                            if(i==2) item { Button({editar=Servicio()},enabled=!vm.ocupado) { Text("+ Nuevo servicio") } }
                            val datos = if(i==1) vm.carrito.map { it.servicio } else vm.lista
                            if(datos.isEmpty() && !vm.ocupado) item {
                                Text(if(i==1) "Aún no agregaste servicios." else "Sin servicios disponibles.")
                                if(i==1) TextButton({nav.popBackStack(tabs.first(),false)}) { Text("Explorar catálogo") }
                            }
                            items(datos,key={it.id}) { s ->
                                val n = vm.carrito.find { it.servicio.id==s.id }?.cantidad ?: 0
                                Column(Modifier.animateItem()) {
                                Ficha(s.tipo,s.nombre,s.descripcion,dinero(if(i==1) s.precio*n else s.precio)) {
                                    when {
                                        i==2 -> Row {
                                            TextButton({editar=s},enabled=!vm.ocupado){ Text("Editar") }
                                            TextButton({borrar=s},enabled=!vm.ocupado){ Text("Eliminar",color=colores.error) }
                                        }
                                        n==0 -> Button({vm.cambiar(s,1)},shape=RoundedCornerShape(10.dp),enabled=!vm.ocupado) {
                                            Text("+  Agregar",fontWeight=Bold,fontSize=16.sp)
                                        }
                                        else -> Row(verticalAlignment=Alignment.CenterVertically) {
                                            OutlinedIconButton({vm.cambiar(s,-1)},modifier=Modifier.semantics { contentDescription="Disminuir cantidad de "+s.nombre },enabled=!vm.ocupado){ Text("−",fontSize=20.sp) }
                                            Cifra(n.toLong())
                                            FilledIconButton({vm.cambiar(s,1)},modifier=Modifier.semantics { contentDescription="Aumentar cantidad de "+s.nombre },enabled=!vm.ocupado && n<99){ Text("+",fontSize=20.sp) }
                                        }
                                    }
                                }
                                if(i==1) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                                    Text("$n × "+dinero(s.precio),Modifier.weight(1f),color=teal)
                                    TextButton({vm.cambiar(s,-n)},enabled=!vm.ocupado){Text("Quitar")}
                                }
                                }
                            }
                            if(i==1 && datos.isNotEmpty()) item {
                                Button({vm.comprar()},Modifier.fillMaxWidth(),enabled=vm.sesion!=null && !vm.ocupado && !vm.error) {
                                    Text("Confirmar pedido · "+dinero(Pedido(vm.carrito).total))
                                }
                            }
                        }
                    } }
                }
            }
        }
        if(vm.aviso.isNotEmpty() && editar==null) AlertDialog(onDismissRequest={vm.aviso=""},text={Text(vm.aviso)},confirmButton={TextButton({vm.aviso=""}){Text("Aceptar")}})
        borrar?.let { s ->
            AlertDialog(onDismissRequest={borrar=null},text={Text("¿Eliminar "+s.nombre+"?")},
                dismissButton={TextButton({borrar=null}){Text("Cancelar")}},
                confirmButton={TextButton({vm.guardar(s,true); borrar=null}){Text("Eliminar")}})
        }
        editar?.let { s ->
            var campos by remember { mutableStateOf(listOf(s.nombre,s.tipo,s.descripcion,if(s.id.isEmpty()) "" else "%.2f".format(Locale.US,s.precio))) }
            val precio = campos.last().replace(',','.').toDoubleOrNull() ?: 0.0
            val limites=listOf(120,60,1000)
            val servicio=Servicio(s.id,campos[2].trim(),campos[0].trim(),precio,campos[1].trim())
            val precioValido=precio>0 && campos.last().matches(Regex("[0-9]{1,8}([.,][0-9]{1,2})?"))
            AlertDialog(onDismissRequest={if(!vm.ocupado) editar=null},title={Text("Servicio")},text={
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    campos.forEachIndexed { j,v ->
                        val exceso=j<3 && v.trim().length>limites[j]
                        OutlinedTextField(v,{ campos=campos.toMutableList().apply { set(j,it) } },
                            enabled=!vm.ocupado,isError=exceso || (j==3 && v.isNotBlank() && !precioValido),
                            label={Text(listOf("Nombre","Tipo","Descripción","Precio en soles")[j])},singleLine=j!=2)
                        if(exceso) Text("Máximo "+limites[j]+" caracteres.",color=colores.error)
                    }
                    Text("Precio positivo con hasta dos decimales.",fontSize=12.sp)
                    if(vm.aviso.isNotBlank()) Text(vm.aviso,color=colores.error)
                }
            },dismissButton={TextButton({editar=null},enabled=!vm.ocupado){Text("Cancelar")}},confirmButton={
                Button({
                    vm.guardar(servicio,false) { editar=null }
                },enabled=!vm.ocupado && servicio.valido() && precioValido){Text(if(vm.ocupado) "Guardando…" else "Guardar")}
            })
        }
    }
}
