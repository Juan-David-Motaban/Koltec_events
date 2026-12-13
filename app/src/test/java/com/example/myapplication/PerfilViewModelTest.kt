package com.example.myapplication

import com.example.myapplication.model.Organizacion
import com.example.myapplication.model.Usuario
import com.example.myapplication.repository.AuthRepository
import com.example.myapplication.repository.OrganizacionRepository
import com.example.myapplication.repository.UsuarioRepository
import com.example.myapplication.viewmodel.PerfilViewModel
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PerfilViewModelTest {

    private val auth = mockk<AuthRepository>()
    private val empresas = mockk<OrganizacionRepository>()
    private val usuarios = mockk<UsuarioRepository>()
    private val ana = Usuario(1, "Ana", "ana@demo.cl", "hash")

    private fun crear(usuario: Usuario? = ana): PerfilViewModel {
        every { auth.usuarioActual() } returns usuario
        return PerfilViewModel(auth, empresas, usuarios)
    }

    @Test fun cargar_expone_el_usuario_sin_empresa() {
        val vm = crear()
        assertEquals(ana, vm.uiState.usuario)
        assertNull(vm.uiState.empresa)
    }

    @Test fun cargar_expone_el_nombre_de_la_empresa() {
        val org = mockk<Organizacion>()
        every { org.nombre } returns "Demo SA"
        every { empresas.buscarPorId(3) } returns org
        val vm = crear(ana.copy(empresaId = 3))
        assertEquals("Demo SA", vm.uiState.empresa)
    }

    @Test fun iniciarEdicion_precarga_el_nombre() {
        val vm = crear()
        vm.iniciarEdicion()
        assertEquals(true, vm.uiState.editando)
        assertEquals("Ana", vm.uiState.nombre)
    }

    @Test fun guardar_solo_nombre_no_toca_la_contrasena() {
        every { usuarios.actualizarNombre(any(), any()) } returns true
        val vm = crear()
        vm.iniciarEdicion()
        vm.onNombre("Ana Perez")
        vm.guardar()
        verify { usuarios.actualizarNombre("ana@demo.cl", "Ana Perez") }
        verify(exactly = 0) { usuarios.cambiarPassword(any(), any(), any()) }
        assertFalse(vm.uiState.editando)
        assertEquals("Perfil actualizado", vm.uiState.mensaje)
    }

    @Test fun nombre_invalido_no_guarda() {
        val vm = crear()
        vm.iniciarEdicion()
        vm.onNombre("A")
        vm.guardar()
        assertNotNull(vm.uiState.errores["nombre"])
        verify(exactly = 0) { usuarios.actualizarNombre(any(), any()) }
    }

    @Test fun contrasenas_nuevas_distintas_no_guardan() {
        val vm = crear()
        vm.iniciarEdicion()
        vm.onPasswordActual("Clave123")
        vm.onPasswordNueva("Nueva123")
        vm.onConfirmacion("Otra123")
        vm.guardar()
        assertNotNull(vm.uiState.errores["confirmacion"])
        verify(exactly = 0) { usuarios.cambiarPassword(any(), any(), any()) }
    }

    @Test fun contrasena_actual_incorrecta_no_guarda_el_nombre() {
        every { usuarios.cambiarPassword("ana@demo.cl", "mala", "Nueva123") } returns false
        val vm = crear()
        vm.iniciarEdicion()
        vm.onPasswordActual("mala")
        vm.onPasswordNueva("Nueva123")
        vm.onConfirmacion("Nueva123")
        vm.guardar()
        assertEquals("Contraseña actual incorrecta", vm.uiState.errores["passwordActual"])
        verify(exactly = 0) { usuarios.actualizarNombre(any(), any()) }
    }

    @Test fun cambio_de_contrasena_valido_guarda_todo() {
        every { usuarios.cambiarPassword("ana@demo.cl", "Clave123", "Nueva123") } returns true
        every { usuarios.actualizarNombre(any(), any()) } returns true
        val vm = crear()
        vm.iniciarEdicion()
        vm.onPasswordActual("Clave123")
        vm.onPasswordNueva("Nueva123")
        vm.onConfirmacion("Nueva123")
        vm.guardar()
        verify { usuarios.cambiarPassword("ana@demo.cl", "Clave123", "Nueva123") }
        verify { usuarios.actualizarNombre("ana@demo.cl", "Ana") }
        assertFalse(vm.uiState.editando)
    }

    @Test fun cerrarSesion_delega_en_el_repositorio() {
        justRun { auth.logout() }
        crear().cerrarSesion()
        verify { auth.logout() }
    }
}