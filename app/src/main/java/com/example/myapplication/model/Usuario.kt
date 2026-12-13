package com.example.myapplication.model

enum class TipoUsuario(val etiqueta: String, val descripcion: String) {
    EJECUTIVO_COMERCIAL("Ejecutivo comercial", "Registra oportunidades y envía propuestas o contactos."),
    SUPERVISOR_COMERCIAL("Supervisor comercial", "Filtra, revisa y gestiona el estado de las oportunidades."),
    GESTOR_ACTIVACIONES("Gestión de activaciones", "Coordina activaciones y registra resultados."),
    ADMINISTRADOR("Usuario administración", "Gestiona usuarios, empresas y todas las oportunidades.");

    val puedeRegistrarOportunidad: Boolean
        get() = this == EJECUTIVO_COMERCIAL || this == ADMINISTRADOR

    val puedeGestionarEstado: Boolean
        get() = this == SUPERVISOR_COMERCIAL || this == ADMINISTRADOR

    val puedeCoordinarActivaciones: Boolean
        get() = this == GESTOR_ACTIVACIONES || this == ADMINISTRADOR

    val veTodasLasOportunidades: Boolean
        get() = this != EJECUTIVO_COMERCIAL
}

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val passwordHash: String,
    val tipo: TipoUsuario = TipoUsuario.EJECUTIVO_COMERCIAL,
    val empresaId: Int? = null
)