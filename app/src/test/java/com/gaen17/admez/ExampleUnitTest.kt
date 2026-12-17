package com.gaen17.admez
import com.gaen17.admez.domain.*
import org.junit.*
class PedidoTest {
    @Test fun catalogo() {
        val items = listOf(49.9,19.9,80.0).map { ItemCarrito(Servicio(precio=it),1) }
        Assert.assertEquals(149.8,Pedido(items).total,0.001)
    }
    @Test fun cantidad() = Assert.assertEquals(59.7,Pedido(listOf(ItemCarrito(Servicio(precio=19.9),3))).total,0.001)
    @Test fun vacio() = Assert.assertEquals(0.0,Pedido(emptyList()).total,0.0)
}
