package com.example.induztek.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.induztek.R

@Composable
fun CampoContrasena(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    var mostrarContrasena by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(text = label)
        },
        enabled = enabled,
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) {
            {
                Text(text = error)
            }
        } else {
            null
        },
        leadingIcon = if (error != null) {
            {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        } else {
            null
        },
        visualTransformation = if (mostrarContrasena) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
        ),
        trailingIcon = {
            IconButton(
                onClick = {
                    mostrarContrasena = !mostrarContrasena
                },
                enabled = enabled,
            ) {
                Icon(
                    painter = painterResource(
                        id = if (mostrarContrasena) {
                            R.drawable.ic_ojo_ocultar
                        } else {
                            R.drawable.ic_ojo_mostrar
                        },
                    ),
                    contentDescription = if (mostrarContrasena) {
                        "Ocultar contraseña"
                    } else {
                        "Mostrar contraseña"
                    },
                )
            }
        },
        modifier = modifier,
    )
}