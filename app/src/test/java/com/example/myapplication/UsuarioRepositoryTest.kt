package com.example.myapplication

import com.example.myapplication.data.local.AppDao
import com.example.myapplication.domain.Hashing
import com.example.myapplication.model.TipoUsuario
import com.example.myapplication.model.Usuario
import com.example.myapplication.repository.UsuarioRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRepositoryTest {

    private val dao = mockk<AppDao>(relaxed = true)
    private val repo = UsuarioRepository(dao)

    private fun usuario(pass: String = "Clave123") =
        Usuario(1, "Ana", "ana@demo.cl", Hashing.sha256(pass))

    @Test fun autenticar_con_password_correcta_devuelve_usuario() {
        every { dao.findUser("ana@demo.cl") } returns usuario()
        assertNotNull(repo.autenticar("ana@demo.cl", "Clave123"))
    }

    @Test fun autenticar_con_password_incorrecta_devuelve_null() {
        every { dao.findUser("ana@demo.cl") } returns usuario()
        assertNull(repo.autenticar("ana@demo.cl", "otra"))
    }

    @Test fun autenticar_con_correo_inexistente_devuelve_null() {
        every { dao.findUser(any()) } returns null
        assertNull(repo.autenticar("nadie@demo.cl", "Clave123"))
    }

    @Test fun existeCorreo_refleja_el_resultado_del_dao() {
        every { dao.findUser("ana@demo.cl") } returns usuario()
        every { dao.findUser("nadie@demo.cl") } returns null
        assertTrue(repo.existeCorreo("ana@demo.cl"))
        assertFalse(repo.existeCorreo("nadie@demo.cl"))
    }

    @Test fun registrar_normaliza_correo_y_hashea_password() {
        val capturado = slot<Usuario>()
        every { dao.insertUser(capture(capturado)) } returns 7L
        val u = repo.registrar("  Ana  ", " ANA@Demo.cl ", "Clave123", TipoUsuario.SUPERVISOR_COMERCIAL)
        assertEquals(7, u.id)
        assertEquals("Ana", capturado.captured.nombre)
        assertEquals("ana@demo.cl", capturado.captured.correo)
        assertEquals(Hashing.sha256("Clave123"), capturado.captured.passwordHash)
        assertEquals(TipoUsuario.SUPERVISOR_COMERCIAL, capturado.captured.tipo)
    }

    @Test fun restablecerPassword_guarda_el_hash() {
        every { dao.updateUserPassword(any(), any()) } returns 1
        assertTrue(repo.restablecerPassword("ana@demo.cl", "Nueva123"))
        verify { dao.updateUserPassword("ana@demo.cl", Hashing.sha256("Nueva123")) }
    }

    @Test fun cambiarPassword_con_actual_correcta_actualiza() {
        every { dao.findUser("ana@demo.cl") } returns usuario("Clave123")
        every { dao.updateUserPassword(any(), any()) } returns 1
        assertTrue(repo.cambiarPassword("ana@demo.cl", "Clave123", "Nueva123"))
        verify { dao.updateUserPassword("ana@demo.cl", Hashing.sha256("Nueva123")) }
    }

    @Test fun cambiarPassword_con_actual_incorrecta_no_actualiza() {
        every { dao.findUser("ana@demo.cl") } returns usuario("Clave123")
        assertFalse(repo.cambiarPassword("ana@demo.cl", "mala", "Nueva123"))
        verify(exactly = 0) { dao.updateUserPassword(any(), any()) }
    }

    @Test fun actualizarNombre_recorta_espacios() {
        every { dao.updateUserProfile(any(), any()) } returns 1
        assertTrue(repo.actualizarNombre("ana@demo.cl", "  Ana Perez  "))
        verify { dao.updateUserProfile("ana@demo.cl", "Ana Perez") }
    }

    @Test fun codigoAdminValido_acepta_solo_el_codigo_correcto() {
        assertTrue(repo.codigoAdminValido(" KOLTEC-ADMIN "))
        assertFalse(repo.codigoAdminValido("incorrecto"))
    }
}