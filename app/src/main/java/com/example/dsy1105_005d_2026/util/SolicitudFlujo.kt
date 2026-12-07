package com.example.dsy1105_005d_2026.util

import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.local.UsuarioEntity
import com.example.dsy1105_005d_2026.data.model.Rol

/** Filtros de la lista de solicitudes. Un texto vacío significa "todos". */
data class FiltrosSolicitud(
    val texto: String = "",
    val categoria: String = "",
    val estado: String = "",
    val prioridad: String = "",
    val cliente: String = "",
    val responsable: String = "",
    val soloAtrasadas: Boolean = false
) {
    val hayFiltrosActivos: Boolean
        get() = categoria.isNotEmpty() || estado.isNotEmpty() || prioridad.isNotEmpty() ||
            cliente.isNotEmpty() || responsable.isNotEmpty() || soloAtrasadas
}

/**
 * Reglas de negocio de las solicitudes (kotlin puro, sin Android, por eso se puede probar fácil).
 * - Qué solicitudes ve cada perfil y cómo se filtran.
 * - Qué cambios de estado puede hacer cada perfil (diagrama "Estados de la solicitud").
 * - Cuándo una solicitud está atrasada.
 */
object SolicitudFlujo {
    const val BORRADOR = "Borrador"                 // guardada temporalmente, aún no enviada
    const val RECIBIDA = "Recibida"
    const val EN_REVISION = "En revisión"
    const val PENDIENTE_INFO = "Pendiente de información"
    const val ASIGNADA = "Asignada"
    const val EN_PROCESO = "En proceso"
    const val RESUELTA = "Resuelta"
    const val CERRADA = "Cerrada"
    const val CANCELADA = "Cancelada"

    /** Estados del caso (el borrador no cuenta: todavía no es una solicitud enviada). */
    val todosLosEstados = listOf(
        RECIBIDA, EN_REVISION, PENDIENTE_INFO, ASIGNADA, EN_PROCESO, RESUELTA, CERRADA, CANCELADA
    )

    val prioridades = listOf("Baja", "Media", "Alta", "Urgente")

    /** Categorías sugeridas en el caso. */
    val categorias = listOf(
        "Desarrollo web", "Mantenimiento web", "Incidente técnico", "Hosting", "Soporte de correo",
        "Marketing digital", "Solicitud de cambio", "Consulta", "Acceso o configuración", "Otro requerimiento"
    )

    /** Servicios que presta la empresa del caso. */
    val servicios = listOf(
        "Sitio web", "Hosting y dominio", "Correo corporativo", "Soporte tecnológico", "Marketing digital", "Otro"
    )

    /** Días máximos de atención según la prioridad; pasado ese plazo la solicitud queda atrasada. */
    fun diasLimite(prioridad: String): Int = when (prioridad) {
        "Urgente" -> 1
        "Alta" -> 2
        "Media" -> 4
        else -> 7
    }

    private const val UN_DIA_MS = 24L * 60 * 60 * 1000

    /** Atrasada: sigue abierta (sin resolver) y superó el plazo de su prioridad. */
    fun estaAtrasada(s: SolicitudEntity, ahora: Long = System.currentTimeMillis()): Boolean =
        s.estado !in setOf(BORRADOR, RESUELTA, CERRADA, CANCELADA) &&
            ahora - s.fecha > diasLimite(s.prioridad) * UN_DIA_MS

    // rol -> (estado actual -> estados a los que puede pasar)
    private val transiciones: Map<Rol, Map<String, Set<String>>> = mapOf(
        Rol.ADMINISTRADOR to mapOf(
            RECIBIDA to setOf(EN_REVISION, PENDIENTE_INFO, CANCELADA),
            EN_REVISION to setOf(PENDIENTE_INFO, CANCELADA),
            PENDIENTE_INFO to setOf(EN_REVISION, CANCELADA),
            ASIGNADA to setOf(CANCELADA),
            EN_PROCESO to setOf(CANCELADA),
            RESUELTA to setOf(CERRADA)
        ),
        Rol.TECNICO to mapOf(
            ASIGNADA to setOf(EN_PROCESO),
            EN_PROCESO to setOf(RESUELTA, PENDIENTE_INFO)
        ),
        Rol.CLIENTE to mapOf(
            BORRADOR to setOf(RECIBIDA),             // enviar el borrador
            PENDIENTE_INFO to setOf(EN_REVISION),    // responde la información pedida
            RESUELTA to setOf(CERRADA, EN_REVISION), // confirma la resolución o pide reapertura
            CERRADA to setOf(EN_REVISION)            // reapertura
        )
    )

