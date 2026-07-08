package cl.arriagada.bodegacrud.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entidad: Empresa (Compañía, Cliente del SaaS)
 * 
 * Representa una empresa que usa el sistema.
 * Es el nivel SUPERIOR de datos (multi-tenant).
 * 
 * Tabla: empresas
 * Registros esperados: Máximo cientos (cada usuario de SaaS es una empresa)
 */
@Entity(tableName = "empresas")
data class EmpresaEntity(
    @PrimaryKey
    val company_id: String,        // UUID generado por Supabase
    
    // Información básica
    val name: String,              // "Mi Cocina SRL", "Pastelería Don Juan"
    val rubro: String,             // "Cocina", "Pastelería", "Restaurante"
    
    // Metadata
    val created_at: Date = Date(),
    val updated_at: Date = Date(),
    
    // Sincronización
    val synced: Boolean = false,   // ¿Sincronizada con Supabase?
    val synced_at: Date? = null,
)

/**
 * NOTAS DE DISEÑO:
 * 
 * 1. company_id es String (UUID):
 *    - Vieniendo de Supabase
 *    - No es Integer (evita problemas de escalabilidad)
 * 
 * 2. rubro es String (hardcoded en app):
 *    - Opciones: "Cocina", "Pastelería", "Restaurante", etc.
 *    - En fase posterior: podría venir de tabla
 * 
 * 3. synced: Para saber si necesita subirse a Supabase
 *    - created_at: timestamp local
 *    - synced_at: cuándo se sincronizó por última vez
 * 
 * 4. SIN Índices aún:
 *    - No hay búsquedas frecuentes en empresas
 *    - En Fase 3+: Si necesitas buscar, agregarías:
 *      @Entity(indices = [Index("name")])
 */