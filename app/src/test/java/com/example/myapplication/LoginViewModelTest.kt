package com.example.myapplication

import com.example.myapplication.model.Usuario
import com.example.myapplication.repository.AuthRepository
import com.example.myapplication.ui.login.LoginViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginViewModelTest {

    private val repo = mockk<AuthRepository>()
    private val vm = LoginViewModel(repo)

    @Test fun campos_vacios_muestran_error_y_no_consultan_el_repositorio() {
        var navego = false
        vm.submit { navego = true }
        assertEquals("Ingresa tu correo y contraseña", vm.uiState.error)
        assertEquals(false, navego)
        verify(exactly = 0) { repo.login(any(), any(), any()) }
    }

    @Test fun credenciales_invalidas_muestran_error() {
        every { repo.login("a@b.cl", "x", true) } returns null
        vm.onUsernameChange("a@b.cl")
        vm.onPasswordChange("x")
        vm.submit { }
        assertEquals("Credenciales inválidas", vm.uiState.error)
    }

    @Test fun login_exitoso_entrega_la_ruta_y_limpia_la_password() {
        val u = Usuario(1, "Ana", "a@b.cl", "hash")
        every { repo.login("a@b.cl", "x", true) } returns u
        every { repo.rutaInicial(u) } returns "Dashboard/a@b.cl"
        vm.onUsernameChange("a@b.cl")
        vm.onPasswordChange("x")
        var ruta: String? = null
        vm.submit { ruta = it }
        assertEquals("Dashboard/a@b.cl", ruta)
        assertEquals("", vm.uiState.password)
        assertNull(vm.uiState.error)
    }

    @Test fun cambiar_un_campo_limpia_el_error() {
        vm.submit { }
        vm.onUsernameChange("a")
        assertNull(vm.uiState.error)
    }
}