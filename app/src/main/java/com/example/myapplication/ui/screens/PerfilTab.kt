package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AppTextField
import com.example.myapplication.ui.components.InfoRow
import com.example.myapplication.viewmodel.PerfilViewModel
import kotlinx.coroutines.delay

@Composable
fun PerfilTab(
    onMiEmpresa: () -> Unit,
    onVerBaseDatos: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PerfilViewModel = viewModel()
) {
    val s = viewModel.uiState
    var ver by remember { mutableStateOf(false) }
    val transformacion = if (ver) VisualTransformation.None else PasswordVisualTransformation()

    LaunchedEffect(Unit) { viewModel.cargar() }
    LaunchedEffect(s.mensaje) {
        if (s.mensaje != null) {
            delay(2500)
            viewModel.cerrarMensaje()
        }
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Mi perfil", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(Icons.Filled.Person, "Nombre", s.usuario?.nombre.orEmpty())
                InfoRow(Icons.Filled.Email, "Correo", s.usuario?.correo.orEmpty())
                InfoRow(Icons.Filled.Badge, "Tipo de usuario", s.usuario?.tipo?.etiqueta.orEmpty())
                InfoRow(Icons.Filled.Business, "Empresa", s.empresa ?: "Sin empresa asociada")
            }
        }

        if (s.mensaje != null) {
            Text(s.mensaje, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
            onClick = viewModel::iniciarEdicion,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Filled.Edit, null)
            Spacer(Modifier.width(8.dp))
            Text("EDITAR PERFIL", fontWeight = FontWeight.Bold)
        }
        Button(onClick = onMiEmpresa, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
            Icon(Icons.Filled.Business, null)
            Spacer(Modifier.width(8.dp))
            Text("MI EMPRESA", fontWeight = FontWeight.Bold)
        }
        // NUEVO: la base de datos solo la ve la cuenta "admin"
        if (s.usuario?.correo.equals("admin", ignoreCase = true)) {
            OutlinedButton(
                onClick = onVerBaseDatos,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(Icons.Filled.Storage, null)
                Spacer(Modifier.width(8.dp))
                Text("VER BASE DE DATOS", fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(
            onClick = { viewModel.cerrarSesion(); onLogout() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
            Spacer(Modifier.width(8.dp))
            Text("CERRAR SESIÓN", fontWeight = FontWeight.Bold)
        }
    }

    if (s.editando) {
        AlertDialog(
            onDismissRequest = viewModel::cancelarEdicion,
            title = { Text("Editar perfil") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        "Nombre completo", s.nombre, viewModel::onNombre, Icons.Filled.Person,
                        Modifier.fillMaxWidth(), s.errores["nombre"]
                    )
                    Text("Cambiar contraseña (opcional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    AppTextField(
                        "Contraseña actual", s.passwordActual, viewModel::onPasswordActual, Icons.Filled.Lock,
                        Modifier.fillMaxWidth(), s.errores["passwordActual"], KeyboardType.Password,
                        visualTransformation = transformacion,
                        trailing = {
                            IconButton(onClick = { ver = !ver }) {
                                Icon(if (ver) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Mostrar u ocultar contraseña")
                            }
                        }
                    )
                    AppTextField(
                        "Nueva contraseña", s.passwordNueva, viewModel::onPasswordNueva, Icons.Filled.Lock,
                        Modifier.fillMaxWidth(), s.errores["passwordNueva"], KeyboardType.Password,
                        visualTransformation = transformacion
                    )
                    AppTextField(
                        "Repetir contraseña", s.confirmacion, viewModel::onConfirmacion, Icons.Filled.Lock,
                        Modifier.fillMaxWidth(), s.errores["confirmacion"], KeyboardType.Password,
                        visualTransformation = transformacion
                    )
                }
            },
            confirmButton = { Button(onClick = viewModel::guardar) { Text("GUARDAR") } },
            dismissButton = { TextButton(onClick = viewModel::cancelarEdicion) { Text("CANCELAR") } }
        )
    }
}