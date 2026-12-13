package com.example.myapplication.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AppTextField
import com.example.myapplication.viewmodel.RecuperarPasswordViewModel

@Composable
fun RecuperarPasswordScreen(
    onVolver: () -> Unit,
    viewModel: RecuperarPasswordViewModel = viewModel()
) {
    val s = viewModel.uiState
    var ver by remember { mutableStateOf(false) }
    val transformacion = if (ver) VisualTransformation.None else PasswordVisualTransformation()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Recuperar contraseña", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            if (s.paso == 1) "Ingresa el correo de tu cuenta." else "Ingresa el código y define tu nueva contraseña.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Crossfade(targetState = s.paso, label = "pasos") { paso ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (paso == 1) {
                    AppTextField(
                        "Correo electrónico", s.correo, viewModel::onCorreo, Icons.Filled.Email,
                        Modifier.fillMaxWidth(), s.errores["correo"], KeyboardType.Email
                    )
                } else {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("Correo simulado", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Tu código de verificación es ${s.codigoSimulado.orEmpty()}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    AppTextField(
                        "Código de 6 dígitos", s.codigo, viewModel::onCodigo, Icons.Filled.Pin,
                        Modifier.fillMaxWidth(), s.errores["codigo"], KeyboardType.Number
                    )
                    AppTextField(
                        "Nueva contraseña", s.password, viewModel::onPassword, Icons.Filled.Lock,
                        Modifier.fillMaxWidth(), s.errores["password"], KeyboardType.Password,
                        visualTransformation = transformacion,
                        trailing = {
                            IconButton(onClick = { ver = !ver }) {
                                Icon(if (ver) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Mostrar u ocultar contraseña")
                            }
                        }
                    )
                    AppTextField(
                        "Repetir contraseña", s.confirmacion, viewModel::onConfirmacion, Icons.Filled.Lock,
                        Modifier.fillMaxWidth(), s.errores["confirmacion"], KeyboardType.Password,
                        visualTransformation = transformacion
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = s.mensaje != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val color = if (s.completado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(if (s.completado) Icons.Filled.CheckCircle else Icons.Filled.Error, null, tint = color)
                Text(s.mensaje.orEmpty(), color = color, fontWeight = FontWeight.SemiBold)
            }
        }

        if (s.completado) {
            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp)
            ) { Text("IR A INICIAR SESIÓN", fontWeight = FontWeight.Bold) }
        } else {
            Button(
                onClick = { if (s.paso == 1) viewModel.enviarCodigo() else viewModel.restablecer() },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp)
            ) { Text(if (s.paso == 1) "ENVIAR CÓDIGO" else "CAMBIAR CONTRASEÑA", fontWeight = FontWeight.Bold) }

            OutlinedButton(
                onClick = { if (s.paso == 1) onVolver() else viewModel.volver() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) { Text(if (s.paso == 1) "VOLVER" else "CAMBIAR CORREO", fontWeight = FontWeight.Bold) }
        }
    }
}