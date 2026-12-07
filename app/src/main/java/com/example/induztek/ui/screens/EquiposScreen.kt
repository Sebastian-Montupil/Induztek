package com.example.induztek.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.induztek.model.CatalogoClientes
import com.example.induztek.ui.viewmodel.EquipoFotoViewModel
import com.example.induztek.ui.viewmodel.EquipoFotoViewModelFactory
import com.example.induztek.viewmodel.EquipoViewModel
import com.example.induztek.viewmodel.EquipoViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onAgregarEquipo: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val equipoViewModel: EquipoViewModel = viewModel(
        factory = EquipoViewModelFactory(context)
    )

    val fotoViewModel: EquipoFotoViewModel = viewModel(
        factory = EquipoFotoViewModelFactory(context)
    )

    val uiState by equipoViewModel.uiState.collectAsStateWithLifecycle()
    val fotoState by fotoViewModel.uiState.collectAsStateWithLifecycle()

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var expandedCliente by remember { mutableStateOf(false) }
    var expandedInstalacion by remember { mutableStateOf(false) }
    var equipoExpandidoId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }
    var equipoCamaraId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }
    var equipoGaleriaId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val selectorAbierto =
        equipoCamaraId != null || equipoGaleriaId != null

    val procesandoFoto = fotoState.subiendo || selectorAbierto

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        val idObjetivo = equipoCamaraId
        equipoCamaraId = null

        if (bitmap != null && idObjetivo != null) {
            fotoViewModel.guardarFotoCamara(idObjetivo, bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val idObjetivo = equipoGaleriaId
        equipoGaleriaId = null

        if (uri != null && idObjetivo != null) {
            fotoViewModel.guardarFotoGaleria(idObjetivo, uri)
        }
    }

    LaunchedEffect(equipoExpandidoId) {
        fotoViewModel.seleccionarEquipo(equipoExpandidoId)
    }

    LaunchedEffect(uiState.mensajeError) {
        val mensaje = uiState.mensajeError
        if (mensaje != null) {
            equipoViewModel.limpiarMensajes()
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    LaunchedEffect(fotoState.mensaje) {
        val mensaje = fotoState.mensaje
        if (mensaje != null) {
            fotoViewModel.limpiarMensaje()
            scope.launch {
                snackbarHostState.showSnackbar(mensaje)
            }
        }
    }

    if (selectedTabIndex == 1) {
        InstrumentosContenido(modifier = modifier) {
            selectedTabIndex = 0
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Equipos e instrumentos") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !procesandoFoto
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Módulo de gestión de equipos e instrumentos de medición utilizados en terreno.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))
            ClimaPanel()
            Spacer(Modifier.height(16.dp))

            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                listOf("Equipos", "Instrumentos").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        enabled = !procesandoFoto,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val clienteSeleccionado = CatalogoClientes.clientes.find {
                it.id == uiState.clienteSeleccionadoId
            }

            ExposedDropdownMenuBox(
                expanded = expandedCliente,
                onExpandedChange = {
                    if (!procesandoFoto) {
                        expandedCliente = !expandedCliente
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = clienteSeleccionado?.nombre ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = !procesandoFoto,
                    label = { Text("Cliente") },
                    placeholder = { Text("Seleccione un cliente") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expandedCliente
                        )
                    },
                    modifier = Modifier
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = !procesandoFoto
                        )
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedCliente,
                    onDismissRequest = { expandedCliente = false }
                ) {
                    CatalogoClientes.clientes.forEach { cliente ->
                        DropdownMenuItem(
                            text = { Text(cliente.nombre) },
                            onClick = {
                                equipoExpandidoId = null
                                equipoViewModel.onClienteSeleccionado(cliente.id)
                                expandedCliente = false
                                expandedInstalacion = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            val instalacionesDisponibles =
                CatalogoClientes.getInstalacionesPorCliente(
                    uiState.clienteSeleccionadoId
                )

            val instalacionHabilitada =
                uiState.clienteSeleccionadoId != null &&
                        instalacionesDisponibles.isNotEmpty() &&
                        !procesandoFoto

            val instalacionSeleccionada = instalacionesDisponibles.find {
                it.id == uiState.instalacionSeleccionadaId
            }

            ExposedDropdownMenuBox(
                expanded = expandedInstalacion && instalacionHabilitada,
                onExpandedChange = {
                    if (instalacionHabilitada) {
                        expandedInstalacion = !expandedInstalacion
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = instalacionSeleccionada?.nombre ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = instalacionHabilitada,
                    label = { Text("Instalación") },
                    placeholder = { Text("Seleccione una instalación") },
                    trailingIcon = {
                        if (instalacionHabilitada) {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expandedInstalacion
                            )
                        }
                    },
                    modifier = Modifier
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = instalacionHabilitada
                        )
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedInstalacion && instalacionHabilitada,
                    onDismissRequest = { expandedInstalacion = false }
                ) {
                    instalacionesDisponibles.forEach { instalacion ->
                        DropdownMenuItem(
                            text = { Text(instalacion.nombre) },
                            onClick = {
                                equipoExpandidoId = null
                                equipoViewModel.onInstalacionSeleccionada(
                                    instalacion.id
                                )
                                expandedInstalacion = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (
                    uiState.clienteSeleccionadoId == null ||
                    uiState.instalacionSeleccionadaId == null
                ) {
                    Text(
                        text = "Seleccione un cliente y una instalación para consultar los equipos.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (uiState.equipos.isEmpty()) {
                    Text(
                        text = "Todavía no hay equipos registrados en esta instalación.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = uiState.equipos,
                            key = { it.id }
                        ) { equipo ->
                            val expandido = equipoExpandidoId == equipo.id
                            val fotosDelEquipo = fotoState.equipoId == equipo.id

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize()
                                    .clickable(enabled = !procesandoFoto) {
                                        equipoExpandidoId =
                                            if (expandido) null else equipo.id
                                    }
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        text = equipo.nombre,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = "Tipo: ${equipo.tipo} | Marca: ${equipo.marca}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Text(
                                        text = "Modelo: ${equipo.modelo.ifBlank { "N/A" }} | Serie: ${equipo.numeroSerie}",
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    if (expandido) {
                                        Spacer(Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                enabled = !procesandoFoto &&
                                                        equipo.id > 0L,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    equipoCamaraId = equipo.id
                                                    try {
                                                        cameraLauncher.launch(null)
                                                    } catch (e: Exception) {
                                                        equipoCamaraId = null
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                "No se pudo abrir la cámara."
                                                            )
                                                        }
                                                    }
                                                }
                                            ) {
                                                Text("Tomar foto")
                                            }

                                            OutlinedButton(
                                                enabled = !procesandoFoto &&
                                                        equipo.id > 0L,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    equipoGaleriaId = equipo.id
                                                    try {
                                                        galleryLauncher.launch(
                                                            arrayOf("image/*")
                                                        )
                                                    } catch (e: Exception) {
                                                        equipoGaleriaId = null
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                "No se pudo abrir la galería."
                                                            )
                                                        }
                                                    }
                                                }
                                            ) {
                                                Text("Galería")
                                            }
                                        }

                                        if (fotoState.subiendo) {
                                            Spacer(Modifier.height(8.dp))
                                            Text("Subiendo foto al servidor…")
                                        }

                                        if (fotosDelEquipo && fotoState.cargando) {
                                            Spacer(Modifier.height(8.dp))
                                            LinearProgressIndicator(
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text("Cargando fotos…")
                                        }

                                        val camara = if (fotosDelEquipo) {
                                            fotoState.fotoCamara
                                        } else null

                                        val galeria = if (fotosDelEquipo) {
                                            fotoState.fotoGaleria
                                        } else null

                                        if (camara != null || galeria != null) {
                                            Spacer(Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (camara != null) {
                                                    FotoEquipoMiniatura(
                                                        bitmap = camara,
                                                        titulo = "Cámara",
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }

                                                if (galeria != null) {
                                                    FotoEquipoMiniatura(
                                                        bitmap = galeria,
                                                        titulo = "Galería",
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }

                                        TextButton(
                                            enabled = fotosDelEquipo &&
                                                    !fotoState.cargando &&
                                                    !procesandoFoto,
                                            onClick = {
                                                fotoViewModel.recargarFotos()
                                            }
                                        ) {
                                            Text("Recargar fotos")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onAgregarEquipo,
                enabled = !procesandoFoto,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar equipo")
            }
        }
    }
}

@Composable
private fun FotoEquipoMiniatura(
    bitmap: Bitmap,
    titulo: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall
        )

        Spacer(Modifier.height(4.dp))

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto de equipo: $titulo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}