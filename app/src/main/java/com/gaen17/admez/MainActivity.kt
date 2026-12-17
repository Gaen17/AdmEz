package com.gaen17.admez

import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.setContent
import androidx.lifecycle.*
import com.gaen17.admez.data.ServicioRepository
import com.gaen17.admez.presentation.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val vm = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T: ViewModel> create(modelClass: Class<T>): T =
                modelClass.cast(TiendaVM(ServicioRepository()))!!
        })[TiendaVM::class.java]
        setContent { TiendaApp(vm) }
    }
}
