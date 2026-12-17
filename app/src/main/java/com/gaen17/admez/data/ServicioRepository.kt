package com.gaen17.admez.data

import com.gaen17.admez.domain.*
import com.google.firebase.firestore.*
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose

class ServicioRepository : Tienda {
    private val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    override suspend fun iniciar(): Sesion {
        val usuario = auth.currentUser ?: requireNotNull(auth.signInAnonymously().await().user)
        val permiso = db.collection("administradores").document(usuario.uid).get(Source.SERVER).await()
        val alias = db.collection("perfiles").document(usuario.uid).get(Source.SERVER).await().getString("nombre")
        return Sesion(usuario.uid, permiso.getBoolean("activo") == true, alias ?: usuario.displayName.orEmpty(),usuario.email,usuario.isAnonymous)
    }

    override suspend fun identificar(token:String, acceder:Boolean) {
        val cred = com.google.firebase.auth.GoogleAuthProvider.getCredential(token,null)
        val user = requireNotNull(auth.currentUser)
        if (acceder) {
            auth.signInWithCredential(cred).await()
        } else {
            try { user.linkWithCredential(cred).await() }
            catch(e:com.google.firebase.auth.FirebaseAuthUserCollisionException) { throw CuentaExistente() }
        }
    }
    override suspend fun salir() { auth.signOut() }
    override suspend fun nombre(valor:String) {
        db.collection("perfiles").document(requireNotNull(auth.uid)).set(mapOf("nombre" to valor)).await()
    }
    override suspend fun cambiarEstado(id:String,estado:String) {
        db.collection("pedidos").document(id).update("estado",estado).await()
    }
    override fun pedidos(s:Sesion,todos:Boolean) = kotlinx.coroutines.flow.callbackFlow<List<Orden>> {
        val base = db.collection("pedidos")
        val query:Query = if(todos && s.administra) base else base.whereEqualTo("cliente",s.uid)
        val registro=query.addSnapshotListener { datos,fallo ->
            if(fallo!=null) close(fallo)
            else if(datos!=null && !datos.metadata.isFromCache) {
                runCatching {
                    datos.documents.map { d ->
                        val lineas=(d.get("items") as List<*>).map { linea ->
                            val m=linea as Map<*,*>
                            ItemCarrito(Servicio(id=m["id"].toString(),nombre=m["nombre"].toString(),
                                precio=(m["precio"] as Number).toDouble()), (m["cantidad"] as Number).toInt())
                        }
                        Orden(d.id,d.getTimestamp("fecha")?.toDate()?.time ?: 0L,
                            requireNotNull(d.getString("estado")),lineas,requireNotNull(d.getDouble("total")))
                    }.sortedByDescending { it.fecha }
                }.onSuccess { trySend(it) }.onFailure { close(it) }
            }
        }
        awaitClose { registro.remove() }
    }
    private val db = instancia
    private companion object {
        val instancia by lazy {
            FirebaseFirestore.getInstance().apply {
                firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
            }
        }
    }
    private val servicios = db.collection("servicios")
    private fun leer(d: DocumentSnapshot) = requireNotNull(d.toObject(Servicio::class.java))
        .copy(id = d.id).also { require(it.precio.isFinite() && it.precio > 0 && it.nombre.isNotBlank()) }

    override suspend fun listar() = servicios.get(Source.SERVER).await().documents.map(::leer).sortedBy { it.nombre }
    override suspend fun guardar(s: Servicio) {
        val campos = mapOf("nombre" to s.nombre, "tipo" to s.tipo, "descripcion" to s.descripcion, "precio" to s.precio)
        if (s.id.isEmpty()) servicios.add(campos).await()
        else servicios.document(s.id).update(campos).await()
    }
    override suspend fun borrar(id: String) {
        servicios.document(id).delete().await()
    }
    override suspend fun comprar(p: Pedido): String {
        require(p.items.size in 1..5)
        val uid = requireNotNull(auth.currentUser).uid
        val ref = db.collection("pedidos").document()
        db.runTransaction { tx ->
            p.items.forEach {
                require(it.cantidad in 1..99 && leer(tx.get(servicios.document(it.servicio.id))) == it.servicio)
            }
            tx.set(ref, mapOf("cliente" to uid, "items" to p.items.map { mapOf("id" to it.servicio.id, "nombre" to it.servicio.nombre, "cantidad" to it.cantidad, "precio" to it.servicio.precio) }, "total" to p.total,
                "fecha" to FieldValue.serverTimestamp(), "estado" to "pendiente"))
            ref.id
        }.await()
        return ref.id
    }
}