    /**
     * Cliente: las suyas (incluye sus borradores). Técnico: las asignadas a él.
     * Administrador y supervisor: todas las enviadas. Sin sesión: ninguna.
     */
    fun visiblesPara(lista: List<SolicitudEntity>, usuario: UsuarioEntity?): List<SolicitudEntity> {
        if (usuario == null) return emptyList()
        return when (Rol.desde(usuario.rol)) {
            Rol.ADMINISTRADOR, Rol.SUPERVISOR -> lista.filter { it.estado != BORRADOR }
            Rol.CLIENTE -> lista.filter { it.clienteCorreo.equals(usuario.correo, ignoreCase = true) }
            Rol.TECNICO -> lista.filter {
                it.estado != BORRADOR && it.tecnicoCorreo.equals(usuario.correo, ignoreCase = true)
            }
        }
    }

    /** Aplica búsqueda y filtros (categoría, estado, prioridad, cliente, responsable, atrasadas). */
    fun filtrar(
        lista: List<SolicitudEntity>,
        f: FiltrosSolicitud,
        ahora: Long = System.currentTimeMillis()
    ): List<SolicitudEntity> = lista.filter { s ->
        (f.texto.isBlank() ||
            s.titulo.contains(f.texto, ignoreCase = true) ||
            s.codigo.contains(f.texto, ignoreCase = true)) &&
            (f.categoria.isEmpty() || s.categoria == f.categoria) &&
            (f.estado.isEmpty() || s.estado == f.estado) &&
            (f.prioridad.isEmpty() || s.prioridad == f.prioridad) &&
            (f.cliente.isEmpty() || s.clienteCorreo.equals(f.cliente, ignoreCase = true)) &&
            (f.responsable.isEmpty() || s.tecnicoCorreo.equals(f.responsable, ignoreCase = true)) &&
            (!f.soloAtrasadas || estaAtrasada(s, ahora))
    }

    /** Estados a los que el perfil puede mover la solicitud desde [estado]. */
    fun siguientes(estado: String, rol: Rol): Set<String> =
        transiciones[rol]?.get(estado).orEmpty()

    fun puedeCambiar(actual: String, nuevo: String, rol: Rol): Boolean =
        nuevo in siguientes(actual, rol)

    /** Terminada: ya no admite gestión (solo reapertura por parte del cliente). */
    fun estaTerminada(estado: String): Boolean = estado == CERRADA || estado == CANCELADA

    /**
     * Editar los datos: solo el cliente (sus antecedentes) o el administrador (clasificar),
     * y nunca cuando ya está resuelta, cerrada o cancelada (para eso se pide reapertura).
     */
    fun puedeEditar(estado: String, rol: Rol?): Boolean =
        (rol == Rol.CLIENTE || rol == Rol.ADMINISTRADOR) &&
            estado != RESUELTA && !estaTerminada(estado)

    /** El administrador puede asignar (o reasignar) mientras no esté en proceso ni terminada. */
    fun puedeAsignar(estado: String): Boolean =
        estado == RECIBIDA || estado == EN_REVISION || estado == PENDIENTE_INFO || estado == ASIGNADA

    /** Prioridad y categoría se pueden ajustar mientras la solicitud siga abierta. */
    fun puedeClasificar(estado: String): Boolean =
        estado != BORRADOR && estado != RESUELTA && !estaTerminada(estado)

    /** Cancelar exige registrar el motivo. */
    fun requiereMotivo(nuevoEstado: String): Boolean = nuevoEstado == CANCELADA

    /** Resolver exige que el técnico registre la solución. */
    fun requiereResolucion(nuevoEstado: String): Boolean = nuevoEstado == RESUELTA
}
