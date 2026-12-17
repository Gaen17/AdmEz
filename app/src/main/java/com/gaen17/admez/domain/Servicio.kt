package com.gaen17.admez.domain

data class Servicio (
    val id: String ="",
    val descripcion: String ="",
    val nombre: String ="",
    val precio: Double =0.0,
    val tipo:  String =""
)
data class ItemCarrito(val servicio: Servicio, val cantidad: Int) {
    val subtotal get() = Math.round(servicio.precio * 100) * cantidad
}
data class Pedido(val items: List<ItemCarrito>) {
    val total get() = items.sumOf { it.subtotal } / 100.0
}
data class Sesion(val uid: String, val administra: Boolean, val nombre:String, val correo:String?, val anonimo:Boolean)
data class Orden(val id:String,val fecha:Long,val estado:String,val items:List<ItemCarrito>,val total:Double)
data class Resumen(val ordenes:List<Orden>) {
    val pendientes = ordenes.count { it.estado=="pendiente" }
    val completados = ordenes.filter { it.estado=="completado" }
    val ventas = completados.sumOf { Math.round(it.total*100) } / 100.0
    val populares = ordenes.filter { it.estado!="cancelado" }.flatMap { it.items }
        .groupBy { it.servicio.id }.values.map { grupo ->
            grupo.first().servicio.nombre to grupo.sumOf { it.cantidad }
        }.sortedByDescending { it.second }
}
class CuentaExistente : Exception()

data class Lectura<T>(val validos:List<T>, val omitidos:Int=0)

fun Servicio.valido() = nombre.isNotBlank() && nombre.length<=120 &&
    tipo.isNotBlank() && tipo.length<=60 && descripcion.isNotBlank() &&
    descripcion.length<=1000 && precio in 0.01..99999999.99

interface Tienda {
    fun pedidos(s:Sesion, todos:Boolean):kotlinx.coroutines.flow.Flow<Lectura<Orden>>
    suspend fun cambiarEstado(id:String,estado:String)
    suspend fun identificar(token:String, acceder:Boolean)
    suspend fun salir()
    suspend fun nombre(valor:String)
    suspend fun iniciar(): Sesion
    suspend fun listar(): Lectura<Servicio>
    suspend fun guardar(s: Servicio)
    suspend fun borrar(id: String)
    suspend fun comprar(p: Pedido): String
}
