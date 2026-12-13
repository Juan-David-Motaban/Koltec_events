package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.repository.UsuarioRepository
import com.example.myapplication.validation.Validators

data class RecuperarUiState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val codigoSimulado: String? = null,
    val password: String = "",
    val confirmacion: String = "",
    val errores: Map<String, String> = emptyMap(),
    val mensaje: String? = null,
    val completado: Boolean = false
)

class RecuperarPasswordViewModel(
    private val repo: UsuarioRepository = UsuarioRepository(),
    private val generarCodigo: () -> String = { (100000..999999).random().toString() }
) : ViewModel() {

    var uiState by mutableStateOf(RecuperarUiState())
        private set

    private var codigoEmitido: String? = null

    fun onCorreo(v: String) {
        uiState = uiState.copy(correo = v, errores = uiState.errores - "correo", mensaje = null)
    }

    fun onCodigo(v: String) {
        uiState = uiState.copy(codigo = v.filter { it.isDigit() }.take(6), errores = uiState.errores - "codigo", mensaje = null)
    }

    fun onPassword(v: String) {
        uiState = uiState.copy(password = v, errores = uiState.errores - "password", mensaje = null)
    }

    fun onConfirmacion(v: String) {
        uiState = uiState.copy(confirmacion = v, errores = uiState.errores - "confirmacion", mensaje = null)
    }

    fun enviarCodigo() {
        val s = uiState
        val error = Validators.email(s.correo)
            ?: if (!repo.existeCorreo(s.correo)) "No existe una cuenta con ese correo" else null
        if (error != null) {
            uiState = s.copy(errores = mapOf("correo" to error))
            return
        }
        val codigo = generarCodigo()
        codigoEmitido = codigo
        uiState = s.copy(paso = 2, codigoSimulado = codigo, errores = emptyMap(), mensaje = null)
    }

    fun restablecer() {
        val s = uiState
        val errores = mutableMapOf<String, String>()
        if (s.codigo != codigoEmitido) errores["codigo"] = "Código incorrecto"
        Validators.password(s.password)?.let { errores["password"] = it }
        if (s.confirmacion != s.password) errores["confirmacion"] = "Las contraseñas no coinciden"
        if (errores.isNotEmpty()) {
            uiState = s.copy(errores = errores)
            return
        }
        uiState = if (repo.restablecerPassword(s.correo, s.password)) {
            codigoEmitido = null
            s.copy(completado = true, errores = emptyMap(), mensaje = "Contraseña actualizada. Ya puedes iniciar sesión.")
        } else {
            s.copy(mensaje = "No se pudo actualizar la contraseña")
        }
    }

    fun volver() {
        codigoEmitido = null
        uiState = uiState.copy(
            paso = 1, codigo = "", codigoSimulado = null,
            password = "", confirmacion = "", errores = emptyMap(), mensaje = null
        )
    }
}