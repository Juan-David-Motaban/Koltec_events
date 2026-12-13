package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.Usuario
import com.example.myapplication.repository.AuthRepository
import com.example.myapplication.repository.OrganizacionRepository
import com.example.myapplication.repository.UsuarioRepository
import com.example.myapplication.validation.Validators

data class PerfilUiState(
    val usuario: Usuario? = null,
    val empresa: String? = null,
    val editando: Boolean = false,
    val nombre: String = "",
    val passwordActual: String = "",
    val passwordNueva: String = "",
    val confirmacion: String = "",
    val errores: Map<String, String> = emptyMap(),
    val mensaje: String? = null
)

class PerfilViewModel(
    private val auth: AuthRepository = AuthRepository(),
    private val empresas: OrganizacionRepository = OrganizacionRepository(),
    private val usuarios: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    var uiState by mutableStateOf(PerfilUiState())
        private set

    init {
        cargar()
    }

    fun cargar() {
        val u = auth.usuarioActual()
        uiState = uiState.copy(usuario = u, empresa = u?.empresaId?.let { empresas.buscarPorId(it)?.nombre })
    }

    fun cerrarSesion() = auth.logout()

    fun iniciarEdicion() {
        uiState = uiState.copy(
            editando = true, nombre = uiState.usuario?.nombre.orEmpty(),
            passwordActual = "", passwordNueva = "", confirmacion = "",
            errores = emptyMap(), mensaje = null
        )
    }

    fun cancelarEdicion() {
        uiState = uiState.copy(editando = false, errores = emptyMap())
    }

    fun onNombre(v: String) { uiState = uiState.copy(nombre = v, errores = uiState.errores - "nombre") }
    fun onPasswordActual(v: String) { uiState = uiState.copy(passwordActual = v, errores = uiState.errores - "passwordActual") }
    fun onPasswordNueva(v: String) { uiState = uiState.copy(passwordNueva = v, errores = uiState.errores - "passwordNueva") }
    fun onConfirmacion(v: String) { uiState = uiState.copy(confirmacion = v, errores = uiState.errores - "confirmacion") }
    fun cerrarMensaje() { uiState = uiState.copy(mensaje = null) }

    fun guardar() {
        val s = uiState
        val u = s.usuario ?: return
        val errores = mutableMapOf<String, String>()
        Validators.text(s.nombre, "El nombre")?.let { errores["nombre"] = it }
        val cambiaPassword = s.passwordActual.isNotEmpty() || s.passwordNueva.isNotEmpty() || s.confirmacion.isNotEmpty()
        if (cambiaPassword) {
            if (s.passwordActual.isBlank()) errores["passwordActual"] = "Ingresa tu contraseña actual"
            Validators.password(s.passwordNueva)?.let { errores["passwordNueva"] = it }
            if (s.confirmacion != s.passwordNueva) errores["confirmacion"] = "Las contraseñas no coinciden"
        }
        if (errores.isNotEmpty()) {
            uiState = s.copy(errores = errores)
            return
        }
        if (cambiaPassword && !usuarios.cambiarPassword(u.correo, s.passwordActual, s.passwordNueva)) {
            uiState = s.copy(errores = mapOf("passwordActual" to "Contraseña actual incorrecta"))
            return
        }
        usuarios.actualizarNombre(u.correo, s.nombre)
        cargar()
        uiState = uiState.copy(editando = false, errores = emptyMap(), mensaje = "Perfil actualizado")
    }
}