package com.example.induztek.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
        singleLine = true,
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