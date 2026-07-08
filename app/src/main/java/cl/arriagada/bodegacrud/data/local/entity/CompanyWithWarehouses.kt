package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Empresa + todas sus bodegas
 */
data class CompanyWithWarehouses(
    @Embedded
    val empresa: EmpresaEntity,
    
    @Relation(
        parentColumn = "company_id",
        entityColumn = "company_id"
    )
    val bodegas: List<BodegaEntity>
)