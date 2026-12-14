package com.example.coffee

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que gestiona toda la lógica de negocio y la máquina de estados
 * de la máquina expendedora de café, sobreviviendo a cambios de configuración (como rotar la pantalla).
 */
class CoffeeViewModel : ViewModel() {

    // Obtiene todas las bebidas disponibles definidas en el enum Datos.Bebida
    val listaCafes: List<Datos.Bebida> = Datos.Bebida.entries

    // --- ESTADOS OBSERVABLES PARA LA INTERFAZ DE USUARIO (UI) ---

    // Flujo mutable privado que almacena el dinero introducido actualmente por el usuario
    private val _saldo = MutableStateFlow(0.0)
    // Exposición de solo lectura del saldo para que la UI (Compose/XML) pueda observarlo sin modificarlo directamente
    val saldo: StateFlow<Double> = _saldo.asStateFlow()

    // Flujo mutable privado que guarda el estado actual de la máquina (inicia en reposo: E1_Idle)
    private val _currentState = MutableStateFlow<CoffeeMachineState>(CoffeeMachineState.E1_Idle)
    // Exposición de solo lectura del estado actual para que la UI reaccione y cambie de pantalla/mensaje
    val currentState: StateFlow<CoffeeMachineState> = _currentState.asStateFlow()

    // --- VARIABLES INTERNAS DE CONTROL ---

    private var bebidaSeleccionada: Datos.Bebida? = null // Guarda la bebida elegida durante el proceso
    private var quiereAzucar: Boolean = false            // Indica si el usuario pidió azúcar
    private var stockAzucar: Int = 10                    // Inventario interno de cucharadas de azúcar disponibles
    private var cantidadAzucarDeseada: Int = 0           // Cantidad de azúcar solicitada por el usuario

    // Referencia a la corutina en ejecución; permite cancelarla si ocurre un cambio de estado repentino
    private var transicionJob: Job? = null

    // Bloque de inicialización que se ejecuta una sola vez al crear el ViewModel
    init {
        procesarEstado(_currentState.value)
    }

    // =========================================================================
    // EVENTOS DESDE LA INTERFAZ DE USUARIO (Acciones desencadenadas por botones)
    // =========================================================================

    /**
     * Suma dinero al saldo actual si la moneda introducida es válida (mayor a 0).
     */
    fun insertarMoneda(cantidad: Double) {
        if (cantidad > 0.0) {
            _saldo.value += cantidad
        }
    }

    /**
     * Inicia el proceso de compra al pulsar sobre una bebida.
     * Solo actúa si la máquina está en reposo (E1) y el saldo cubre el precio.
     */
    fun seleccionarBebida(bebida: Datos.Bebida) {
        if (_currentState.value !is CoffeeMachineState.E1_Idle) return
        if (_saldo.value < bebida.precio) return

        bebidaSeleccionada = bebida
        cambiarEstado(CoffeeMachineState.E2_SeleccionBebida(bebida))
    }

    /**
     * Recibe la respuesta de si desea azúcar o no (solo válido en el estado E4).
     */
    fun responderQuiereAzucar(quiere: Boolean) {
        if (_currentState.value !is CoffeeMachineState.E4_SeleccionAzucar) return

        quiereAzucar = quiere
        if (!quiereAzucar) {
            // Si no quiere azúcar, pasa directo a preparar el café solo (E5)
            cambiarEstado(CoffeeMachineState.E5_PreparacionSinAzucar)
        } else {
            // Si quiere azúcar, comprueba si queda al menos 1 unidad en el depósito
            if (stockAzucar > 0) {
                cambiarEstado(CoffeeMachineState.E6_SeleccionCantidadAzucar(cantidadAzucarDeseada, stockAzucar))
            } else {
                // Si el depósito está a 0, salta al estado de error de azúcar (E7)
                cambiarEstado(CoffeeMachineState.E7_AzucarNoDisponible(stockAzucar))
            }
        }
    }

    /**
     * Valida la cantidad de cucharadas elegidas por el usuario (solo válido en el estado E6).
     */
    fun confirmarCantidadAzucar(cucharadas: Int) {
        if (_currentState.value !is CoffeeMachineState.E6_SeleccionCantidadAzucar) return

        cantidadAzucarDeseada = cucharadas
        if (stockAzucar >= cantidadAzucarDeseada) {
            // Descuenta el azúcar del stock y comienza la preparación con azúcar (E8)
            stockAzucar -= cantidadAzucarDeseada
            cambiarEstado(CoffeeMachineState.E8_PreparacionConAzucar)
        } else {
            // Si pide más azúcar del que hay disponible, muestra error (E7)
            cambiarEstado(CoffeeMachineState.E7_AzucarNoDisponible(stockAzucar))
        }
    }

