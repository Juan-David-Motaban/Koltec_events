package com.example.myapplication

import com.example.myapplication.repository.UsuarioRepository
import com.example.myapplication.viewmodel.RecuperarPasswordViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecuperarPasswordViewModelTest {

    private val repo = mockk<UsuarioRepository>()
    private val vm = RecuperarPasswordViewModel(repo) { "123456" }

    private fun avanzarAlPaso2() {
        every { repo.existeCorreo("ana@demo.cl") } returns true
        vm.onCorreo("ana@demo.cl")
        vm.enviarCodigo()
    }

    @Test fun correo_invalido_no_avanza() {
        vm.onCorreo("sin-arroba")
        vm.enviarCodigo()
        assertEquals(1, vm.uiState.paso)
        assertNotNull(vm.uiState.errores["correo"])
    }

    @Test fun correo_inexistente_no_avanza() {
        every { repo.existeCorreo("nadie@demo.cl") } returns false
        vm.onCorreo("nadie@demo.cl")
        vm.enviarCodigo()
        assertEquals(1, vm.uiState.paso)
        assertEquals("No existe una cuenta con ese correo", vm.uiState.errores["correo"])
    }

    @Test fun correo_existente_avanza_y_muestra_el_codigo() {
        avanzarAlPaso2()
        assertEquals(2, vm.uiState.paso)
        assertEquals("123456", vm.uiState.codigoSimulado)
    }

    @Test fun codigo_solo_acepta_digitos_y_maximo_seis() {
        vm.onCodigo("12ab34567")
        assertEquals("123456", vm.uiState.codigo)
    }

    @Test fun codigo_incorrecto_no_restablece() {
        avanzarAlPaso2()
        vm.onCodigo("000000")
        vm.onPassword("Nueva123")
        vm.onConfirmacion("Nueva123")
        vm.restablecer()
        assertEquals("Código incorrecto", vm.uiState.errores["codigo"])
        assertFalse(vm.uiState.completado)
        verify(exactly = 0) { repo.restablecerPassword(any(), any()) }
    }

    @Test fun contrasenas_distintas_no_restablecen() {
        avanzarAlPaso2()
        vm.onCodigo("123456")
        vm.onPassword("Nueva123")
        vm.onConfirmacion("Otra123")
        vm.restablecer()
        assertNotNull(vm.uiState.errores["confirmacion"])
        assertFalse(vm.uiState.completado)
    }

    @Test fun password_corta_muestra_error() {
        avanzarAlPaso2()
        vm.onCodigo("123456")
        vm.onPassword("abc")
        vm.onConfirmacion("abc")
        vm.restablecer()
        assertNotNull(vm.uiState.errores["password"])
    }

    @Test fun flujo_completo_actualiza_la_contrasena() {
        every { repo.restablecerPassword("ana@demo.cl", "Nueva123") } returns true
        avanzarAlPaso2()
        vm.onCodigo("123456")
        vm.onPassword("Nueva123")
        vm.onConfirmacion("Nueva123")
        vm.restablecer()
        assertTrue(vm.uiState.completado)
        verify { repo.restablecerPassword("ana@demo.cl", "Nueva123") }
    }

    @Test fun volver_reinicia_el_paso_y_el_codigo() {
        avanzarAlPaso2()
        vm.volver()
        assertEquals(1, vm.uiState.paso)
        assertNull(vm.uiState.codigoSimulado)
    }
}