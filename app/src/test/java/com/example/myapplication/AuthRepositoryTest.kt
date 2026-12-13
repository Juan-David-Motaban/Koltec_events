package com.example.myapplication

import com.example.myapplication.data.local.SessionStore
import com.example.myapplication.model.Usuario
import com.example.myapplication.repository.AuthRepository
import com.example.myapplication.repository.UsuarioRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthRepositoryTest {

    private val usuarios = mockk<UsuarioRepository>()
    private val session = mockk<SessionStore>(relaxed = true)
    private val repo = AuthRepository(usuarios, session)

    private val ana = Usuario(1, "Ana", "ana@demo.cl", "hash")

    @Test fun login_correcto_abre_sesion() {
        every { usuarios.autenticar("ana@demo.cl", "Clave123") } returns ana
        assertEquals(ana, repo.login(" ana@demo.cl ", "Clave123", true))
        verify { session.login("ana@demo.cl", true) }
    }

    @Test fun login_incorrecto_no_abre_sesion() {
        every { usuarios.autenticar(any(), any()) } returns null
        assertNull(repo.login("ana@demo.cl", "mala", true))
        verify(exactly = 0) { session.login(any(), any()) }
    }

    @Test fun rutaInicial_sin_empresa_va_a_mi_empresa() {
        assertEquals("MiEmpresa/ana@demo.cl", repo.rutaInicial(ana))
    }

    @Test fun rutaInicial_con_empresa_va_al_dashboard() {
        assertEquals("Dashboard/ana@demo.cl", repo.rutaInicial(ana.copy(empresaId = 2)))
    }

    @Test fun usuarioActual_busca_el_correo_de_la_sesion() {
        every { session.currentUser } returns "ana@demo.cl"
        every { usuarios.buscarPorCorreo("ana@demo.cl") } returns ana
        assertEquals(ana, repo.usuarioActual())
    }

    @Test fun logout_cierra_la_sesion() {
        repo.logout()
        verify { session.logout() }
    }
}