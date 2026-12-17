package com.gaen17.admez

import com.gaen17.admez.domain.*
import com.gaen17.admez.data.leerLote
import com.gaen17.admez.presentation.TiendaVM
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

private fun serv(n:Int)=Servicio("s$n","Detalle","Curso $n",10.0+n,"Plan")
private class TiendaPrueba:Tienda {
    var servicios=(1..6).map(::serv)
    var historial:Flow<Lectura<Orden>> = flowOf(Lectura(emptyList()))
    var falla=false
    var admin=false
    val ventas=mutableListOf<Pedido>()
    override fun pedidos(s:Sesion,todos:Boolean)=historial
    override suspend fun iniciar()=Sesion("u",admin,"",null,true)
    override suspend fun listar()=Lectura(servicios)
    override suspend fun cambiarEstado(id:String,estado:String) {}
    override suspend fun identificar(token:String,acceder:Boolean) {}
    override suspend fun salir() {}
    override suspend fun nombre(valor:String) {}
    override suspend fun guardar(s:Servicio) { check(!falla) }
    override suspend fun borrar(id:String) {}
    override suspend fun comprar(p:Pedido):String {
        check(!falla)
        ventas.add(p)
        return "orden"
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TiendaVMTest {
    private val dispatcher=UnconfinedTestDispatcher()
    private val tienda=TiendaPrueba()
    @Before fun configurar()=Dispatchers.setMain(dispatcher)
    @After fun cerrar()=Dispatchers.resetMain()

    @Test fun agregaYQuita(){
        val vm=TiendaVM(tienda)
        vm.cambiar(serv(1),1)
        assertEquals(1,vm.carrito.single().cantidad)
        vm.cambiar(serv(1),-1)
        assertTrue(vm.carrito.isEmpty())
    }
    @Test fun respetaLimites(){
        val vm=TiendaVM(tienda)
        tienda.servicios.forEach { vm.cambiar(it,101) }
        assertEquals(5,vm.carrito.size)
        assertTrue(vm.carrito.all { it.cantidad==99 })
        assertTrue(vm.aviso.contains("cinco"))
    }
    @Test fun precioYEliminacion(){
        val vm=TiendaVM(tienda)
        vm.cambiar(serv(1),2)
        tienda.servicios=listOf(serv(1).copy(precio=19.9))
        vm.cargar()
        assertEquals(39.8,Pedido(vm.carrito).total,.001)
        assertTrue(vm.aviso.contains("precios"))
        tienda.servicios=emptyList()
        vm.cargar()
        assertTrue(vm.carrito.isEmpty() && vm.aviso.isNotBlank())
    }
    @Test fun compraYReintento(){
        val vm=TiendaVM(tienda)
        vm.cambiar(serv(1),2)
        tienda.falla=true
        vm.comprar()
        assertEquals(2,vm.carrito.single().cantidad)
        tienda.falla=false
        vm.comprar()
        assertEquals(22.0,tienda.ventas.single().total,.001)
        assertTrue(vm.carrito.isEmpty())
        assertTrue(vm.aviso.startsWith("Pedido registrado"))
    }
    @Test fun conservaFormularioTrasError(){
        tienda.admin=true
        val vm=TiendaVM(tienda)
        var cerrado=false
        tienda.falla=true
        vm.guardar(serv(1),false){cerrado=true}
        assertFalse(cerrado)
        tienda.falla=false
        vm.guardar(serv(1),false){cerrado=true}
        assertTrue(cerrado)
    }
    @Test fun respuestaLentaYRecuperacion(){
        tienda.historial=flow { delay(12_000); emit(Lectura(emptyList())) }
        val vm=TiendaVM(tienda)
        dispatcher.scheduler.advanceTimeBy(10_100)
        assertTrue(vm.historial.contains("lenta"))
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.historial.contains("Todavía"))
    }
    @Test fun historialParcial(){
        tienda.historial=flowOf(Lectura(emptyList(),2))
        val vm=TiendaVM(tienda)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.historial.contains("parciales"))
    }
    @Test fun loteInvalido(){
        val lectura=leerLote(listOf("4","incorrecto","3")) { it.toInt() }
        assertEquals(listOf(4,3),lectura.validos)
        assertEquals(1,lectura.omitidos)
    }
    @Test(expected=CancellationException::class) fun respetaCancelacion(){
        leerLote<Int,Int>(listOf(1)){throw CancellationException()}
    }
    @Test fun limitesDelFormulario(){
        val s=serv(1)
        assertTrue(s.valido())
        assertFalse(s.copy(nombre="a".repeat(121)).valido())
        assertFalse(s.copy(tipo="a".repeat(61)).valido())
        assertFalse(s.copy(descripcion="a".repeat(1001)).valido())
        assertFalse(s.copy(precio=0.0).valido())
        assertTrue(s.copy(precio=99999999.99).valido())
    }
}
