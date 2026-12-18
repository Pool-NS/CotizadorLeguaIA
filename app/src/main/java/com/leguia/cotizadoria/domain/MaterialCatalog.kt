package com.leguia.cotizadoria.domain

/** Product families confirmed by the owner for the current catalogue. */
object MaterialCatalog {
    private val tentMaterials = listOf("Lino económico", "Lino liviano", "Lino pesado")
    private val awningMaterials = listOf(
        "Tarflex 200 gramos", "Tarflex 300 gramos", "Lona orillo azul", "Lona orillo rojo", "PVC"
    )

    fun options(category: String): List<String> = when {
        category.equals("Carpas", ignoreCase = true) -> tentMaterials
        category.equals("Toldos", ignoreCase = true) -> awningMaterials
        else -> emptyList()
    }

    fun accepts(category: String, name: String): Boolean {
        if (category.isBlank() || name.isBlank()) return false
        val choices = options(category)
        return choices.isEmpty() || choices.any { it.equals(name.trim(), ignoreCase = true) }
    }
}
