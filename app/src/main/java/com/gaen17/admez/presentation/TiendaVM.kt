package com.gaen17.admez.presentation

import androidx.compose.runtime.*
import androidx.lifecycle.*
import com.gaen17.admez.domain.*
import kotlinx.coroutines.*

class TiendaVM(private val tienda: Tienda) : ViewModel() {
    var lista by mutableStateOf(emptyList<Servicio>())
    var carrito by mutableStateOf(emptyList<ItemCarrito>())
    var ocupado by mutableStateOf(false)
    var aviso by mutableStateOf("")
    var error by mutableStateOf(false)
    var sesion by mutableStateOf<Sesion?>(null)
        private set
    var modoCliente by mutableStateOf(false)
        private set
    val admin get() = sesion?.administra==true && !modoCliente
    var ordenes by mutableStateOf(emptyList<Orden>())
        private set
    var historial by mutableStateOf("Cargando pedidos…")
    var omitidos by mutableStateOf(0)
        private set
    var conflicto by mutableStateOf(false)
    private var escucha:kotlinx.coroutines.Job?=null
    private fun observar() {
        escucha?.cancel()
        ordenes=emptyList()
        historial="Cargando pedidos…"
        val actual=sesion ?: run { historial="Sin sesión. Pulsa Actualizar."; return }
        val todos=admin
        escucha=viewModelScope.launch {
            val espera=launch { delay(10_000); historial="Sin conexión o respuesta lenta. Pulsa Actualizar." }
            try {
                tienda.pedidos(actual,todos).collect {
                    espera.cancel()
                    if(sesion?.uid==actual.uid && admin==todos) {
                        ordenes=it.validos
                        historial=when {
                            it.omitidos>0 -> "Datos parciales. Pedidos que no se pudieron leer: "+it.omitidos
                            ordenes.isEmpty() -> "Todavía no hay pedidos."
                            else -> ""
                        }
                    }
                }
            } catch(e:kotlinx.coroutines.CancellationException) { throw e }
            catch(e:Exception) {
                registrar(e)
                ordenes=emptyList()
                historial="No se pudieron leer los pedidos. Pulsa Actualizar."
            } finally { espera.cancel() }
        }
    }
    fun alternar(){
        if(sesion?.administra!=true || ocupado) return
        modoCliente=!modoCliente
        observar()
    }
    fun estado(o:Orden, valor:String)=ejecutar {
        check(admin && o.estado=="pendiente" && valor in listOf("cancelado","completado"))
        tienda.cambiarEstado(o.id,valor)
    }
    fun alias(valor:String)=ejecutar {
        require(valor.trim().length in 1..50)
        tienda.nombre(valor.trim())
        sesion=sesion?.copy(nombre=valor.trim())
    }
    fun google(token:String, acceder:Boolean)=ejecutar {
        try {
            tienda.identificar(token,acceder)
            if(acceder) carrito=emptyList()
            nuevaSesion()
        } catch(e:CuentaExistente) { conflicto=true }
    }
    fun salir()=ejecutar {
        tienda.salir()
        carrito=emptyList()
        nuevaSesion()
    }
    private suspend fun nuevaSesion(){
        sesion=null
        modoCliente=false
        observar()
        consultar()
    }
    init { cargar() }
    fun cambiar(s: Servicio, paso: Int) {
        if (ocupado) return
        if (paso > 0 && carrito.size >= 5 && carrito.none { it.servicio.id == s.id }) {
            aviso = "Máximo cinco servicios distintos por pedido."
            return
        }
        val n = ((carrito.find { it.servicio.id == s.id }?.cantidad ?: 0) + paso).coerceIn(0,99)
        carrito = lista.mapNotNull { a ->
            if (a.id == s.id) ItemCarrito(a,n).takeIf { n > 0 }
            else carrito.find { it.servicio.id == a.id }
        }
    }
    private fun registrar(e:Exception) {
        if(e is CancellationException) throw e
        java.util.logging.Logger.getLogger("TiendaVM").warning("Operación fallida: "+e.javaClass.simpleName)
    }
    private fun ejecutar(accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        aviso = ""
        viewModelScope.launch {
            try { accion() }
            catch (e: Exception) {
                registrar(e)
                aviso = "No se pudo completar. Revisa tu conexión, los permisos y actualiza el catálogo."
            } finally { ocupado = false }
        }
    }
    private suspend fun consultar() {
        error = true
        val lote=tienda.listar()
        lista=lote.validos
        omitidos=lote.omitidos
        val anterior=carrito
        val porId=lista.associateBy { it.id }
        carrito=anterior.mapNotNull { item ->
            porId[item.servicio.id]?.let { item.copy(servicio=it) }
        }
        if(anterior!=carrito) aviso=when {
            anterior.size!=carrito.size -> "Se retiraron servicios no disponibles. Revisa el nuevo total antes de confirmar."
            else -> "Cambió el catálogo. Revisa los precios y el total antes de confirmar."
        }
        error = false
        try { sesion = tienda.iniciar(); observar() }
        catch (e: Exception) { registrar(e); sesion=null; observar(); aviso = "Catálogo en modo lectura. No se pudo iniciar sesión. Pulsa Actualizar para reintentar." }
    }
    fun cargar() = ejecutar { consultar() }
    fun guardar(s: Servicio, eliminar: Boolean, alGuardar:()->Unit = {}) = ejecutar {
        check(admin)
        if (eliminar) tienda.borrar(s.id) else tienda.guardar(s)
        alGuardar()
        consultar()
        if(aviso.isEmpty()) aviso = "Catálogo actualizado"
    }
    fun comprar() = ejecutar {
        check(sesion != null && !admin && !error && carrito.isNotEmpty())
        val id = tienda.comprar(Pedido(carrito))
        carrito = emptyList()
        aviso = "Pedido registrado · " + id
    }
}
