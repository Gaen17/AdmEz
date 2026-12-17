package com.gaen17.admez
import com.gaen17.admez.domain.*
import org.junit.Test
import org.junit.Assert.*

class ResumenTest {
    private fun orden(estado:String,n:Int) = Orden("id",0,estado,
        listOf(ItemCarrito(Servicio("a",nombre="Plan",precio=19.90),n)),19.9*n)
    private val datos=Resumen(listOf(orden("pendiente",2),orden("cancelado",10),orden("completado",3)))
    @Test fun soloCompletados() = assertEquals(59.7,datos.ventas,0.001)
    @Test fun pendientes() = assertEquals(1,datos.pendientes)
    @Test fun rankingSinCancelados() = assertEquals(listOf("Plan" to 5),datos.populares)
    @Test fun sinPedidos() = assertTrue(Resumen(emptyList()).populares.isEmpty())
}
