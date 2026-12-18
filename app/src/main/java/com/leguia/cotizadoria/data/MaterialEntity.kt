package com.leguia.cotizadoria.data


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "material")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: String? = null,
    /** Stable organization-scoped identity used by the conflict-aware Firestore catalog. */
    val cloudId: String? = null,
    /** Archived materials stay in Room so historic quotes and stock movements remain intact. */
    val activo: Boolean = true
)