    // =========================================================================
    // MOTOR DE LA MÁQUINA DE ESTADOS
    // =========================================================================

    /**
     * Centraliza todas las transiciones de estado:
     * 1. Registra el cambio en Logcat para depuración.
     * 2. Cancela cualquier temporizador (corutina) anterior activo.
     * 3. Actualiza el StateFlow para notificar a la UI.
     * 4. Ejecuta la lógica automática asociada al nuevo estado.
     */
    private fun cambiarEstado(nuevoEstado: CoffeeMachineState) {
        Log.d("MaquinaCafe", "Transición -> $nuevoEstado")
        transicionJob?.cancel()
        _currentState.value = nuevoEstado
        procesarEstado(nuevoEstado)
    }

    /**
     * Define qué ocurre automáticamente al entrar en cada estado
     * (temporizadores, comprobaciones de stock, descuentos y transiciones automáticas).
     */
    private fun procesarEstado(state: CoffeeMachineState) {
        // Lanza una corutina ligada al ciclo de vida del ViewModel
        transicionJob = viewModelScope.launch {
            when (state) {
                // E1: Estado de espera. Limpia variables de pedidos anteriores.
                is CoffeeMachineState.E1_Idle -> {
                    bebidaSeleccionada = null
                    quiereAzucar = false
                    cantidadAzucarDeseada = 0
                }

                // E2: Simula 2 segundos de verificación de inventario de la bebida.
                is CoffeeMachineState.E2_SeleccionBebida -> {
                    delay(2000) // Pausa asíncrona sin congelar el hilo principal (UI)
                    val b = bebidaSeleccionada
                    if (b != null && b.cantidad > 0) {
                        b.cantidad--               // Resta 1 unidad al stock de esa bebida
                        _saldo.value -= b.precio   // Cobra el importe descontándolo del saldo
                        cambiarEstado(CoffeeMachineState.E4_SeleccionAzucar(quiereAzucar, stockAzucar))
                    } else {
                        // Si no quedan unidades, pasa al estado de error E3
                        cambiarEstado(CoffeeMachineState.E3_BebidaNoDisponible)
                    }
                }

                // E3: Muestra mensaje de "Sin stock" durante 2 segundos y vuelve a reposo (E1).
                is CoffeeMachineState.E3_BebidaNoDisponible -> {
                    delay(2000)
                    cambiarEstado(CoffeeMachineState.E1_Idle)
                }

                // E4: Estado pasivo; espera interacción del usuario (responderQuiereAzucar).
                is CoffeeMachineState.E4_SeleccionAzucar -> Unit

                // E5: Simula 2 segundos preparando café solo y pasa a la entrega (E9).
                is CoffeeMachineState.E5_PreparacionSinAzucar -> {
                    delay(2000)
                    cambiarEstado(CoffeeMachineState.E9_RecogidaCafe(bebidaSeleccionada))
                }

                // E6: Estado pasivo; espera interacción del usuario (confirmarCantidadAzucar).
                is CoffeeMachineState.E6_SeleccionCantidadAzucar -> Unit

                // E7: Muestra error de azúcar insuficiente 2 segundos y regresa a preguntar por azúcar (E4).
                is CoffeeMachineState.E7_AzucarNoDisponible -> {
                    delay(2000)
                    cambiarEstado(CoffeeMachineState.E4_SeleccionAzucar(quiereAzucar, stockAzucar))
                }

                // E8: Simula 2 segundos preparando café con azúcar y pasa a la entrega (E9).
                is CoffeeMachineState.E8_PreparacionConAzucar -> {
                    delay(2000)
                    cambiarEstado(CoffeeMachineState.E9_RecogidaCafe(bebidaSeleccionada))
                }

                // E9: Muestra el mensaje de recogida durante 2 segundos y reinicia la máquina a E1.
                is CoffeeMachineState.E9_RecogidaCafe -> {
                    delay(2000)
                    cambiarEstado(CoffeeMachineState.E1_Idle)
                }
            }
        }
    }
}