package com.example.coffee

/**
 * Clase sellada (sealed class) que modela todos los estados posibles de la máquina de café.
 *
 * Al ser "sealed", el compilador conoce todas las subclases posibles en tiempo de compilación,
 * lo que permite usar expresiones `when` exhaustivas (sin necesidad de rama `else`)
 * y garantiza que la máquina nunca entre en un estado desconocido o inválido.
 *
 * @property mensajePantalla Texto informativo que la interfaz de usuario (UI) mostrará
 * en pantalla mientras la máquina se encuentre en dicho estado.
 */
sealed class CoffeeMachineState(val mensajePantalla: String) {

    /**
     * E1: Estado inicial de reposo.
     * Se define como `object` (Singleton) porque no necesita transportar datos variables;
     * siempre muestra el mismo mensaje de bienvenida esperando dinero y selección.
     */
    object E1_Idle : CoffeeMachineState("Bienvenido. Inserte moneda y elija su bebida") {
        // Sobrescribe toString() para que los registros en Logcat sean limpios y legibles
        override fun toString(): String = "E1_Idle"
    }

    /**
     * E2: Estado transitorio de comprobación de inventario.
     * Se define como `data class` porque necesita transportar la [bebida] elegida
     * para mostrar su nombre dinámicamente en el mensaje de pantalla.
     */
    data class E2_SeleccionBebida(val bebida: Datos.Bebida?) : CoffeeMachineState(
        "Verificando disponibilidad de ${bebida?.nombre ?: "bebida"}..."
    ) {
        override fun toString(): String = "E2_SeleccionBebida(bebida=${bebida?.nombre ?: "Ninguna"})"
    }

    /**
     * E3: Estado de error cuando el stock de la bebida seleccionada es 0.
     * Es `object` porque el aviso de error es genérico y no requiere parámetros adicionales.
     */
    object E3_BebidaNoDisponible : CoffeeMachineState("Error: No queda stock de esta bebida.") {
        override fun toString(): String = "E3_BebidaNoDisponible"
    }

    /**
     * E4: Estado interactivo donde la máquina pregunta si se desea añadir azúcar.
     * Transporta el estado de la preferencia ([quiereAzucar]) y el inventario actual ([stockAzucar])
     * para que la UI pueda habilitar o deshabilitar opciones según disponibilidad.
     */
    data class E4_SeleccionAzucar(
        val quiereAzucar: Boolean,
        val stockAzucar: Int
    ) : CoffeeMachineState("¿Desea azúcar en su bebida?") {
        override fun toString(): String = "E4_SeleccionAzucar(quiereAzucar=$quiereAzucar, stockAzucar=$stockAzucar)"
    }

    /**
     * E5: Estado transitorio mientras se elabora el café solo.
     * No requiere parámetros extra, por lo que se implementa como `object`.
     */
    object E5_PreparacionSinAzucar : CoffeeMachineState("Preparando café sin azúcar...") {
        override fun toString(): String = "E5_PreparacionSinAzucar"
    }

    /**
     * E6: Estado interactivo para elegir el número de cucharadas de azúcar.
     * Transporta la cantidad solicitada ([deseada]) y el máximo disponible ([stock])
     * para informar al usuario directamente en el texto de pantalla.
     */
    data class E6_SeleccionCantidadAzucar(
        val deseada: Int,
        val stock: Int
    ) : CoffeeMachineState("Seleccione la cantidad de azúcar (Disponible: $stock)") {
        override fun toString(): String = "E6_SeleccionCantidadAzucar(deseada=$deseada, stock=$stock)"
    }

    /**
     * E7: Estado de error temporal cuando el usuario pide más azúcar del que queda en el depósito.
     * Incluye [stockAzucar] para indicarle exactamente cuántas unidades quedan disponibles.
     */
    data class E7_AzucarNoDisponible(val stockAzucar: Int) : CoffeeMachineState(
        "No hay suficiente azúcar (Stock actual: $stockAzucar)."
    ) {
        override fun toString(): String = "E7_AzucarNoDisponible(stockAzucar=$stockAzucar)"
    }

    /**
     * E8: Estado transitorio mientras se elabora el café con la dosis de azúcar elegida.
     */
    object E8_PreparacionConAzucar : CoffeeMachineState("Preparando café con azúcar...") {
        override fun toString(): String = "E8_PreparacionConAzucar"
    }

    /**
     * E9: Estado final del ciclo de compra donde se entrega el producto.
     * Recibe la [bebida] preparada para personalizar el mensaje de retirada.
     */
    data class E9_RecogidaCafe(val bebida: Datos.Bebida?) : CoffeeMachineState(
        "¡Listo! Por favor, retire su ${bebida?.nombre ?: "café"}."
    ) {
        override fun toString(): String = "E9_RecogidaCafe(bebida=${bebida?.nombre})"
    }
}