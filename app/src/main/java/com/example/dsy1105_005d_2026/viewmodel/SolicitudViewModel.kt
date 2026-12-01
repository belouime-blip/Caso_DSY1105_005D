package com.example.dsy1105_005d_2026.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d_2026.data.local.AppDatabase
import com.example.dsy1105_005d_2026.data.local.EscaneoEntity
import com.example.dsy1105_005d_2026.data.local.HistorialEntity
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.local.UsuarioEntity
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.data.repository.SolicitudRepository
import com.example.dsy1105_005d_2026.data.session.SesionManager
import com.example.dsy1105_005d_2026.ui.solicitud.SolicitudUiState
import com.example.dsy1105_005d_2026.util.FiltrosSolicitud
import com.example.dsy1105_005d_2026.util.Notificador
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Cambios que el administrador prepara en el panel y aplica juntos con "Guardar cambios". */
data class CambiosAdmin(
    val categoria: String,
    val prioridad: String,
    val tecnicoCorreo: String?,
    val estado: String,
    val motivoCancelacion: String = "",
    val comentario: String = "",
    val comentarioInterno: Boolean = false
)

/** Avance que el técnico prepara y registra con "Guardar avance". */
data class AvanceTecnico(
    val estado: String,
    val comentario: String = "",
    val resolucion: String = "",
    val fotoUri: String? = null,
    val comentarioInterno: Boolean = false
)

class SolicitudViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.obtener(app)
    private val repo = SolicitudRepository(db.solicitudDao(), db.historialDao())

    private fun autor(): String = SesionManager.usuario.value?.correo.orEmpty()
    private fun perfil(): String = SesionManager.rol?.etiqueta.orEmpty()

    private fun aviso(titulo: String, texto: String) =
        Notificador.avisar(getApplication<Application>(), titulo, texto)

    // ---------------------------------------------------------------- Listas y filtros

    private val _filtros = MutableStateFlow(FiltrosSolicitud())
    val filtros: StateFlow<FiltrosSolicitud> = _filtros.asStateFlow()
    private var filtrosInicialesAplicados = false

    /** Todas las solicitudes que el perfil puede ver (sin filtros): para resúmenes y opciones. */
    val visibles: StateFlow<List<SolicitudEntity>> =
        combine(repo.solicitudes, SesionManager.usuario) { lista, usuario ->
            SolicitudFlujo.visiblesPara(lista, usuario)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Lista según el perfil (cliente: suyas, técnico: asignadas, admin: todas) y los filtros. */
    val solicitudes: StateFlow<List<SolicitudEntity>> =
        combine(visibles, _filtros) { lista, f -> SolicitudFlujo.filtrar(lista, f) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Técnicos disponibles para que el administrador asigne
    val tecnicos: StateFlow<List<UsuarioEntity>> =
        db.usuarioDao().observarPorRol(Rol.TECNICO.name)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun actualizarFiltros(cambio: (FiltrosSolicitud) -> FiltrosSolicitud) {
        _filtros.value = cambio(_filtros.value)
    }

    fun limpiarFiltros() {
        _filtros.value = FiltrosSolicitud(texto = _filtros.value.texto)
    }

    /** Filtros que llegan desde el panel de inicio (por ejemplo, tocar "Atrasadas"). Se aplican una vez. */
    fun aplicarFiltrosIniciales(estado: String, prioridad: String, responsable: String, atrasadas: Boolean) {
        if (filtrosInicialesAplicados) return
        filtrosInicialesAplicados = true
        _filtros.value = FiltrosSolicitud(
            estado = estado, prioridad = prioridad, responsable = responsable, soloAtrasadas = atrasadas
        )
    }

    // ---------------------------------------------------------------- Detalle e historial

    fun observar(id: Int): Flow<SolicitudEntity?> = repo.observar(id)

    /** Historial de la solicitud. El cliente no ve los comentarios internos. */
    fun historial(id: Int): Flow<List<HistorialEntity>> =
        repo.historial(id).map { lista ->
            if (SesionManager.rol == Rol.CLIENTE) lista.filter { !it.interno } else lista
        }

    /**
     * Busca la solicitud por el código leído en el QR. El escaneo queda guardado en Room.
     * Solo devuelve el id si la solicitud es visible para el perfil actual.
     */
    fun buscarPorCodigo(codigo: String, onResultado: (Int?) -> Unit) {
        viewModelScope.launch {
            val limpio = codigo.trim()
            db.escaneoDao().insertar(
                EscaneoEntity(contenido = limpio, fecha = System.currentTimeMillis(), usuarioCorreo = autor())
            )
            val encontrada = repo.buscarPorCodigo(limpio)
            val visible = encontrada != null &&
                SolicitudFlujo.visiblesPara(listOf(encontrada), SesionManager.usuario.value).isNotEmpty()
            onResultado(if (visible) encontrada?.id else null)
        }
    }

    /** Historial de códigos QR leídos por el usuario activo, persistido en Room. */
    fun escaneos(): Flow<List<EscaneoEntity>> =
        db.escaneoDao().observarPorUsuario(autor())

    // ---------------------------------------------------------------- Acciones por perfil

    /** Comentario o evidencia suelta (cualquier perfil). [interno] solo aplica a admin/técnico. */
    fun comentar(id: Int, texto: String, fotoUri: String? = null, interno: Boolean = false) {
        if (texto.isBlank() && fotoUri == null) return
        val esInterno = interno && SesionManager.rol != Rol.CLIENTE
        viewModelScope.launch {
            val s = repo.obtener(id) ?: return@launch
            repo.guardar(s) // actualiza la fecha de última actualización
            repo.registrarHistorial(
                id, autor(), texto.trim(), fotoUri,
                accion = if (fotoUri != null) "Evidencia" else "Comentario",
                perfil = perfil(), interno = esInterno
            )
            if (!esInterno && SesionManager.rol != Rol.CLIENTE) {
                aviso("Nuevo comentario", "${s.codigo}: hay un nuevo comentario")
            }
        }
    }

    /**
     * ADMINISTRADOR: aplica de una sola vez los cambios preparados en el panel
     * (categoría, prioridad, responsable, estado y comentario). Cada cambio queda en el historial.
     */
    fun guardarGestionAdmin(id: Int, c: CambiosAdmin, onListo: () -> Unit = {}) {
        if (SesionManager.rol != Rol.ADMINISTRADOR) return
        viewModelScope.launch {
            val s = repo.obtener(id) ?: return@launch
            var nueva = s

            if (SolicitudFlujo.puedeClasificar(s.estado)) {
                if (c.categoria != s.categoria) {
                    nueva = nueva.copy(categoria = c.categoria)
                    repo.registrarHistorial(id, autor(), "Categoría: ${s.categoria} → ${c.categoria}",
                        accion = "Clasificación", perfil = perfil())
                }
                if (c.prioridad != s.prioridad) {
                    nueva = nueva.copy(prioridad = c.prioridad)
                    repo.registrarHistorial(id, autor(), "Prioridad: ${s.prioridad} → ${c.prioridad}",
                        accion = "Cambio de prioridad", perfil = perfil())
                    aviso("Cambio de prioridad", "${s.codigo} ahora tiene prioridad ${c.prioridad}")
                }
            }

            val cambiaTecnico = !c.tecnicoCorreo.isNullOrBlank() && c.tecnicoCorreo != s.tecnicoCorreo
            if (cambiaTecnico && SolicitudFlujo.puedeAsignar(s.estado)) {
                val accion = if (s.tecnicoCorreo == null) "Asignación" else "Reasignación"
                nueva = nueva.copy(tecnicoCorreo = c.tecnicoCorreo, estado = SolicitudFlujo.ASIGNADA)
                repo.registrarHistorial(id, autor(), "Responsable: ${s.tecnicoCorreo ?: "sin asignar"} → ${c.tecnicoCorreo}",
                    accion = accion, perfil = perfil(),
                    estadoAnterior = s.estado, estadoNuevo = SolicitudFlujo.ASIGNADA)
                aviso("Solicitud asignada", "${s.codigo} fue asignada a ${c.tecnicoCorreo}")
            } else if (c.estado != s.estado && SolicitudFlujo.puedeCambiar(s.estado, c.estado, Rol.ADMINISTRADOR)) {
                if (SolicitudFlujo.requiereMotivo(c.estado) && c.motivoCancelacion.isBlank()) return@launch
                nueva = nueva.copy(
                    estado = c.estado,
                    motivoCancelacion = if (SolicitudFlujo.requiereMotivo(c.estado)) c.motivoCancelacion.trim() else nueva.motivoCancelacion
                )
                repo.registrarHistorial(id, autor(),
                    if (SolicitudFlujo.requiereMotivo(c.estado)) "Motivo: ${c.motivoCancelacion.trim()}" else "",
                    accion = "Cambio de estado", perfil = perfil(),
                    estadoAnterior = s.estado, estadoNuevo = c.estado)
                aviso("Actualización de estado", "${s.codigo} ahora está en: ${c.estado}")
            }

            if (c.comentario.isNotBlank()) {
                repo.registrarHistorial(id, autor(), c.comentario.trim(),
                    accion = "Comentario de seguimiento", perfil = perfil(), interno = c.comentarioInterno)
            }

            repo.guardar(nueva)
            onListo()
        }
    }

    /** TÉCNICO: registra avance, cambio de estado, solución y evidencia de una sola vez. */
    fun guardarAvanceTecnico(id: Int, a: AvanceTecnico, onListo: () -> Unit = {}) {
        if (SesionManager.rol != Rol.TECNICO) return
        viewModelScope.launch {
            val s = repo.obtener(id) ?: return@launch
            var nueva = s

            if (a.estado != s.estado && SolicitudFlujo.puedeCambiar(s.estado, a.estado, Rol.TECNICO)) {
                if (SolicitudFlujo.requiereResolucion(a.estado) && a.resolucion.isBlank()) return@launch
                nueva = if (SolicitudFlujo.requiereResolucion(a.estado)) {
                    nueva.copy(estado = a.estado, resolucion = a.resolucion.trim(), fechaResolucion = System.currentTimeMillis())
                } else {
                    nueva.copy(estado = a.estado)
                }
                repo.registrarHistorial(id, autor(),
                    if (SolicitudFlujo.requiereResolucion(a.estado)) "Solución: ${a.resolucion.trim()}" else "",
                    accion = if (SolicitudFlujo.requiereResolucion(a.estado)) "Resolución registrada" else "Cambio de estado",
                    perfil = perfil(), estadoAnterior = s.estado, estadoNuevo = a.estado)
                when (a.estado) {
                    SolicitudFlujo.RESUELTA -> aviso("Solicitud resuelta", "${s.codigo}: pendiente de confirmación del cliente")
                    SolicitudFlujo.PENDIENTE_INFO -> aviso("Pendiente de información", "${s.codigo}: se requiere información del cliente")
                    else -> aviso("Solicitud en proceso", "${s.codigo} ahora está en: ${a.estado}")
                }
            }

            if (a.comentario.isNotBlank() || a.fotoUri != null) {
                repo.registrarHistorial(id, autor(), a.comentario.trim(), a.fotoUri,
                    accion = if (a.fotoUri != null) "Avance con evidencia" else "Avance",
                    perfil = perfil(), interno = a.comentarioInterno)
            }

            repo.guardar(nueva)
            onListo()
        }
    }

    /**
     * CLIENTE: enviar borrador, responder información, confirmar resolución o pedir reapertura.
     * [comentario] queda en el historial junto con el cambio de estado.
     */
    fun accionCliente(id: Int, nuevoEstado: String, comentario: String = "", onListo: () -> Unit = {}) {
        if (SesionManager.rol != Rol.CLIENTE) return
        viewModelScope.launch {
            val s = repo.obtener(id) ?: return@launch
            if (!SolicitudFlujo.puedeCambiar(s.estado, nuevoEstado, Rol.CLIENTE)) return@launch
            val accion = when {
                s.estado == SolicitudFlujo.BORRADOR -> "Solicitud enviada"
                s.estado == SolicitudFlujo.PENDIENTE_INFO -> "Información enviada"
                nuevoEstado == SolicitudFlujo.CERRADA -> "Resolución confirmada"
                else -> "Reapertura solicitada"
            }
            repo.guardar(s.copy(estado = nuevoEstado))
            repo.registrarHistorial(id, autor(), comentario.trim(), accion = accion, perfil = perfil(),
                estadoAnterior = s.estado, estadoNuevo = nuevoEstado)
            when (accion) {
                "Solicitud enviada" -> aviso("Nueva solicitud recibida", "${s.codigo}: ${s.titulo}")
                "Reapertura solicitada" -> aviso("Solicitud reabierta", "${s.codigo} volvió a revisión")
                "Resolución confirmada" -> aviso("Solicitud cerrada", "${s.codigo} fue cerrada")
                else -> aviso("Información recibida", "${s.codigo} volvió a revisión")
            }
            onListo()
        }
    }

    /**
     * Deja registro de que la referencia se compartió por WhatsApp.
     * Si [simulado] es true no se abre WhatsApp: se simula el envío con un aviso local.
     */
    fun registrarWhatsApp(id: Int, codigo: String, simulado: Boolean) {
        viewModelScope.launch {
            val texto = if (simulado) "Referencia enviada por WhatsApp (envío simulado)"
            else "Referencia compartida por WhatsApp"
            repo.registrarHistorial(id, autor(), texto, accion = "WhatsApp", perfil = perfil())
            if (simulado) aviso("WhatsApp (simulado)", "Se envió la referencia de $codigo")
        }
    }

    // ---------------------------------------------------------------- Formulario

    private val _uiState = MutableStateFlow(SolicitudUiState())
    val uiState: StateFlow<SolicitudUiState> = _uiState.asStateFlow()

    fun cargar(id: Int) {
        if (id == 0) return
        viewModelScope.launch {
            repo.obtener(id)?.let { s ->
                _uiState.value = SolicitudUiState(
                    id = s.id, codigo = s.codigo, estado = s.estado, fecha = s.fecha,
                    titulo = s.titulo, descripcion = s.descripcion, categoria = s.categoria,
                    servicio = s.servicio, evidenciaUri = s.evidenciaUri
                )
            }
        }
    }

    fun onTituloChange(v: String) {
        _uiState.value = _uiState.value.copy(titulo = v, tituloError = null)
    }

    fun onDescripcionChange(v: String) {
        _uiState.value = _uiState.value.copy(descripcion = v, descripcionError = null)
    }

    fun onCategoriaChange(v: String) {
        _uiState.value = _uiState.value.copy(categoria = v, categoriaError = null)
    }

    fun onServicioChange(v: String) {
        _uiState.value = _uiState.value.copy(servicio = v, servicioError = null)
    }

    fun onEvidenciaChange(uri: String?) {
        _uiState.value = _uiState.value.copy(evidenciaUri = uri, evidenciaError = null)
    }

    fun onEvidenciaError(mensaje: String) {
        _uiState.value = _uiState.value.copy(evidenciaError = mensaje)
    }

    /** El formulario es "borrador" si es nuevo o si ya estaba guardado como borrador. */
    val esBorradorPosible: Boolean
        get() = _uiState.value.id == 0 || _uiState.value.estado == SolicitudFlujo.BORRADOR

    /**
     * Guarda la solicitud.
     * - [enviar] = true: valida todo; si era nueva o borrador queda "Recibida" con su código.
     * - [enviar] = false: guarda temporalmente como borrador (solo exige el título).
     */
    fun guardar(enviar: Boolean = true) {
        val s = _uiState.value
        val tituloError = if (s.titulo.isBlank()) "El título es obligatorio" else null
        val descripcionError = when {
            !enviar -> null
            s.descripcion.isBlank() -> "La descripción es obligatoria"
            s.descripcion.trim().length < 10 -> "Mínimo 10 caracteres"
            else -> null
        }
        val categoriaError = if (enviar && s.categoria.isBlank()) "Selecciona una categoría" else null
        val servicioError = if (enviar && s.servicio.isBlank()) "Selecciona un servicio" else null

        if (listOf(tituloError, descripcionError, categoriaError, servicioError).any { it != null }) {
            _uiState.value = s.copy(
                tituloError = tituloError, descripcionError = descripcionError,
                categoriaError = categoriaError, servicioError = servicioError
            )
            return
        }

        val eraBorrador = s.id == 0 || s.estado == SolicitudFlujo.BORRADOR
        val nuevoEstado = when {
            !enviar && eraBorrador -> SolicitudFlujo.BORRADOR
            enviar && eraBorrador -> SolicitudFlujo.RECIBIDA
            else -> s.estado
        }

        _uiState.value = s.copy(guardando = true)
        viewModelScope.launch {
            val anterior = if (s.id == 0) null else repo.obtener(s.id)
            val base = anterior ?: SolicitudEntity(
                codigo = "SOL-" + UUID.randomUUID().toString().take(8).uppercase(),
                titulo = "", descripcion = "", categoria = "", servicio = "", evidenciaUri = null,
                estado = nuevoEstado, fecha = System.currentTimeMillis(),
                clienteCorreo = SesionManager.usuario.value?.correo.orEmpty()
            )
            val idGuardado = repo.guardar(
                base.copy(
                    titulo = s.titulo.trim(),
                    descripcion = s.descripcion.trim(),
                    categoria = s.categoria,
                    servicio = s.servicio,
                    evidenciaUri = s.evidenciaUri,
                    estado = nuevoEstado,
                    // al enviar un borrador, la fecha de creación es la del envío
                    fecha = if (eraBorrador && enviar) System.currentTimeMillis() else base.fecha
                )
            )
            val solicitudId = if (s.id == 0) idGuardado.toInt() else s.id
            val accion = when {
                nuevoEstado == SolicitudFlujo.BORRADOR -> "Borrador guardado"
                eraBorrador -> "Solicitud creada"
                else -> "Datos editados"
            }
            repo.registrarHistorial(
                solicitudId = solicitudId, autor = autor(), texto = "", fotoUri = s.evidenciaUri,
                accion = accion, perfil = perfil(),
                estadoAnterior = anterior?.estado, estadoNuevo = nuevoEstado
            )
            if (eraBorrador && enviar) aviso("Nueva solicitud recibida", "${base.codigo}: ${s.titulo}")
            _uiState.value = _uiState.value.copy(guardando = false, guardadoExitosamente = true)
        }
    }
}
