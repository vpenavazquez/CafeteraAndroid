package com.example.coffee

class Datos {

    // 'enum class' anidado dentro de la clase Datos para definir el catálogo fijo de bebidas.
    enum class Bebida(
        val id: Int,             // Identificador único numérico de la bebida.
        val nombre: String,      // Nombre descriptivo de la bebida.
        val precio: Double,      // Precio de la bebida.
        var cantidad: Int = 5    // Stock mutable en tiempo de ejecución (valor por defecto: 5).
    ) {
        CAFE_SOLO(1, "Café Solo", 1.20, 5),
        CAFE_CON_LECHE(2, "Café con Leche", 1.50, 8),
        NO_CAFE(3, "No cafe", 1.80, 0); // El ';' es obligatorio al tener propiedades/constructor.
    }

}