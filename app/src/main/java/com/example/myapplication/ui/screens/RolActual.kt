package com.example.myapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.myapplication.App
import com.example.myapplication.model.TipoUsuario
import com.example.myapplication.repository.UsuarioRepository

@Composable
fun rememberTipoUsuario(): TipoUsuario = remember {
    UsuarioRepository().buscarPorCorreo(App.container.session.currentUser.orEmpty())?.tipo
        ?: TipoUsuario.EJECUTIVO_COMERCIAL
}