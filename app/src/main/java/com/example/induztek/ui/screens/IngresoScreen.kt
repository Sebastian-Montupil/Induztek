package com.example.induztek.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.induztek.ui.components.CampoContrasena
import com.example.induztek.ui.theme.InduztekTheme
import com.example.induztek.viewmodel.IngresoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngresoScreen(
    onIngresoExitoso: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IngresoViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var errorPermiso by remember {
        mutableStateOf<String?>(null)
    }

    val permisoRedLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        if (concedido) {
            errorPermiso = null
            viewModel.iniciarSesion(onIngresoExitoso)
        } else {
            errorPermiso =
                "Debes permitir el acceso a la red local para conectarte al servidor."
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Induztek Terreno")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Inicio de sesión",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = uiState.correo,
                onValueChange = {
                    viewModel.onCorreoCambia(it)
                },
                label = {
                    Text(text = "Correo electrónico")
                },
                enabled = !uiState.cargando,
                singleLine = true,
                isError = uiState.errorCorreo != null,
                supportingText = if (uiState.errorCorreo != null) {
                    {
                        Text(text = uiState.errorCorreo.orEmpty())
                    }
                } else {
                    null
                },
                trailingIcon = if (uiState.errorCorreo != null) {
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            CampoContrasena(
                value = uiState.contrasena,
                onValueChange = {
                    viewModel.onContrasenaCambia(it)
                },
                label = "Contraseña",
                error = uiState.errorContrasena,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorPermiso != null) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = errorPermiso.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (
                uiState.errorIngreso != null &&
                uiState.errorCorreo == null &&
                uiState.errorContrasena == null
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = uiState.errorIngreso.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    errorPermiso = null

                    if (viewModel.validarFormulario()) {
                        val necesitaPermiso =
                            Build.VERSION.SDK_INT >= 37 &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_LOCAL_NETWORK,
                                    ) != PackageManager.PERMISSION_GRANTED

                        if (necesitaPermiso) {
                            permisoRedLocal.launch(
                                Manifest.permission.ACCESS_LOCAL_NETWORK,
                            )
                        } else {
                            viewModel.iniciarSesion(onIngresoExitoso)
                        }
                    }
                },
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.cargando) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.height(24.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    Text(text = "Ingresar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IngresoScreenPreview() {
    InduztekTheme {
        IngresoScreen(onIngresoExitoso = {})
    }
}