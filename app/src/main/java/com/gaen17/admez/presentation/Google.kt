package com.gaen17.admez.presentation

import android.content.Context
import androidx.credentials.*
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.*

suspend fun elegirGoogle(context: Context, vm:TiendaVM, entrar:Boolean) {
    val id=context.resources.getIdentifier("default_web_client_id","string",context.packageName)
    if(id==0) {
        vm.aviso="El proveedor de Google aún no está configurado en esta versión."
        return
    }
    try {
        val opcion=GetSignInWithGoogleOption.Builder(context.getString(id)).build()
        val request=GetCredentialRequest.Builder().addCredentialOption(opcion).build()
        val result=CredentialManager.create(context).getCredential(context,request)
        val token=GoogleIdTokenCredential.createFrom(result.credential.data).idToken
        vm.google(token,entrar)
    } catch(e:GetCredentialCancellationException) {
        return
    } catch(e:Exception) {
        vm.aviso="No se pudo abrir Google. Comprueba que haya una cuenta en el dispositivo."
    }
}
