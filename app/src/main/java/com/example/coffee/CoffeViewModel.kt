package com.example.coffee

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CoffeeViewModel : ViewModel() {

    // Lista fija de cafés disponibles
    val listaCafes: List<String> = listOf("Cafe solo", "Cafe largo", "Cafe con leche")

    // ESTADOS: El privado protege la variable para que solo el ViewModel pueda modificarla
    private val _saldo = MutableStateFlow(0.0)
    val saldo: StateFlow<Double> = _saldo.asStateFlow()

    // EVENTOS (Acciones que la UI le pide ejecutar al ViewModel)
    fun insertarMoneda(cantidad: Double) {
        if (cantidad > 0.0) {
            _saldo.value += cantidad
        }
    }
}
