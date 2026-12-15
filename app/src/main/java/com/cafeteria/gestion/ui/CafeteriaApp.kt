package com.cafeteria.gestion.ui

import android.net.Uri
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.cafeteria.gestion.R
import com.cafeteria.gestion.sync.SyncStatus
import com.cafeteria.gestion.BuildConfig
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.delay
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.TopAppBarDefaults
import com.cafeteria.gestion.ui.theme.YuriTheme
import com.cafeteria.gestion.ui.theme.resolveDark
import com.cafeteria.gestion.ui.theme.tileBackdrop
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cafeteria.gestion.data.*
import com.cafeteria.gestion.data.local.ProductEntity
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.max

@Composable private fun accentColor() = MaterialTheme.colorScheme.primary
@Composable private fun accentContainerColor() = MaterialTheme.colorScheme.primaryContainer
@Composable private fun successColor() = MaterialTheme.colorScheme.secondary
@Composable private fun warningColor() = MaterialTheme.colorScheme.tertiary

/** Exact CUP aggregation: overflow is surfaced instead of wrapping into a false total. */
private fun sumCupExactly(sales: Iterable<SaleSummary>): Long? = try {
    sales.fold(0L) { total, sale -> Math.addExact(total, sale.totalCUP) }
} catch (_: ArithmeticException) {
    null
}

private fun exactCupLabel(serverTotal: Long?, localTotal: Long?): String =
    (serverTotal ?: localTotal)?.let(::formatCup) ?: "Fuera de rango"

@Composable
fun CafeteriaApp(viewModel: CafeteriaViewModel) {
    val state by viewModel.state.collectAsState()
    val dark = resolveDark(state.appearance)
    YuriTheme(palette = state.palette, dark = dark) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
                else -> MainShell(state, viewModel)
            }
        }
    }
}

@Composable
private fun CustomerAuthScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    var registerMode by remember { mutableStateOf(false) }
    var nameOrUser by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showStationSetup by remember { mutableStateOf(false) }
    var stationCode by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(
            Modifier.fillMaxWidth().height(310.dp)
                .background(Brush.linearGradient(listOf(Color(0xFF0B2A1D), Color(0xFF123F2B), Color(0xFF1E5B3A))))
                .tileBackdrop(Color(0xFFD4A961).copy(alpha = 0.10f))
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Image(
                painter = painterResource(R.drawable.adenium_logo),
                contentDescription = "Adenium Coofe",
                modifier = Modifier.size(172.dp)
            )
            Spacer(Modifier.height(4.dp))
            Spacer(Modifier.height(7.dp))
            Text("Inventario y ventas, también sin internet.", color = Color(0xFFF0D9A8), fontSize = 14.sp)
            Spacer(Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
            ) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        if (registerMode) "Cuenta de cliente" else "Entrar",
                        fontSize = 25.sp, fontWeight = FontWeight.Bold, color = colors.onSurface
                    )
                    Text(
                        if (registerMode) "Regístrate con tu nombre y una contraseña para guardar tus preferencias y consultar la cafetería."
                        else "Usa el usuario y la contraseña que te dio Yuri.",
                        color = colors.onSurfaceVariant, fontSize = 13.sp, lineHeight = 19.sp
                    )
                    OutlinedTextField(
                        value = nameOrUser, onValueChange = { nameOrUser = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (registerMode) "Tu nombre" else "Nombre o usuario") },
                        placeholder = { Text(if (registerMode) "Ej. María Rodríguez" else "Escribe tu nombre o usuario") },
                        singleLine = true, shape = RoundedCornerShape(17.dp)
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Contraseña") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(17.dp)
                    )
                    if (registerMode) {
                        OutlinedTextField(
                            value = confirmPassword, onValueChange = { confirmPassword = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text("Repite la contraseña") }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(17.dp)
                        )
                        Text(
                            "Usa al menos 10 caracteres. Si no tienes internet, tu cuenta quedará guardada en este teléfono y se sincronizará al conectarte.",
                            color = colors.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp
                        )
                    }
                    if (!state.apiConfigured) {
                        InfoPanel(
                            title = "Modo local",
                            message = "El acceso del equipo requiere conexión con el servicio. Las cuentas nuevas de clientes pueden guardarse en este teléfono sin conexión.",
                            type = PanelType.INFO
                        )
                    } else if (!state.online && !registerMode) {
                        InfoPanel(
                            title = "Sin conexión",
                            message = "Podrás entrar con una cuenta de cliente guardada previamente en este teléfono. El acceso del equipo necesita validar sus credenciales con el servidor.",
                            type = PanelType.INFO
                        )
                    }
                    if (!state.error.isNullOrBlank()) InfoPanel("No se pudo continuar", state.error, PanelType.ERROR)
                    if (!state.message.isNullOrBlank()) InfoPanel("Información", state.message, PanelType.SUCCESS)
                    Button(
                        onClick = {
                            if (registerMode) {
                                when {
                                    password.length < 10 -> vm.showError("La contraseña debe tener al menos 10 caracteres.")
                                    password != confirmPassword -> vm.showError("Las contraseñas no coinciden.")
                                    else -> vm.registerCustomer(nameOrUser, password)
                                }
                            } else vm.login(nameOrUser, password)
                        },
                        enabled = !state.busy && nameOrUser.trim().isNotEmpty() && password.isNotEmpty() && (!registerMode || confirmPassword.isNotEmpty()),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp)
                    ) {
                        if (state.busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text(if (registerMode) "Crear cuenta" else "Entrar", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                    TextButton(onClick = {
                        registerMode = !registerMode
                        password = ""
                        confirmPassword = ""
                        vm.clearMessage()
                    }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy) {
                        Text(if (registerMode) "Volver a entrar" else "Soy cliente: crear cuenta", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Estación local de la cafetería", fontWeight = FontWeight.SemiBold)
                    Text("Este modo solo se activa con un código generado por Yuri. No es una cuenta de trabajadora ni permite administrar o vender.", fontSize = 12.sp, color = colors.onSurfaceVariant)
                    TextButton(onClick = { showStationSetup = !showStationSetup }) {
                        Text(if (showStationSetup) "Ocultar configuración" else "Configurar este dispositivo como estación")
                    }
                    if (showStationSetup) {
                        OutlinedTextField(
                            value = stationCode, onValueChange = { stationCode = it.trim() },
                            label = { Text("Código de vinculación de Yuri") },
                            placeholder = { Text("YCST1|...") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = { vm.activateStation(stationCode) },
                            enabled = !state.busy && stationCode.startsWith("YCST1|") && stationCode.length > 40,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Activar estación local") }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Las ventas se guardan en este teléfono aunque no haya conexión.", color = colors.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

private data class NavEntry(val screen: String, val label: String, val icon: ImageVector)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val session = state.session
    if (session == null) { CustomerAuthScreen(state, vm); return }
    if (session.role == Roles.LOCAL_STATION) { StationScreen(state, vm); return }

    val owner = session.role == Roles.OWNER
    val worker = session.role == Roles.WORKER
    val nav = when (session.role) {
        Roles.OWNER -> listOf(
            NavEntry(SCREEN_HOME, "Resumen", Icons.Outlined.Home),
            NavEntry(SCREEN_PRODUCTS, "Inventario", Icons.Outlined.Inventory2),
            NavEntry(SCREEN_REPORTS, "Informes", Icons.Outlined.Assessment),
            NavEntry(SCREEN_SALES, "Ventas", Icons.Outlined.History),
            NavEntry(SCREEN_TEAM, "Equipo", Icons.Outlined.Group)
        )
        Roles.WORKER -> listOf(
            NavEntry(SCREEN_SELL, "Caja", Icons.Outlined.PointOfSale),
            NavEntry(SCREEN_SALES, "Mis ventas", Icons.Outlined.History),
            NavEntry(SCREEN_PRODUCTS, "Productos", Icons.Outlined.Inventory2)
        )
        else -> listOf(
            NavEntry(SCREEN_CUSTOMER_CATALOG, "Catálogo", Icons.Outlined.Storefront),
            NavEntry(SCREEN_ANNOUNCEMENTS, "Avisos", Icons.Outlined.NotificationsActive)
        )
    }

    val syncContext = androidx.compose.ui.platform.LocalContext.current
    var syncError by remember { mutableStateOf<String?>(null) }
    var needsLogin by remember { mutableStateOf(false) }
    var showRelogin by remember { mutableStateOf(false) }
    LaunchedEffect(state.pendingCount, state.message, state.busy) {
        while (true) {
            syncError = SyncStatus.lastError(syncContext)
            needsLogin = SyncStatus.needsLogin(syncContext)
            delay(4000)
        }
    }
    if (showRelogin) ReloginDialog(vm) { showRelogin = false }
    var showQr by remember { mutableStateOf(false) }
    val canTransfer = owner || worker
    if (showQr && canTransfer) QrTransferHub(state, vm, onClose = { showQr = false })
    val snacks = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snacks.showSnackbar(it); vm.clearMessage() } }
    LaunchedEffect(state.error) { state.error?.let { snacks.showSnackbar(it); vm.clearMessage() } }

    val brandEspresso = Color(0xFF281912)
    val brandCopper = Color(0xFFC1815D)
    val warmBackground = Color(0xFFF4EFE8)
    val activeSurface = Color(0xFFFFFCF8)

    Scaffold(
        containerColor = warmBackground,
        topBar = {
            Surface(color = brandEspresso, shadowElevation = 5.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 17.dp, end = 9.dp, top = 11.dp, bottom = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.adenium_logo),
                        contentDescription = "Adenium Coofe",
                        modifier = Modifier.size(43.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(11.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
                        Text("ADENIUM COOfE", color = Color(0xFFFFF8F1), style = MaterialTheme.typography.titleMedium, letterSpacing = 1.35.sp)
                        Text(
                            when (session.role) {
                                Roles.OWNER -> "COMMERCE · ADMINISTRACIÓN"
                                Roles.WORKER -> "COMMERCE · PUNTO DE VENTA"
                                else -> "CAFETERÍA · CATÁLOGO"
                            },
                            color = Color(0xFFCFAF9C),
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.0.sp
                        )
                    }
                    Surface(color = if (state.online) Color(0xFF365744) else Color(0xFF654535), shape = RoundedCornerShape(50)) {
                        Row(
                            Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(if (state.online) Color(0xFFA6D4A9) else Color(0xFFE4B18C)))
                            Text(if (state.online) "EN LÍNEA" else "LOCAL", color = Color(0xFFFFF4E9), style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                        }
                    }
                    if (canTransfer) IconButton(onClick = { showQr = true }) {
                        Icon(Icons.Outlined.QrCode2, "Traspaso por QR", tint = Color(0xFFF3D1BE))
                    }
                    if (owner) IconButton(onClick = { vm.setScreen(SCREEN_ANNOUNCEMENTS) }) {
                        Icon(Icons.Outlined.Campaign, "Avisos", tint = Color(0xFFF3D1BE))
                    }
                    IconButton(onClick = vm::syncNow) {
                        Box {
                            Icon(
                                if (state.online) Icons.Outlined.CloudSync else Icons.Outlined.CloudOff,
                                contentDescription = "Sincronizar",
                                tint = if (state.online) Color(0xFFB8D5B8) else Color(0xFFE3B49E)
                            )
                            if (state.pendingCount > 0) {
                                Badge(Modifier.align(Alignment.TopEnd), containerColor = brandCopper, contentColor = Color.White) {
                                    Text(state.pendingCount.toString())
                                }
                            }
                        }
                    }
                    IconButton(onClick = { vm.setScreen(SCREEN_SETTINGS) }) {
                        Icon(Icons.Outlined.Settings, "Ajustes", tint = Color(0xFFFFF8F1))
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = activeSurface, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), shadowElevation = 12.dp) {
                NavigationBar(containerColor = activeSurface, tonalElevation = 0.dp, modifier = Modifier.padding(horizontal = 3.dp)) {
                    nav.forEach { entry ->
                        NavigationBarItem(
                            selected = state.screen == entry.screen,
                            onClick = { vm.setScreen(entry.screen) },
                            icon = { Icon(entry.icon, contentDescription = entry.label, modifier = Modifier.size(21.dp)) },
                            label = { Text(entry.label, maxLines = 1, fontSize = 10.sp, letterSpacing = 0.1.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color(0xFFEEDDD1),
                                selectedIconColor = Color(0xFF352219),
                                selectedTextColor = Color(0xFF352219),
                                unselectedIconColor = Color(0xFF9B8A7E),
                                unselectedTextColor = Color(0xFF8C7A6F)
                            )
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snacks) }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).background(warmBackground)) {
            val failing = state.pendingCount > 0 && syncError != null
            if (!state.online || state.pendingCount > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (failing) Color(0xFFF5DDD8) else if (state.pendingCount > 0) Color(0xFFF2E3D7) else Color(0xFFE8E5DE)
                    ),
                    border = BorderStroke(1.dp, Color(0xFFDED0C5))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (state.pendingCount > 0) Icons.Outlined.CloudSync else Icons.Outlined.CloudOff,
                            null,
                            tint = if (failing) MaterialTheme.colorScheme.error else Color(0xFF81553F),
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            if (failing) state.pendingCount.toString() + " operaciones pendientes. " + syncError
                            else if (state.pendingCount > 0) state.pendingCount.toString() + " operación(es) guardadas en este teléfono."
                            else "Modo sin conexión activo. Puedes continuar; los cambios se guardan localmente.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF4C362A),
                            modifier = Modifier.weight(1f)
                        )
                        if (failing && needsLogin) {
                            TextButton(onClick = { showRelogin = true }) { Text("Entrar", color = Color(0xFF754834)) }
                        } else if (state.pendingCount > 0 && state.online) {
                            TextButton(onClick = vm::syncNow, enabled = !state.busy) { Text("Reintentar", color = Color(0xFF754834)) }
                        } else if (state.pendingCount > 0 && canTransfer) {
                            TextButton(onClick = { showQr = true }) { Text("Pasar QR", color = Color(0xFF754834)) }
                        }
                    }
                }
            }
            when (state.screen) {
                SCREEN_HOME -> DashboardScreen(state, vm)
                SCREEN_PRODUCTS -> ProductsScreen(state, vm, session.role)
                SCREEN_SELL -> SellScreen(state, vm)
                SCREEN_SALES -> SalesScreen(state, vm)
                SCREEN_REPORTS -> ReportsScreen(state, vm)
                SCREEN_ANNOUNCEMENTS -> AnnouncementsScreen(state, vm)
                SCREEN_TEAM -> TeamScreen(state, vm)
                SCREEN_CUSTOMER_CATALOG -> CustomerCatalogScreen(state, vm)
                SCREEN_SETTINGS -> SettingsScreen(state, vm)
                else -> if (session.role == Roles.CUSTOMER) CustomerCatalogScreen(state, vm) else DashboardScreen(state, vm)
            }
        }
    }
}


@Composable
private fun SettingsScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val session = state.session
    val isCustomer = session?.role == Roles.CUSTOMER
    var transferCode by remember { mutableStateOf("") }
    var showQrSettings by remember { mutableStateOf(false) }
    if (showQrSettings) QrTransferHub(state, vm, onClose = { showQrSettings = false })
    LaunchedEffect(session?.role) {
        if (session?.role == Roles.OWNER) vm.loadStationPairingCode()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) vm.exportTransferPackage(uri, transferCode)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importTransferPackage(uri, transferCode)
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ajustes", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Settings, null, tint = accentColor(), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(session?.displayName.orEmpty(), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(when (session?.role) { Roles.OWNER -> "Administradora"; Roles.WORKER -> "Trabajadora"; else -> "Cliente" }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
                if (isCustomer && session?.accessToken.isNullOrBlank()) {
                    InfoPanel("Perfil guardado en este teléfono", "Tu cuenta se validará y sincronizará con el servidor cuando haya conexión.", PanelType.INFO)
                }
                OutlinedButton(onClick = vm::logout, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Logout, null); Spacer(Modifier.width(8.dp)); Text("Cerrar sesión")
                }
            }
        }

        if (session?.role == Roles.OWNER) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Estación local", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Genera una identidad segura para el dispositivo que permanecerá en la cafetería. Si hay conexión, Yuri la registra en el servidor; sin conexión queda pendiente y se registra al recuperar internet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    OutlinedButton(onClick = vm::createStationPairingCode, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.stationPairingCode == null) "Crear código de estación" else "Crear otra estación")
                    }
                    state.stationPairingCode?.let { code ->
                        SelectionContainer {
                            Text(code, modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)).padding(12.dp), fontSize = 12.sp)
                        }
                        Text("Comparte este código solo con el dispositivo autorizado. La clave permite cifrar y descifrar las entregas de esta cafetería. No la compartas fuera de los dispositivos autorizados.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(onClick = vm::revokeStationPairingCode, modifier = Modifier.fillMaxWidth()) { Text("Revocar esta estación") }
                    }
                    if (state.online && state.localStations.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Dispositivos vinculados", fontWeight = FontWeight.Medium)
                        state.localStations.forEach { station ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(station.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${if (station.status == "ACTIVE") "Activa" else "Revocada"} · última conexión: ${station.lastSeenAt ?: "sin conexión registrada"}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Última recepción: ${station.lastReceivedAt ?: "ninguna"} · operaciones guardadas: ${station.storedOperationCount}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (station.status == "ACTIVE") {
                                    TextButton(onClick = { vm.revokeManagedStation(station.id) }) { Text("Revocar", color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (session?.role == Roles.OWNER || session?.role == Roles.WORKER) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Traspaso por QR", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Sin internet ni archivos: un teléfono muestra los códigos y el otro los escanea. Pasa las ventas de un turno al siguiente, o el inventario de Yuri a las trabajadoras.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Button(onClick = { showQrSettings = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Outlined.QrCode2, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir traspaso por QR", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Transferencia por archivo cifrado", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Los paquetes incluyen ventas pendientes y, desde administración, cambios de productos e inventario. Se cifran antes de guardarlos como archivo. Usa el mismo código en origen y destino.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = transferCode, onValueChange = { transferCode = it },
                        label = { Text("Código de estación / transferencia") },
                        placeholder = { Text("Pega el código YCST1 generado por Yuri") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    OutlinedButton(
                        onClick = { exportLauncher.launch("AdeniumCoofe-${System.currentTimeMillis()}.ycf") },
                        enabled = transferCode.isNotBlank(), modifier = Modifier.fillMaxWidth()
                    ) { Text("Exportar paquete cifrado") }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        enabled = transferCode.isNotBlank(), modifier = Modifier.fillMaxWidth()
                    ) { Text("Importar paquete recibido") }
                    Text("Después puedes compartir el archivo por Bluetooth, Nearby Share, USB o cualquier medio físico disponible. Los datos originales no se borran al exportar.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.DarkMode, null, tint = accentColor())
                    Spacer(Modifier.width(8.dp))
                    Text("Apariencia", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                }
                Text("Elige cómo se muestra la aplicación.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("SYSTEM" to "Sistema", "LIGHT" to "Claro", "DARK" to "Oscuro").forEach { (value, label) ->
                        FilterChip(selected = state.appearance == value, onClick = { vm.setAppearance(value) }, label = { Text(label, fontSize = 12.sp) })
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Palette, null, tint = accentColor())
                    Spacer(Modifier.width(8.dp))
                    Text("Color principal", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                }
                val palettes = listOf(
                    Triple("COFFEE", "Adenium · Espresso", Color(0xFF754834)),
                    Triple("PURPLE", "Violeta", Color(0xFF6250D8)),
                    Triple("GREEN", "Verde", Color(0xFF23815E)),
                    Triple("BLUE", "Azul", Color(0xFF3267B7)),
                    Triple("ORANGE", "Naranja", Color(0xFFC16A2B)),
                    Triple("ROSE", "Rosa", Color(0xFFB54B78))
                )
                palettes.forEach { (value, label, color) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { vm.setPalette(value) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(color))
                        Spacer(Modifier.width(10.dp))
                        Text(label, modifier = Modifier.weight(1f))
                        RadioButton(selected = state.palette == value, onClick = { vm.setPalette(value) })
                    }
                }
            }
        }

        if (session?.role == Roles.OWNER) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Administración", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    OutlinedButton(onClick = { vm.setScreen(SCREEN_TEAM) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Group, null); Spacer(Modifier.width(8.dp)); Text("Gestionar trabajadoras")
                    }
                    OutlinedButton(onClick = { vm.setScreen(SCREEN_ANNOUNCEMENTS) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Campaign, null); Spacer(Modifier.width(8.dp)); Text("Ofertas y avisos")
                    }
                    OutlinedButton(onClick = { vm.retryProductChanges() }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.CloudSync, null); Spacer(Modifier.width(8.dp)); Text("Reintentar cambios del catálogo")
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Conexión y sincronización", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (state.online) Icons.Outlined.CloudSync else Icons.Outlined.CloudOff, null, tint = if (state.online) successColor() else warningColor())
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.online) "Con conexión de red" else "Sin conexión; los datos nuevos se guardan localmente", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Operaciones pendientes: ${state.pendingCount}", fontWeight = FontWeight.Medium)
                val serverHost = runCatching { java.net.URI(BuildConfig.API_BASE_URL.trim()).host }.getOrNull()
                Text("Servidor: ${if (serverHost.isNullOrBlank()) "sin configurar" else serverHost} · versión ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = vm::syncNow, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.CloudSync, null); Spacer(Modifier.width(8.dp)); Text("Sincronizar ahora")
                }
                var showDiagnostics by remember { mutableStateOf(false) }
                if (showDiagnostics) DiagnosticsDialog(vm) { showDiagnostics = false }
                TextButton(onClick = { showDiagnostics = true }, modifier = Modifier.fillMaxWidth()) { Text("Diagnóstico de conexión") }
                if (session?.role == Roles.OWNER || session?.role == Roles.WORKER) {
                    var showReloginSettings by remember { mutableStateOf(false) }
                    if (showReloginSettings) ReloginDialog(vm) { showReloginSettings = false }
                    TextButton(onClick = { showReloginSettings = true }, modifier = Modifier.fillMaxWidth()) { Text("Entrar de nuevo (renovar sesión sin perder datos)") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val stats = state.stationStats
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importTransferPackage(uri, "")
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) vm.exportStationCollection(uri)
    }
    val snacks = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snacks.showSnackbar(it); vm.clearMessage() } }
    LaunchedEffect(state.error) { state.error?.let { snacks.showSnackbar(it); vm.clearMessage() } }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Adenium Coofe · Estación", fontWeight = FontWeight.Bold)
                        Text("Bóveda local · sin acceso administrativo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = { IconButton(onClick = vm::refreshAll) { Icon(Icons.Outlined.Refresh, "Actualizar estado") } }
            )
        },
        snackbarHost = { SnackbarHost(snacks) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            InfoPanel("Estación local activa", "Este dispositivo no vende, no administra productos ni modifica el inventario oficial. Solo recibe paquetes cifrados, los conserva y permite entregarlos a otro dispositivo.", PanelType.INFO)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard("Paquetes", (stats?.receivedBundles ?: 0).toString(), Icons.Outlined.Inventory2, Modifier.weight(1f))
                SummaryCard("Ventas guardadas", (stats?.storedSales ?: 0).toString(), Icons.Outlined.History, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard("Cambios producto", (stats?.storedProductChanges ?: 0).toString(), Icons.Outlined.Edit, Modifier.weight(1f))
                SummaryCard("Movimientos stock", (stats?.storedInventoryChanges ?: 0).toString(), Icons.Outlined.Assessment, Modifier.weight(1f))
            }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Recepción de datos", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Recibe el archivo cifrado que entregue una trabajadora u otro dispositivo. La estación verifica el código y el contenido antes de guardarlo.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { importLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) { Text("Recibir paquete cifrado") }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Entrega acumulada", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Agrupa las operaciones recibidas sin duplicar identificadores. Los paquetes originales permanecen guardados incluso después de exportar.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = { exportLauncher.launch("AdeniumCoofe-estacion-${System.currentTimeMillis()}.ycf") },
                        enabled = (stats?.receivedBundles ?: 0) > 0,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Exportar todo lo acumulado") }
                }
            }
            Text("Última recepción: ${stats?.latestReceipt ?: "Todavía no se ha recibido ningún paquete"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("La estación no envía operaciones directamente al servidor. Lleva el paquete consolidado a Yuri o a un dispositivo OWNER autorizado; los cambios se validarán allí.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = vm::logout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar estación en este dispositivo") }
        }
    }
}


@Composable
private fun DashboardScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val businessZone = remember(state.session?.businessTimeZone) {
        runCatching { ZoneId.of(state.session?.businessTimeZone ?: "America/Havana") }.getOrDefault(ZoneId.of("America/Havana"))
    }
    val today = LocalDate.now(businessZone)
    val salesToday = state.sales.filter { sale ->
        runCatching { OffsetDateTime.parse(sale.soldAt).atZoneSameInstant(businessZone).toLocalDate() == today }.getOrDefault(false)
    }
    val exactProducts = state.products.filter { !it.stockIsApproximate }
    val lowStockProducts = exactProducts.filter { product ->
        !(product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L) &&
            product.stockUnits <= product.minimumStock
    }.sortedBy { it.stockUnits }
    val owner = state.session?.role == Roles.OWNER
    val dashboard = state.dashboard
    val revenue = dashboard?.let { runCatching { Math.addExact(it.cashCup, it.transferCup) }.getOrNull() }
    val averageTicket = dashboard?.let { if (it.saleCount > 0) revenue?.div(it.saleCount) else 0L }
    val periodLabel = when (state.reportPeriod) {
        "WEEK" -> "Esta semana"
        "MONTH" -> "Este mes"
        else -> "Hoy"
    }
    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES")))
        .replaceFirstChar { it.uppercase(Locale("es", "ES")) }
    val productPeak = dashboard?.productSales?.maxOfOrNull { it.totalCup }?.coerceAtLeast(1L) ?: 1L
    val workerPeak = dashboard?.workerSales?.maxOfOrNull { it.totalCup }?.coerceAtLeast(1L) ?: 1L

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 17.dp, vertical = 17.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (owner) "CENTRO DE OPERACIONES" else "TU JORNADA", color = Color(0xFFB36F4E), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.8.sp)
                Text(
                    (if (owner) "Hola, " else "¡Buen turno, ") + (state.session?.displayName?.substringBefore(' ') ?: "bienvenido") + if (owner) "" else "!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF2C1D16)
                )
                Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = Color(0xFF88776C))
            }
            Surface(shape = CircleShape, color = Color(0xFFE9D8CB)) {
                Box(Modifier.size(49.dp), contentAlignment = Alignment.Center) {
                    Text(state.session?.displayName?.firstOrNull()?.uppercase() ?: "A", color = Color(0xFF754834), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (owner) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("DAY" to "Hoy", "WEEK" to "Semana", "MONTH" to "Mes").forEach { (period, label) ->
                    FilterChip(
                        selected = state.reportPeriod == period,
                        enabled = !state.reportLoading,
                        onClick = { vm.refreshReports(period) },
                        label = { Text(label, maxLines = 1) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF3A261C),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFFFFCF8),
                            labelColor = Color(0xFF6F5B4F)
                        )
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = vm::refreshAll, enabled = !state.busy) {
                    Icon(Icons.Outlined.Refresh, "Actualizar", tint = Color(0xFF805039))
                }
            }
            if (state.reportLoading) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(50)),
                    color = Color(0xFFB87856),
                    trackColor = Color(0xFFE7DCD2)
                )
            }
            state.reportError?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0EC)),
                    border = BorderStroke(1.dp, Color(0xFFE9C9C0))
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = Color(0xFF9A3D32))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Estadísticas pendientes", fontWeight = FontWeight.Bold, color = Color(0xFF71362D))
                            Text(message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF79544B))
                        }
                        TextButton(onClick = { vm.refreshReports() }, enabled = !state.reportLoading) {
                            Text("Reintentar", color = Color(0xFF8E4C37))
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1C15)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF2D1C15), Color(0xFF513426), Color(0xFF76503A))))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("INGRESOS CONFIRMADOS", color = Color(0xFFE8C8B5), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.35.sp)
                            Text(periodLabel, color = Color(0xFFFFF8F2), style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
                            Text("ADENIUM / POS", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color(0xFFFFE7D7), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(
                        if (dashboard == null) "—" else revenue?.let(::formatCup) ?: "Fuera de rango",
                        color = Color(0xFFFFFBF7),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        dashboard?.let { it.saleCount.toString() + " ventas confirmadas en " + periodLabel }
                            ?: "Las cifras aparecerán cuando el servidor confirme el período.",
                        color = Color(0xFFDCC8BA),
                        style = MaterialTheme.typography.bodySmall
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TICKET PROMEDIO", color = Color(0xFFD8B9A6), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.8.sp)
                            Text(
                                if (dashboard == null) "—" else averageTicket?.let(::formatCup) ?: "Fuera de rango",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Button(
                            onClick = { vm.setScreen(SCREEN_REPORTS) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8C7B4), contentColor = Color(0xFF352219)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 10.dp)
                        ) {
                            Text("Ver informes", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.Outlined.Assessment, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Text("INDICADORES DEL PERÍODO", color = Color(0xFF9A684D), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumKpiCard("Ventas", dashboard?.saleCount?.toString() ?: "—", "Operaciones confirmadas", Icons.Outlined.PointOfSale, Color(0xFF6C8A70), Modifier.weight(1f))
                PremiumKpiCard("Efectivo", dashboard?.let { formatCup(it.cashCup) } ?: "—", "Cobros en caja", Icons.Outlined.Home, Color(0xFFB77A55), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumKpiCard("Transferencias", dashboard?.let { formatCup(it.transferCup) } ?: "—", "Cobros digitales", Icons.Outlined.CloudSync, Color(0xFF6D8793), Modifier.weight(1f))
                PremiumKpiCard("Por sincronizar", state.pendingCount.toString(), "Guardadas en este equipo", Icons.Outlined.CloudOff, Color(0xFFB17C4C), Modifier.weight(1f))
            }

            if (dashboard != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
                    border = BorderStroke(1.dp, Color(0xFFE8DED5))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("LO QUE MÁS SE VENDE", color = Color(0xFF9A684D), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.1.sp)
                                Text("Productos destacados", style = MaterialTheme.typography.titleLarge, color = Color(0xFF352219))
                            }
                            TextButton(onClick = { vm.setScreen(SCREEN_REPORTS) }) { Text("Detalle", color = Color(0xFF87563B)) }
                        }
                        if (dashboard.productSales.isEmpty()) {
                            EmptyPanel("Sin productos vendidos", "No hay ventas confirmadas durante " + periodLabel + ".")
                        } else {
                            dashboard.productSales.take(4).forEachIndexed { index, item ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF0E3D9)) {
                                            Text((index + 1).toString(), Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = Color(0xFF805039), fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(Modifier.width(9.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(item.productName, color = Color(0xFF352219), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                listOfNotNull(
                                                    item.unitQuantity.takeIf { it > 0 }?.let { it.toString() + " " + item.unitName },
                                                    item.subunitQuantity.takeIf { it > 0 }?.let { it.toString() + " " + (item.subunitName ?: "porciones") }
                                                ).joinToString(" · ").ifBlank { "Unidades no desglosadas" },
                                                color = Color(0xFF8A796D),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        }
                                        Text(formatCup(item.totalCup), color = Color(0xFF805039), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                    }
                                    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Color(0xFFEFE6DF))) {
                                        Box(
                                            Modifier.fillMaxHeight()
                                                .fillMaxWidth((item.totalCup.toFloat() / productPeak).coerceIn(0f, 1f))
                                                .clip(CircleShape)
                                                .background(Color(0xFFB97956))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Equipo en movimiento", style = MaterialTheme.typography.titleLarge, color = Color(0xFF352219))
                        Text("Ventas asignadas · " + periodLabel, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A796D))
                    }
                    TextButton(onClick = { vm.setScreen(SCREEN_TEAM) }) { Text("Gestionar", color = Color(0xFF87563B)) }
                }
                if (dashboard.workerSales.isEmpty()) {
                    EmptyPanel("Sin ventas asignadas", "No hay ventas confirmadas de trabajadoras durante " + periodLabel + ".")
                } else {
                    dashboard.workerSales.take(3).forEachIndexed { index, item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
                            border = BorderStroke(1.dp, Color(0xFFE8DED5))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFEDE0D6)), contentAlignment = Alignment.Center) {
                                        Text((index + 1).toString(), color = Color(0xFF805039), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(item.workerName, color = Color(0xFF352219), fontWeight = FontWeight.SemiBold)
                                        Text(item.saleCount.toString() + " ventas", color = Color(0xFF8A796D), style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(formatCup(item.totalCup), color = Color(0xFF805039), fontWeight = FontWeight.Bold)
                                }
                                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFFEFE6DF))) {
                                    Box(
                                        Modifier.fillMaxHeight()
                                            .fillMaxWidth((item.totalCup.toFloat() / workerPeak).coerceIn(0f, 1f))
                                            .clip(CircleShape)
                                            .background(Color(0xFF779078))
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                EmptyPanel("Estadísticas no disponibles", "No se muestran cifras inventadas ni totales locales como si fueran cifras confirmadas.")
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Inventario que necesita atención", style = MaterialTheme.typography.titleLarge, color = Color(0xFF352219))
                    Text(lowStockProducts.size.toString() + " producto(s) en o por debajo del mínimo local exacto", style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A796D))
                }
                TextButton(onClick = { vm.setScreen(SCREEN_PRODUCTS) }) { Text("Abrir", color = Color(0xFF87563B)) }
            }
            when {
                exactProducts.isEmpty() -> EmptyPanel("Stock no disponible", "Actualiza el inventario para consultar cantidades exactas.")
                lowStockProducts.isEmpty() -> EmptyPanel("Todo en orden", "No hay productos dentro del umbral de stock bajo.")
                else -> lowStockProducts.take(3).forEach { product ->
                    DashboardLowStockMetric(product) { vm.setScreen(SCREEN_PRODUCTS) }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Actividad reciente", style = MaterialTheme.typography.titleLarge, color = Color(0xFF352219), modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.setScreen(SCREEN_SALES) }) { Text("Ver historial", color = Color(0xFF87563B)) }
            }
            if (salesToday.isEmpty()) {
                EmptyPanel("Todavía no hay ventas de hoy", "Las operaciones registradas aparecerán aquí.")
            } else {
                salesToday.take(3).forEach { SaleRow(it, state.session?.businessTimeZone) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Inventario", Icons.Outlined.Inventory2, Modifier.weight(1f)) { vm.setScreen(SCREEN_PRODUCTS) }
                QuickAction("Equipo", Icons.Outlined.Group, Modifier.weight(1f)) { vm.setScreen(SCREEN_TEAM) }
            }
            QuickAction("Crear aviso para clientes", Icons.Outlined.Campaign, Modifier.fillMaxWidth()) { vm.setScreen(SCREEN_ANNOUNCEMENTS) }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1C15))
            ) {
                Column(
                    Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF2D1C15), Color(0xFF583B2C)))).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ADENIUM · PUNTO DE VENTA", color = Color(0xFFE8C8B5), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.25.sp)
                    Text("Todo listo para vender", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Text("Busca productos, añade cantidades y cobra. Si se interrumpe internet, la operación queda guardada localmente.", color = Color(0xFFE4CFC2), style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { vm.setScreen(SCREEN_SELL) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8C7B4), contentColor = Color(0xFF392319)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Icon(Icons.Outlined.PointOfSale, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir caja")
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumKpiCard("Productos", state.products.count { it.active }.toString(), "Activos en catálogo", Icons.Outlined.Inventory2, Color(0xFFB77A55), Modifier.weight(1f))
                PremiumKpiCard("Pendientes", state.pendingCount.toString(), "Por sincronizar", Icons.Outlined.CloudSync, Color(0xFF6C8A70), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PremiumKpiCard(
    title: String,
    value: String,
    detail: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE8DED5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title.uppercase(Locale("es")), color = Color(0xFF88766A), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.65.sp, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(10.dp), color = accent.copy(alpha = 0.13f)) {
                    Box(Modifier.padding(7.dp), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(value, color = Color(0xFF2F2018), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = Color(0xFF928176), style = MaterialTheme.typography.labelSmall, maxLines = 2)
        }
    }
}


@Composable
private fun CommerceMetricTile(title: String, value: String, icon: ImageVector, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(value, style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, style = MaterialTheme.typography.labelMedium, color = Color(0xFF8A766A))
        }
    }
}

@Composable
private fun PaymentMixPanel(cash: Long, transfer: Long) {
    val total = runCatching { Math.addExact(cash, transfer) }.getOrNull()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val width = 12.dp.toPx()
                    drawArc(color = Color(0xFFEDE4DC), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width, cap = StrokeCap.Round))
                    if (total != null && total > 0L) {
                        val cashSweep = 360f * cash.coerceAtLeast(0L).toFloat() / total.toFloat()
                        if (cashSweep > 0f) drawArc(
                            color = Color(0xFF6A8F6D), startAngle = -90f, sweepAngle = (cashSweep - 2f).coerceAtLeast(0f),
                            useCenter = false, style = Stroke(width, cap = StrokeCap.Round)
                        )
                        val transferSweep = 360f - cashSweep
                        if (transferSweep > 0f) drawArc(
                            color = Color(0xFFBA7958), startAngle = -90f + cashSweep + 2f, sweepAngle = (transferSweep - 2f).coerceAtLeast(0f),
                            useCenter = false, style = Stroke(width, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(if (total == null) "—" else if (total == 0L) "0" else "100%", color = Color(0xFF38241B), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("pagos", color = Color(0xFF8A766A), style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("Composición de ingresos", style = MaterialTheme.typography.titleMedium, color = Color(0xFF38241B))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF6A8F6D)))
                    Spacer(Modifier.width(7.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Efectivo", style = MaterialTheme.typography.labelMedium, color = Color(0xFF806E62))
                        Text(formatCup(cash), style = MaterialTheme.typography.titleSmall, color = Color(0xFF38241B))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFBA7958)))
                    Spacer(Modifier.width(7.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Transferencia", style = MaterialTheme.typography.labelMedium, color = Color(0xFF806E62))
                        Text(formatCup(transfer), style = MaterialTheme.typography.titleSmall, color = Color(0xFF38241B))
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardLowStockMetric(product: ProductEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE8D8C9))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFF4E5D9)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.WarningAmber, null, tint = Color(0xFFB56F40))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(product.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF38241B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(product.categoryName, color = Color(0xFF927B6E), style = MaterialTheme.typography.labelSmall)
                Text(stockLabel(product), color = Color(0xFFAD683D), style = MaterialTheme.typography.labelMedium)
            }
            Text("Abrir", color = Color(0xFF86563E), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun DashboardProductMetric(item: ProductSalesSummary, rank: Int = 1) {
    val quantity = buildList {
        if (item.unitQuantity > 0) add(item.unitQuantity.toString() + " " + item.unitName)
        if (item.subunitQuantity > 0) add(item.subunitQuantity.toString() + " " + (item.subunitName ?: "porciones"))
    }.joinToString(" · ").ifBlank { "Sin cantidad" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFEFE0D5)), contentAlignment = Alignment.Center) {
                Text(rank.toString().padStart(2, '0'), color = Color(0xFF84543B), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.productName, fontWeight = FontWeight.SemiBold, color = Color(0xFF38241B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(quantity, color = Color(0xFF927B6E), style = MaterialTheme.typography.labelSmall)
            }
            Text(formatCup(item.totalCup), color = Color(0xFF754834), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun DashboardWorkerMetric(item: WorkerSalesSummary, rank: Int = 1) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFE8D9CE)), contentAlignment = Alignment.Center) {
                Text(item.workerName.firstOrNull()?.uppercase() ?: "·", color = Color(0xFF754834), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.workerName, fontWeight = FontWeight.SemiBold, color = Color(0xFF38241B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.saleCount.toString() + " ventas confirmadas", color = Color(0xFF927B6E), style = MaterialTheme.typography.labelSmall)
            }
            Text(formatCup(item.totalCup), color = Color(0xFF754834), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }
    }
}
@Composable
private fun SummaryCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier, caution: Boolean = false) {
    Card(
        modifier, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(if (caution) MaterialTheme.colorScheme.tertiaryContainer else accentContainerColor()), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (caution) MaterialTheme.colorScheme.onTertiaryContainer else accentColor(), modifier = Modifier.size(20.dp))
            }
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier.heightIn(min = 54.dp), shape = RoundedCornerShape(16.dp)) {
        Icon(icon, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 2)
    }
}


@Composable
private fun ProductsScreen(state: CafeteriaUiState, vm: CafeteriaViewModel, role: String) {
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProductEntity?>(null) }
    var adjusting by remember { mutableStateOf<ProductEntity?>(null) }
    var counting by remember { mutableStateOf<ProductEntity?>(null) }
    var deactivating by remember { mutableStateOf<ProductEntity?>(null) }
    var renamingCategory by remember { mutableStateOf(false) }
    var selectedSale by remember { mutableStateOf<ProductEntity?>(null) }
    var cart by remember { mutableStateOf<List<SaleCartLine>>(emptyList()) }
    var cartEditing by remember { mutableStateOf<ProductEntity?>(null) }
    var cartCheckout by remember { mutableStateOf(false) }
    var returnToCartSummary by remember { mutableStateOf(false) }
    val owner = role == Roles.OWNER
    val activeProducts = state.products.filter { it.active }
    val categories = listOf("Todas") + activeProducts.map { it.categoryName }.filter { it.isNotBlank() }.distinct().sorted()
    val filtered = activeProducts.filter { product ->
        (state.search.isBlank() || product.name.contains(state.search, true) || product.categoryName.contains(state.search, true)) &&
            (state.category == "Todas" || product.categoryName == state.category) &&
            (owner || product.publicVisible || role == Roles.WORKER)
    }.sortedWith(when (state.sortBy) {
        "Precio" -> compareBy<ProductEntity> { it.unitPriceCup ?: it.subunitPriceCup ?: Long.MAX_VALUE }
        "Stock" -> compareBy<ProductEntity> { it.stockUnits }
        "Fecha" -> compareBy<ProductEntity> { it.updatedAt }
        else -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
    }.let { if (state.ascending) it else it.reversed() })
    val cartPreviewMethod = when {
        SaleCartCalculator.paymentAvailable(cart, PaymentMethods.CASH_CUP) -> PaymentMethods.CASH_CUP
        SaleCartCalculator.paymentAvailable(cart, PaymentMethods.TRANSFER_CUP) -> PaymentMethods.TRANSFER_CUP
        else -> null
    }
    val cartPreviewTotal = cartPreviewMethod?.let { runCatching { SaleCartCalculator.total(cart, it) }.getOrNull() }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 15.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (owner) "GESTIÓN DE PRODUCTOS" else "CATÁLOGO DE VENTA", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.7.sp)
                Text(if (owner) "Inventario" else "Punto de venta", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38241B))
                Text("${filtered.size} de ${activeProducts.size} productos activos", color = Color(0xFF8A766A), style = MaterialTheme.typography.bodySmall)
            }
            if (owner) {
                Button(
                    onClick = { showCreate = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF754834), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo")
                }
            } else {
                IconButton(onClick = vm::refreshProducts) { Icon(Icons.Outlined.Refresh, "Actualizar", tint = Color(0xFF754834)) }
            }
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = vm::setSearch,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Color(0xFF9B7059)) },
            label = { Text(if (owner) "Buscar en inventario" else "Buscar producto o categoría") },
            singleLine = true,
            shape = RoundedCornerShape(17.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFFFFCF8),
                focusedContainerColor = Color(0xFFFFFCF8),
                unfocusedBorderColor = Color(0xFFE4D8CE),
                focusedBorderColor = Color(0xFF9B6347)
            )
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = state.category == category,
                    onClick = { vm.setCategory(category) },
                    label = { Text(category, maxLines = 1) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF754834),
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFFFFFCF8),
                        labelColor = Color(0xFF6E594D)
                    )
                )
            }
            if (owner && categories.size > 1) {
                FilterChip(selected = false, onClick = { renamingCategory = true }, label = { Text("Editar categorías") })
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (owner) "Existencias y precios" else "Elige lo que vas a vender", style = MaterialTheme.typography.titleMedium, color = Color(0xFF493025), modifier = Modifier.weight(1f))
            SortSelector(state.sortBy, vm::setSort)
            IconButton(onClick = vm::toggleSortDirection, modifier = Modifier.size(34.dp)) {
                Icon(if (state.ascending) Icons.Outlined.ArrowUpward else Icons.Outlined.ArrowDownward, "Cambiar orden", tint = Color(0xFF754834))
            }
        }

        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyPanel(
                    if (state.products.isEmpty()) "Todavía no hay productos" else "No encontramos ese producto",
                    if (state.products.isEmpty()) "Actualiza el catálogo cuando haya conexión. No se han añadido artículos de demostración."
                    else "Prueba otra categoría o modifica la búsqueda."
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 154.dp),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(11.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                gridItems(filtered, key = { it.id }) { product ->
                    val untrackedSubunitOnly = product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L
                    val hasTrackedStock = product.stockUnits > 0L || (product.saleMode != SaleModes.UNIT && (product.stockSubunits ?: 0L) > 0L)
                    val canSell = !product.stockIsApproximate && (hasTrackedStock || untrackedSubunitOnly)
                    ProductCommerceTile(
                        product = product,
                        owner = owner,
                        sellLabel = if (owner) "Vender" else "Añadir",
                        onOpen = { if (owner) editing = product else if (canSell) cartEditing = product },
                        onEdit = { editing = product },
                        onAdjust = { adjusting = product },
                        onCount = { counting = product },
                        onDeactivate = { deactivating = product },
                        onSell = { if (owner) selectedSale = product else if (canSell) cartEditing = product }
                    )
                }
            }
        }

        if (!owner && cart.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { cartCheckout = true },
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF352119)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.PointOfSale, null, tint = Color(0xFFFFE6D9))
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Carrito · ${cart.size} producto(s)", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            cartPreviewTotal?.let { (if (cartPreviewMethod == PaymentMethods.CASH_CUP) "Efectivo · " else "Transferencia · ") + formatCup(it) } ?: "Revisa los importes",
                            color = Color(0xFFE8CFC0),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Button(
                        onClick = { cartCheckout = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE7C5B0), contentColor = Color(0xFF392319)),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text("Cobrar") }
                }
            }
        }
    }

    if (showCreate) ProductEditorDialog(null, state.busy, onDismiss = { showCreate = false }, onSave = { draft -> vm.saveProduct(draft) { showCreate = false } })
    editing?.let { product -> ProductEditorDialog(product, state.busy, onDismiss = { editing = null }, onSave = { draft -> vm.saveProduct(draft) { editing = null } }) }
    adjusting?.let { product -> InventoryAdjustDialog(product, state.busy, onDismiss = { adjusting = null }, onSave = { units, subunits, reason -> vm.adjustInventory(product.id, units, subunits, reason) { adjusting = null } }) }
    counting?.let { product -> PhysicalCountDialog(product, state.busy, onDismiss = { counting = null }, onSave = { units, subunits, reason -> vm.recordPhysicalCount(product.id, units, subunits, reason) { counting = null } }) }
    if (renamingCategory) CategoryRenameDialog(
        categories = categories.drop(1), busy = state.busy,
        onDismiss = { renamingCategory = false },
        onSave = { old, new -> vm.renameCategory(old, new) { renamingCategory = false } }
    )
    deactivating?.let { product ->
        AlertDialog(
            onDismissRequest = { if (!state.busy) deactivating = null },
            title = { Text("Desactivar producto") },
            text = { Text("¿Desactivar " + product.name + "? No aparecerá en ventas ni en el catálogo público. Las ventas anteriores se conservan y la baja se sincronizará cuando haya internet.") },
            confirmButton = { TextButton(enabled = !state.busy, onClick = { vm.deactivateProduct(product.id) { deactivating = null } }) { Text("Desactivar") } },
            dismissButton = { TextButton(onClick = { deactivating = null }, enabled = !state.busy) { Text("Cancelar") } }
        )
    }
    selectedSale?.let { product -> SellDialog(product, state.busy, onDismiss = { selectedSale = null }, onConfirm = { units, subunits, method -> vm.recordSale(product, units, subunits, method) { selectedSale = null } }) }
    cartEditing?.let { product ->
        val existing = cart.firstOrNull { it.product.id == product.id }
        CartItemDialog(
            product = product,
            existing = existing,
            onDismiss = {
                cartEditing = null
                if (returnToCartSummary) { cartCheckout = true; returnToCartSummary = false }
            },
            onSave = { units, subunits ->
                cart = cart.filterNot { it.product.id == product.id } + SaleCartLine(product, units, subunits)
                cartEditing = null
                if (returnToCartSummary) { cartCheckout = true; returnToCartSummary = false }
            }
        )
    }
    if (cartCheckout && cart.isNotEmpty()) {
        CartCheckoutDialog(
            lines = cart,
            busy = state.busy,
            onDismiss = { cartCheckout = false },
            onEdit = { line ->
                cartCheckout = false
                returnToCartSummary = true
                cartEditing = line.product
            },
            onRemove = { productId ->
                val remaining = cart.filterNot { it.product.id == productId }
                cart = remaining
                if (remaining.isEmpty()) { cartCheckout = false; returnToCartSummary = false }
            },
            onConfirm = { method ->
                vm.recordCartSale(cart, method) {
                    cart = emptyList()
                    cartCheckout = false
                    cartEditing = null
                }
            }
        )
    }
}

@Composable
private fun ProductCommerceTile(
    product: ProductEntity,
    owner: Boolean,
    sellLabel: String,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onAdjust: () -> Unit,
    onCount: () -> Unit,
    onDeactivate: () -> Unit,
    onSell: () -> Unit
) {
    val untrackedPortionOnly = product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L
    val low = !product.stockIsApproximate && !untrackedPortionOnly && product.stockUnits <= product.minimumStock
    val out = !product.stockIsApproximate && !untrackedPortionOnly && product.stockUnits <= 0L &&
        (product.saleMode == SaleModes.UNIT || (product.stockSubunits ?: 0L) <= 0L)
    var menu by remember { mutableStateOf(false) }
    val primaryPrice = product.unitPriceCup ?: product.subunitPriceCup
    val priceUnit = if (product.unitPriceCup != null) product.unitName else (product.subunitName ?: "porción")
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, if (low) Color(0xFFD7A77E) else Color(0xFFE8DED5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box {
                ProductImage(product.imageUrl, Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(17.dp)))
                Surface(
                    Modifier.align(Alignment.TopStart).padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF281912).copy(alpha = 0.9f)
                ) {
                    Text(product.categoryName.uppercase(Locale("es")), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Color(0xFFFFE9DA), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (owner) {
                    Box(Modifier.align(Alignment.TopEnd).padding(2.dp)) {
                        Surface(shape = CircleShape, color = Color(0xFFFFFCF8).copy(alpha = 0.94f)) {
                            IconButton(onClick = { menu = true }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.MoreVert, "Acciones del producto", tint = Color(0xFF3F291E))
                            }
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Editar producto") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.Edit, null) }, onClick = { menu = false; onEdit() })
                            DropdownMenuItem(text = { Text("Ajustar existencias") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.Add, null) }, onClick = { menu = false; onAdjust() })
                            DropdownMenuItem(text = { Text("Conteo físico") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.CheckCircle, null) }, onClick = { menu = false; onCount() })
                            DropdownMenuItem(text = { Text("Desactivar", color = MaterialTheme.colorScheme.error) }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) }, onClick = { menu = false; onDeactivate() })
                        }
                    }
                }
                if (out || low || product.stockIsApproximate) {
                    Surface(
                        Modifier.align(Alignment.BottomStart).padding(8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            out -> Color(0xFF9A3D32)
                            low -> Color(0xFFB8794C)
                            else -> Color(0xFF66554B)
                        }
                    ) {
                        Text(
                            when {
                                out -> "AGOTADO"
                                product.stockIsApproximate -> "STOCK POR ACTUALIZAR"
                                else -> "STOCK BAJO"
                            },
                            Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 3.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(product.name, color = Color(0xFF352219), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("PRECIO", color = Color(0xFF99877B), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.8.sp)
                        Text(if (primaryPrice != null) formatCup(primaryPrice) else "Sin precio", color = Color(0xFF87553B), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (primaryPrice != null) "por " + priceUnit else "Configurar precio", color = Color(0xFF8A796D), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = when {
                            out -> Color(0xFFF8E4E0)
                            low -> Color(0xFFF6E9DE)
                            product.stockIsApproximate -> Color(0xFFEAE5DF)
                            else -> Color(0xFFE8F0E6)
                        }
                    ) {
                        Column(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), horizontalAlignment = Alignment.End) {
                            Text("STOCK", color = Color(0xFF8B7B70), style = MaterialTheme.typography.labelSmall)
                            Text(
                                when {
                                    product.stockIsApproximate -> "Revisar"
                                    untrackedPortionOnly -> "Porciones"
                                    else -> stockLabel(product)
                                },
                                color = when {
                                    out -> Color(0xFF9A3D32)
                                    low -> Color(0xFF9B633D)
                                    product.stockIsApproximate -> Color(0xFF66554B)
                                    else -> Color(0xFF557B59)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onSell,
                enabled = !out && !product.stockIsApproximate,
                modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (owner) Color(0xFF3A261C) else Color(0xFF52705A),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE5DCD5),
                    disabledContentColor = Color(0xFF9C8F86)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Icon(if (owner) Icons.Outlined.Edit else Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (out) "Agotado" else sellLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}


@Composable
private fun SortSelector(value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text(value, fontSize = 12.sp) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Nombre", "Fecha", "Precio", "Stock").forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { onChange(item); expanded = false }) }
        }
    }
}


@Composable
private fun ProductCard(
    product: ProductEntity,
    owner: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onAdjust: () -> Unit,
    onCount: () -> Unit,
    onDeactivate: () -> Unit,
    onSell: () -> Unit,
    sellLabel: String = "Vender"
) {
    val untrackedPortionOnly = product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L
    val low = !product.stockIsApproximate && !untrackedPortionOnly && product.stockUnits <= product.minimumStock
    val out = !product.stockIsApproximate && !untrackedPortionOnly &&
        product.stockUnits <= 0L &&
        (product.saleMode == SaleModes.UNIT || (product.stockSubunits ?: 0L) <= 0L)
    var menu by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (low) warningColor().copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductImage(product.imageUrl, Modifier.size(76.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(product.categoryName, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                if (product.unitPriceCup != null) Text("${formatCup(product.unitPriceCup)} / ${product.unitName}", style = MaterialTheme.typography.titleSmall, color = accentColor())
                else if (product.subunitPriceCup != null) Text("${formatCup(product.subunitPriceCup)} / ${product.subunitName ?: "subunidad"}", style = MaterialTheme.typography.titleSmall, color = accentColor())
                if (product.unitPriceCup != null) product.subunitPriceCup?.let { Text("${formatCup(it)} / ${product.subunitName ?: "subunidad"}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall) }
                product.unitPriceTransfer?.let { Text("${formatCup(it)} por transferencia", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall) }
                product.subunitPriceTransfer?.let { Text("${formatCup(it)} por transferencia · ${product.subunitName ?: "subunidad"}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall) }
                val stockDescription = when {
                    product.stockIsApproximate -> "Disponibilidad pública · actualiza para ver existencias exactas"
                    untrackedPortionOnly -> "Venta por ${product.subunitName ?: "porciones"} · sin conteo de stock"
                    else -> stockLabel(product)
                }
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (out) MaterialTheme.colorScheme.errorContainer else if (low) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        if (out) "Agotado" else if (low && owner) "$stockDescription · bajo" else stockDescription,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (out) MaterialTheme.colorScheme.onErrorContainer else if (low) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (product.subunitsPerUnit == null && product.saleMode == SaleModes.BOTH) Text("Las subunidades no descuentan cajas sin equivalencia definida.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (owner) {
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "Acciones del producto") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Editar") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = accentColor()) }, onClick = { menu = false; onEdit() })
                        DropdownMenuItem(text = { Text("Ajustar inventario") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.Add, null, tint = successColor()) }, onClick = { menu = false; onAdjust() })
                        DropdownMenuItem(text = { Text("Conteo físico") }, enabled = !product.stockIsApproximate, leadingIcon = { Icon(Icons.Outlined.CheckCircle, null, tint = accentColor()) }, onClick = { menu = false; onCount() })
                        DropdownMenuItem(text = { Text("Desactivar", color = MaterialTheme.colorScheme.error) }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) }, onClick = { menu = false; onDeactivate() })
                    }
                }
            } else {
                FilledTonalButton(onClick = onSell, enabled = !product.stockIsApproximate && !out, shape = RoundedCornerShape(14.dp)) { Text(sellLabel) }
            }
        }
    }
}

@Composable
private fun ProductImage(url: String?, modifier: Modifier = Modifier) {
    if (!url.isNullOrBlank()) {
        AsyncImage(model = url, contentDescription = null, modifier = modifier.clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
    } else {
        Box(modifier.clip(RoundedCornerShape(14.dp)).background(accentContainerColor()), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Inventory2, null, tint = accentColor(), modifier = Modifier.size(32.dp))
        }
    }
}

private fun stockLabel(product: ProductEntity): String {
    if (product.stockIsApproximate) return "Inventario exacto no descargado"
    val eq = product.subunitsPerUnit?.takeIf { it > 0 }
    return if (eq != null && product.stockSubunits != null) {
        "Stock: ${product.stockUnits} ${product.unitName} + ${product.stockSubunits} ${product.subunitName ?: "sueltas"}"
    } else "Stock: ${product.stockUnits} ${product.unitName}"
}

@Composable
private fun ProductEditorDialog(product: ProductEntity?, busy: Boolean, onDismiss: () -> Unit, onSave: (ProductDraft) -> Unit) {
    var name by remember { mutableStateOf(product?.name.orEmpty()) }
    var description by remember { mutableStateOf(product?.description.orEmpty()) }
    var category by remember { mutableStateOf(product?.categoryName.orEmpty()) }
    var unitName by remember { mutableStateOf(product?.unitName ?: "unidad") }
    var subunitName by remember { mutableStateOf(product?.subunitName.orEmpty()) }
    var mode by remember { mutableStateOf(product?.saleMode ?: SaleModes.UNIT) }
    var eq by remember { mutableStateOf(product?.subunitsPerUnit?.toString().orEmpty()) }
    var unitCup by remember { mutableStateOf(product?.unitPriceCup?.toString().orEmpty()) }
    var unitTransfer by remember { mutableStateOf(product?.unitPriceTransfer?.toString().orEmpty()) }
    var subCup by remember { mutableStateOf(product?.subunitPriceCup?.toString().orEmpty()) }
    var subTransfer by remember { mutableStateOf(product?.subunitPriceTransfer?.toString().orEmpty()) }
    var units by remember { mutableStateOf(product?.stockUnits?.toString() ?: "0") }
    var subunits by remember { mutableStateOf(product?.stockSubunits?.toString().orEmpty()) }
    var minimum by remember { mutableStateOf(product?.minimumStock?.toString() ?: "0") }
    var visible by remember { mutableStateOf(product?.publicVisible ?: true) }
    var imageUri by remember { mutableStateOf<String?>(null) }
    var validation by remember { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> imageUri = uri?.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Añadir producto" else "Editar producto", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 590.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = "Imagen seleccionada", modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                } else if (!product?.imageUrl.isNullOrBlank()) {
                    AsyncImage(model = product?.imageUrl, contentDescription = "Imagen del producto", modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                }
                OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (imageUri != null || !product?.imageUrl.isNullOrBlank()) "Cambiar fotografía" else "Elegir fotografía") }
                OutlinedTextField(name, { name = it }, label = { Text("Nombre del producto *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Categoría *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Text("Formato de venta", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = mode == SaleModes.UNIT, onClick = { mode = SaleModes.UNIT }, label = { Text("Unidad") })
                    FilterChip(selected = mode == SaleModes.SUBUNIT, onClick = {
                        mode = SaleModes.SUBUNIT
                        if (unitName == "unidad") unitName = "recipiente"
                        if (subunitName.isBlank()) subunitName = "vaso"
                    }, label = { Text("Por porciones") })
                    FilterChip(selected = mode == SaleModes.BOTH, onClick = {
                        mode = SaleModes.BOTH
                        if (unitName == "preparación") unitName = "recipiente"
                        if (subunitName.isBlank()) subunitName = "porción"
                    }, label = { Text("Ambos formatos") })
                }
                if (mode == SaleModes.UNIT) {
                    OutlinedTextField(unitName, { unitName = it }, label = { Text("Unidad de venta") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                } else if (mode == SaleModes.SUBUNIT) {
                    OutlinedTextField(subunitName, { subunitName = it }, label = { Text("¿Qué se vende? (vaso, taza, bola…) *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(eq, { eq = it }, label = { Text("Porciones por recipiente (opcional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    if (eq.isBlank()) Text("Ideal para café o chocolate preparado: registra cada vaso vendido y su importe sin inventar un stock de recipientes.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(unitName, { unitName = it }, label = { Text("Unidad / envase") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(subunitName, { subunitName = it }, label = { Text("Subunidad") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(eq, { eq = it }, label = { Text("Subunidades por unidad (si se conoce)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Text("Precios en CUP", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (mode != SaleModes.SUBUNIT) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(unitCup, { unitCup = it }, label = { Text("Unidad · efectivo *") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(unitTransfer, { unitTransfer = it }, label = { Text("Unidad · transferencia") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                }
                if (mode != SaleModes.UNIT) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(subCup, { subCup = it }, label = { Text("Subunidad · efectivo") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(subTransfer, { subTransfer = it }, label = { Text("Subunidad · transferencia") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                }
                Text(if (product == null) "Existencias iniciales" else "Existencias actuales: ${stockLabel(product)}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (product == null) {
                    if (mode == SaleModes.SUBUNIT && eq.isBlank()) {
                        OutlinedTextField(units, { units = it }, label = { Text("Recipientes disponibles (0 si no se controlan)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Text("Ejemplo: chocolate por vasos puede dejarse en 0. Para helado vendido por bolas puedes indicar los recipientes que hay, aunque no se conozca cuántas bolas rinde cada uno.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    } else if (eq.toIntOrNull()?.let { it > 0 } == true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(units, { units = it }, label = { Text(unitName.ifBlank { "Unidades" }) }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            OutlinedTextField(subunits, { subunits = it }, label = { Text(subunitName.ifBlank { "Subunidades sueltas" }) }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        }
                    } else {
                        OutlinedTextField(units, { units = it }, label = { Text(unitName.ifBlank { "Unidades / recipientes" }) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        if (mode != SaleModes.UNIT) Text("Como no se conoce la equivalencia, las ventas por porciones se registrarán sin descontar recipientes automáticamente.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minimum, { minimum = it }, label = { Text("Avisar con stock ≤") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = visible, onClick = { visible = true })
                            Text("Visible al cliente", fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = !visible, onClick = { visible = false })
                            Text("Oculto", fontSize = 12.sp)
                        }
                    }
                }
                if (product != null) Text("El inventario existente se cambia mediante ‘Ajustar inventario’, para conservar un motivo e historial del movimiento.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                validation?.let { InfoPanel("Revisa los datos", it, PanelType.ERROR) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                val pUnit = unitCup.takeIf { it.isNotBlank() }?.toLongOrNull()
                val pTransfer = unitTransfer.takeIf { it.isNotBlank() }?.toLongOrNull()
                val pSub = subCup.takeIf { it.isNotBlank() }?.toLongOrNull()
                val pSubTransfer = subTransfer.takeIf { it.isNotBlank() }?.toLongOrNull()
                val equivalence = if (mode == SaleModes.UNIT) null else eq.toIntOrNull()?.takeIf { it > 0 }
                val stock = units.toLongOrNull()
                val loose = subunits.toLongOrNull()
                val minStock = minimum.toLongOrNull()
                validation = when {
                    name.isBlank() -> "Escribe el nombre del producto."
                    category.isBlank() -> "Escribe una categoría."
                    unitName.isBlank() -> "Especifica cómo se llama la unidad."
                    mode != SaleModes.SUBUNIT && (pUnit == null || pUnit <= 0) -> "El precio por unidad en efectivo debe ser mayor que cero."
                    mode != SaleModes.SUBUNIT && unitTransfer.isNotBlank() && (pTransfer == null || pTransfer <= 0) -> "El precio por transferencia debe ser mayor que cero o dejarse vacío."
                    mode != SaleModes.UNIT && eq.isNotBlank() && equivalence == null -> "La equivalencia debe ser un número entero mayor que cero, o dejarse vacía si no se conoce."
                    mode != SaleModes.UNIT && subunitName.isBlank() -> "Indica el nombre de la subunidad."
                    mode != SaleModes.UNIT && (pSub == null || pSub <= 0) -> "Configura el precio en efectivo por subunidad."
                    mode != SaleModes.UNIT && subTransfer.isNotBlank() && (pSubTransfer == null || pSubTransfer <= 0) -> "El precio por transferencia de la subunidad no es válido."
                    product == null && (stock == null || stock < 0 || loose == null && subunits.isNotBlank() || (loose ?: 0) < 0) -> "Revisa las existencias iniciales."
                    minStock == null || minStock < 0 -> "El stock mínimo no puede ser negativo."
                    else -> null
                }
                if (validation == null) {
                    onSave(ProductDraft(
                        id = product?.id,
                        name = name,
                        description = description,
                        categoryName = category,
                        unitName = unitName,
                        subunitName = subunitName,
                        saleMode = mode,
                        subunitsPerUnit = equivalence,
                        unitPriceCup = if (mode == SaleModes.SUBUNIT) null else pUnit,
                        unitPriceTransfer = if (mode == SaleModes.SUBUNIT) null else pTransfer,
                        subunitPriceCup = if (mode == SaleModes.UNIT) null else pSub,
                        subunitPriceTransfer = if (mode == SaleModes.UNIT) null else pSubTransfer,
                        stockUnits = stock ?: product?.stockUnits ?: 0,
                        stockSubunits = if (equivalence != null) (loose ?: product?.stockSubunits ?: 0L) else null,
                        minimumStock = minStock!!,
                        publicVisible = visible,
                        imageUri = imageUri
                    ))
                }
            }) { Text(if (busy) "Guardando…" else "Guardar producto") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } }
    )
}

@Composable
private fun InventoryAdjustDialog(product: ProductEntity, busy: Boolean, onDismiss: () -> Unit, onSave: (Long, Long?, String) -> Unit) {
    var units by remember { mutableStateOf("0") }
    var subunits by remember { mutableStateOf("0") }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustar inventario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, fontWeight = FontWeight.SemiBold)
                Text("Existencias actuales: ${stockLabel(product)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                OutlinedTextField(units, { units = it }, label = { Text("Cambio de unidades (+ entra, − sale)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                if (product.subunitsPerUnit != null) OutlinedTextField(subunits, { subunits = it }, label = { Text("Cambio de subunidades") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                OutlinedTextField(reason, { reason = it }, label = { Text("Motivo obligatorio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                val u = units.toLongOrNull()
                val s = if (product.subunitsPerUnit != null) subunits.toLongOrNull() else null
                error = when {
                    u == null -> "El cambio de unidades no es válido."
                    product.subunitsPerUnit != null && s == null -> "El cambio de subunidades no es válido."
                    u == 0L && (s == null || s == 0L) -> "Indica un cambio de inventario."
                    reason.isBlank() -> "Escribe el motivo del ajuste."
                    else -> null
                }
                if (error == null) onSave(u!!, s, reason)
            }) { Text(if (busy) "Guardando…" else "Aplicar ajuste") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CategoryRenameDialog(
    categories: List<String>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var selected by remember(categories) { mutableStateOf(categories.firstOrNull().orEmpty()) }
    var newName by remember(selected) { mutableStateOf(selected) }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Editar categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (selected.isBlank()) "Selecciona una categoría" else selected)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { name ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { selected = name; newName = name; expanded = false; error = null })
                        }
                    }
                }
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it; error = null },
                    label = { Text("Nuevo nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Text("El cambio se aplicará a todos los productos activos de la categoría y quedará guardado offline.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                error = when {
                    selected.isBlank() -> "Selecciona una categoría."
                    newName.trim().isBlank() -> "Escribe el nuevo nombre."
                    newName.trim().equals(selected, true) -> "El nombre no ha cambiado."
                    else -> null
                }
                if (error == null) onSave(selected, newName.trim())
            }) { Text(if (busy) "Guardando…" else "Guardar categoría") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } }
    )
}

@Composable
private fun PhysicalCountDialog(product: ProductEntity, busy: Boolean, onDismiss: () -> Unit, onSave: (Long, Long?, String) -> Unit) {
    var units by remember { mutableStateOf(product.stockUnits.toString()) }
    var subunits by remember { mutableStateOf(product.stockSubunits?.toString().orEmpty()) }
    var reason by remember { mutableStateOf("Inventario físico") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Conteo físico") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, fontWeight = FontWeight.SemiBold)
                Text("Saldo guardado: ${stockLabel(product)}. Introduce lo que encontraste físicamente; el sistema registrará la diferencia como un movimiento auditado.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(units, { units = it }, label = { Text("${product.unitName} contadas") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if (product.subunitsPerUnit != null) OutlinedTextField(subunits, { subunits = it }, label = { Text("${product.subunitName ?: "Subunidades"} contadas") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(reason, { reason = it }, label = { Text("Motivo / referencia") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                val countUnits = units.toLongOrNull()
                val countSubunits = if (product.subunitsPerUnit != null) subunits.toLongOrNull() else null
                error = when {
                    countUnits == null || countUnits < 0L -> "Las unidades contadas deben ser un entero no negativo."
                    product.subunitsPerUnit != null && (countSubunits == null || countSubunits < 0L || countSubunits >= product.subunitsPerUnit.toLong()) -> "Revisa las subunidades contadas y la equivalencia configurada."
                    reason.trim().length < 3 -> "Escribe un motivo o referencia."
                    else -> null
                }
                if (error == null) onSave(countUnits!!, countSubunits, reason.trim())
            }) { Text(if (busy) "Guardando…" else "Guardar conteo") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } }
    )
}

@Composable
private fun SellDialog(product: ProductEntity, busy: Boolean, onDismiss: () -> Unit, onConfirm: (Long, Long, String) -> Unit) {
    var unitCount by remember { mutableStateOf(if (product.saleMode == SaleModes.SUBUNIT) "0" else "1") }
    var subunitCount by remember { mutableStateOf("0") }
    var method by remember { mutableStateOf(PaymentMethods.CASH_CUP) }
    var error by remember { mutableStateOf<String?>(null) }
    val units = unitCount.toLongOrNull() ?: 0L
    val subunits = subunitCount.toLongOrNull() ?: 0L
    val unitPrice = if (method == PaymentMethods.CASH_CUP) product.unitPriceCup ?: 0L else product.unitPriceTransfer ?: 0L
    val subPrice = if (method == PaymentMethods.CASH_CUP) product.subunitPriceCup ?: 0L else product.subunitPriceTransfer ?: 0L
    val total = runCatching {
        Math.addExact(
            Math.multiplyExact(max(0L, units), unitPrice),
            Math.multiplyExact(max(0L, subunits), subPrice)
        )
    }.getOrDefault(-1L)
    val transferAvailable = (units == 0L || (product.unitPriceTransfer ?: 0) > 0) && (subunits == 0L || (product.subunitPriceTransfer ?: 0) > 0)
    LaunchedEffect(transferAvailable, method, units, subunits) {
        if (method == PaymentMethods.TRANSFER_CUP && !transferAvailable) method = PaymentMethods.CASH_CUP
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar venta", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.heightIn(max = 550.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(product.imageUrl, Modifier.size(60.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(product.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L) "Venta por ${product.subunitName ?: "porciones"} · stock no controlado"
                            else stockLabel(product),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (product.saleMode != SaleModes.SUBUNIT) QuantityStepper("${product.unitName} vendidas", unitCount) { unitCount = it }
                if (product.saleMode != SaleModes.UNIT) QuantityStepper("${product.subunitName ?: "Subunidades"} vendidas", subunitCount) { subunitCount = it }
                if (product.subunitsPerUnit == null && product.saleMode == SaleModes.BOTH) InfoPanel("Inventario por porciones", "No se conoce la equivalencia entre el recipiente y las porciones. La venta y su importe se guardarán, pero las porciones no descontarán automáticamente recipientes.", PanelType.INFO)
                if (product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null) InfoPanel("Venta por porciones", "Registra los vasos o tazas servidos. El sistema calcula el importe, pero no inventa una cantidad de recipientes restantes.", PanelType.INFO)
                product.subunitsPerUnit?.takeIf { it > 0 }?.let { equivalence ->
                    if (subunits > 0) {
                        val normalizedUnits = units + subunits / equivalence
                        val normalizedSubunits = subunits % equivalence
                        Text("Para el inventario, esta cantidad equivale a $normalizedUnits ${product.unitName} y $normalizedSubunits ${product.subunitName ?: "subunidades"}.", color = accentColor(), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Text("¿Cómo pagó?", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentChoice("Efectivo", "CUP", method == PaymentMethods.CASH_CUP, true, Modifier.weight(1f)) { method = PaymentMethods.CASH_CUP }
                    PaymentChoice("Transferencia", if (transferAvailable) "CUP" else "sin precio", method == PaymentMethods.TRANSFER_CUP, transferAvailable, Modifier.weight(1f)) { method = PaymentMethods.TRANSFER_CUP }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (total >= 0) formatCup(total) else "—", style = MaterialTheme.typography.headlineMedium, color = accentColor())
                }
                error?.let { InfoPanel("No se puede confirmar", it, PanelType.ERROR) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                error = when {
                    (unitCount.toLongOrNull() == null || subunitCount.toLongOrNull() == null) -> "Introduce cantidades numéricas válidas."
                    units < 0 || subunits < 0 || units + subunits <= 0 -> "La cantidad debe ser mayor que cero."
                    method == PaymentMethods.TRANSFER_CUP && !transferAvailable -> "Elige efectivo o configura precio por transferencia para todos los formatos vendidos."
                    total <= 0 -> "El total debe ser mayor que cero."
                    else -> null
                }
                if (error == null) onConfirm(units, subunits, method)
            }, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(if (busy) "Guardando…" else "Confirmar venta", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } }
    )
}

@Composable
private fun DiagnosticsDialog(vm: CafeteriaViewModel, onDismiss: () -> Unit) {
    var lines by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(Unit) { lines = runCatching { vm.runDiagnostics() }.getOrElse { listOf("No se pudo ejecutar el diagnóstico: ${it.message}") } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Diagnóstico de conexión", style = MaterialTheme.typography.titleLarge) },
        text = {
            val current = lines
            if (current == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Probando el servidor… puede tardar hasta un minuto si estaba dormido.", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                SelectionContainer {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        current.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
private fun ReloginDialog(vm: CafeteriaViewModel, onDismiss: () -> Unit) {
    var identifier by remember { mutableStateOf(vm.lastLoginIdentifier()) }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var working by remember { mutableStateOf(false) }
    var adoptNeeded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!working) onDismiss() },
        title = { Text("Entrar de nuevo", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Escribe otra vez tu usuario y contraseña. Las ventas y cambios guardados en este teléfono se conservan y se envían al terminar.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(identifier, { identifier = it }, label = { Text("Usuario") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    password, { password = it }, label = { Text("Contraseña") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !working && identifier.isNotBlank() && password.isNotBlank(),
                onClick = {
                    working = true
                    error = null
                    vm.reauthenticate(identifier, password, adoptNeeded) { result ->
                        working = false
                        result.onSuccess { onDismiss() }
                        result.onFailure {
                            adoptNeeded = it is com.cafeteria.gestion.data.CafeRepository.AccountChangedException
                            error = it.message ?: "No se pudo entrar."
                        }
                    }
                }
            ) { Text(if (working) "Entrando…" else if (adoptNeeded) "Mover mis cambios y entrar" else "Entrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !working) { Text("Cancelar") } }
    )
}

@Composable
private fun QuantityStepper(label: String, value: String, onChange: (String) -> Unit) {
    val n = value.toLongOrNull() ?: 0L
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton(onClick = { onChange(max(0L, n - 1).toString()) }, modifier = Modifier.size(52.dp), contentPadding = PaddingValues(0.dp), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.Remove, "Quitar uno")
            }
            OutlinedTextField(
                value, { v -> onChange(v.filter { it.isDigit() }.take(6)) },
                modifier = Modifier.weight(1f), singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            FilledTonalButton(onClick = { onChange((n + 1).toString()) }, modifier = Modifier.size(52.dp), contentPadding = PaddingValues(0.dp), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.Add, "Añadir uno")
            }
        }
    }
}

@Composable
private fun PaymentChoice(title: String, subtitle: String, selected: Boolean, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val borderColor = if (selected) accentColor() else MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(bg).border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick).padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CartItemDialog(
    product: ProductEntity,
    existing: SaleCartLine?,
    onDismiss: () -> Unit,
    onSave: (Long, Long) -> Unit
) {
    var unitText by remember(product.id) {
        mutableStateOf(existing?.unitQuantity?.toString() ?: if (product.saleMode == SaleModes.SUBUNIT) "0" else "1")
    }
    var subunitText by remember(product.id) {
        mutableStateOf(existing?.subunitQuantity?.toString() ?: if (product.saleMode == SaleModes.SUBUNIT) "1" else "0")
    }
    var error by remember(product.id) { mutableStateOf<String?>(null) }
    val units = unitText.toLongOrNull() ?: 0L
    val subunits = subunitText.toLongOrNull() ?: 0L
    val draftLine = SaleCartLine(product, units, subunits)
    val cashAvailable = SaleCartCalculator.paymentAvailable(listOf(draftLine), PaymentMethods.CASH_CUP)
    val transferAvailable = SaleCartCalculator.paymentAvailable(listOf(draftLine), PaymentMethods.TRANSFER_CUP)
    val previewMethod = when {
        cashAvailable -> PaymentMethods.CASH_CUP
        transferAvailable -> PaymentMethods.TRANSFER_CUP
        else -> null
    }
    val total = previewMethod?.let { method ->
        runCatching { SaleCartCalculator.lineTotal(product, units, subunits, method) }.getOrNull()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Añadir al carrito" else "Editar artículo", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                Modifier.heightIn(max = 540.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(product.imageUrl, Modifier.size(62.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(product.name, fontWeight = FontWeight.SemiBold)
                        Text(stockLabel(product), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (product.saleMode != SaleModes.SUBUNIT) {
                    QuantityStepper(product.unitName + " completas", unitText) { unitText = it }
                }
                if (product.saleMode != SaleModes.UNIT) {
                    QuantityStepper((product.subunitName ?: "Subunidades") + " sueltas", subunitText) { subunitText = it }
                }
                if (product.subunitsPerUnit == null && product.saleMode == SaleModes.BOTH) {
                    InfoPanel(
                        "Equivalencia no configurada",
                        "Las subunidades se cobrarán y aparecerán en la venta, pero no descontarán recipientes completos.",
                        PanelType.INFO
                    )
                }
                product.subunitsPerUnit?.takeIf { it > 0 }?.let { equivalence ->
                    if (subunits > 0) {
                        val normalizedUnits = units + subunits / equivalence
                        val normalizedSubunits = subunits % equivalence
                        Text(
                            "Inventario: " + normalizedUnits + " " + product.unitName + " + " +
                                normalizedSubunits + " " + (product.subunitName ?: "subunidades"),
                            color = accentColor(),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (previewMethod == PaymentMethods.CASH_CUP) "Subtotal · efectivo" else if (previewMethod == PaymentMethods.TRANSFER_CUP) "Subtotal · transferencia" else "Subtotal")
                    Text(total?.let(::formatCup) ?: "Sin precio disponible", color = accentColor(), fontWeight = FontWeight.Bold)
                }
                error?.let { InfoPanel("Revisa las cantidades", it, PanelType.ERROR) }
            }
        },
        confirmButton = {
            Button(
                enabled = true,
                onClick = {
                    error = when {
                        unitText.toLongOrNull() == null || subunitText.toLongOrNull() == null -> "Introduce cantidades numéricas válidas."
                        units < 0L || subunits < 0L || units + subunits <= 0L -> "La cantidad debe ser mayor que cero."
                        total == null || total <= 0L -> "No hay un precio válido configurado para las cantidades seleccionadas."
                        else -> null
                    }
                    if (error == null) onSave(units, subunits)
                },
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (existing == null) "Añadir artículo" else "Guardar cambios") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CartCheckoutDialog(
    lines: List<SaleCartLine>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onEdit: (SaleCartLine) -> Unit,
    onRemove: (String) -> Unit,
    onConfirm: (String) -> Unit
) {
    var method by remember(lines) {
        mutableStateOf(
            if (SaleCartCalculator.paymentAvailable(lines, PaymentMethods.CASH_CUP)) PaymentMethods.CASH_CUP
            else PaymentMethods.TRANSFER_CUP
        )
    }
    val cashAvailable = SaleCartCalculator.paymentAvailable(lines, PaymentMethods.CASH_CUP)
    val transferAvailable = SaleCartCalculator.paymentAvailable(lines, PaymentMethods.TRANSFER_CUP)
    val total = runCatching { SaleCartCalculator.total(lines, method) }.getOrNull()
    val itemCount = lines.sumOf { it.unitQuantity + it.subunitQuantity }

    LaunchedEffect(lines, method, cashAvailable, transferAvailable) {
        if (!SaleCartCalculator.paymentAvailable(lines, method)) {
            method = if (cashAvailable) PaymentMethods.CASH_CUP else PaymentMethods.TRANSFER_CUP
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Confirmar carrito", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(lines.size.toString() + " productos diferentes · " + itemCount + " unidades/porciones", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                lines.forEach { line ->
                    val lineTotal = runCatching {
                        SaleCartCalculator.lineTotal(line.product, line.unitQuantity, line.subunitQuantity, method)
                    }.getOrNull()
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(line.product.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    buildList {
                                        if (line.unitQuantity > 0L) add(line.unitQuantity.toString() + " " + line.product.unitName)
                                        if (line.subunitQuantity > 0L) add(line.subunitQuantity.toString() + " " + (line.product.subunitName ?: "subunidades"))
                                    }.joinToString(" + "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(lineTotal?.let(::formatCup) ?: "Precio no disponible", style = MaterialTheme.typography.labelMedium, color = accentColor())
                            }
                            TextButton(enabled = !busy, onClick = { onEdit(line) }) { Text("Editar") }
                            IconButton(enabled = !busy, onClick = { onRemove(line.product.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, "Quitar producto", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Método de pago", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentChoice(
                        "Efectivo",
                        if (cashAvailable) "CUP" else "No disponible",
                        method == PaymentMethods.CASH_CUP,
                        cashAvailable,
                        Modifier.weight(1f)
                    ) {
                        method = PaymentMethods.CASH_CUP
                    }
                    PaymentChoice("Transferencia", if (transferAvailable) "CUP" else "No disponible", method == PaymentMethods.TRANSFER_CUP, transferAvailable, Modifier.weight(1f)) {
                        method = PaymentMethods.TRANSFER_CUP
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total de la venta", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(total?.let(::formatCup) ?: "—", style = MaterialTheme.typography.headlineMedium, color = accentColor())
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy && lines.isNotEmpty() && total != null && total > 0L,
                onClick = { onConfirm(method) },
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (busy) "Guardando…" else "Confirmar venta") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Volver") } }
    )
}

@Composable
private fun SellScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    ProductsScreen(state, vm, Roles.WORKER)
}


@Composable
private fun SalesScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    var search by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("ALL") }
    var payment by remember { mutableStateOf("ALL") }
    var workerId by remember { mutableStateOf("ALL") }
    val businessZone = remember(state.session?.businessTimeZone) {
        runCatching { ZoneId.of(state.session?.businessTimeZone ?: "America/Havana") }.getOrDefault(ZoneId.of("America/Havana"))
    }
    val today = LocalDate.now(businessZone)
    val periodStart = when (period) {
        "DAY" -> today
        "WEEK" -> today.with(java.time.DayOfWeek.MONDAY)
        "MONTH" -> today.withDayOfMonth(1)
        else -> null
    }
    val periodEnd = when (period) {
        "DAY" -> periodStart?.plusDays(1)
        "WEEK" -> periodStart?.plusWeeks(1)
        "MONTH" -> periodStart?.plusMonths(1)
        else -> null
    }
    val filteredSales = state.sales.filter { sale ->
        val query = search.trim()
        val matchesSearch = query.isBlank() || sale.summary.contains(query, ignoreCase = true)
        val matchesPayment = when (payment) {
            PaymentMethods.CASH_CUP -> sale.paymentMethod == PaymentMethods.CASH_CUP
            PaymentMethods.TRANSFER_CUP -> sale.paymentMethod == PaymentMethods.TRANSFER_CUP
            else -> true
        }
        val matchesWorker = workerId == "ALL" || sale.workerId == workerId
        val matchesPeriod = if (periodStart == null || periodEnd == null) true else runCatching {
            val saleDate = OffsetDateTime.parse(sale.soldAt).atZoneSameInstant(businessZone).toLocalDate()
            !saleDate.isBefore(periodStart) && saleDate.isBefore(periodEnd)
        }.getOrDefault(false)
        matchesSearch && matchesPayment && matchesPeriod && matchesWorker
    }
    val filteredTotal = sumCupExactly(filteredSales)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 15.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("MOVIMIENTOS DEL NEGOCIO", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.6.sp)
                Text(if (state.session?.role == Roles.WORKER) "Mis ventas" else "Historial", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38241B))
                Text("Cada cobro, su importe y estado de sincronización", color = Color(0xFF8A766A), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = vm::refreshSales) { Icon(Icons.Outlined.Refresh, "Actualizar historial", tint = Color(0xFF754834)) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
            border = BorderStroke(1.dp, Color(0xFFE7DCD2))
        ) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Color(0xFF9B7059)) },
                    label = { Text("Buscar producto o detalle") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Text("PERÍODO", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "Todo", "DAY" to "Hoy", "WEEK" to "Semana", "MONTH" to "Mes").forEach { (value, label) ->
                        FilterChip(
                            selected = period == value,
                            onClick = { period = value },
                            label = { Text(label) },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF754834), selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF7F0EA), labelColor = Color(0xFF6E594D)
                            )
                        )
                    }
                }
                if (state.session?.role == Roles.OWNER && state.team.isNotEmpty()) {
                    Text("TRABAJADORA", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = workerId == "ALL",
                            onClick = { workerId = "ALL" },
                            label = { Text("Todas") }
                        )
                        state.team.forEach { member ->
                            FilterChip(
                                selected = workerId == member.id,
                                onClick = { workerId = member.id },
                                label = { Text(member.displayName, maxLines = 1) }
                            )
                        }
                    }
                }
                Text("MÉTODO DE PAGO", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = payment == "ALL", onClick = { payment = "ALL" }, label = { Text("Todos") })
                    FilterChip(selected = payment == PaymentMethods.CASH_CUP, onClick = { payment = PaymentMethods.CASH_CUP }, label = { Text("Efectivo") })
                    FilterChip(selected = payment == PaymentMethods.TRANSFER_CUP, onClick = { payment = PaymentMethods.TRANSFER_CUP }, label = { Text("Transferencia") })
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(0xFF352119)).padding(horizontal = 15.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${filteredSales.size} operaciones en el historial local", color = Color(0xFFE7C5B1), style = MaterialTheme.typography.labelSmall)
                Text(filteredTotal?.let(::formatCup) ?: "Importe fuera de rango", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (state.online) "CONEXIÓN ACTIVA" else "MODO SIN CONEXIÓN", color = if (state.online) Color(0xFFB8D5B8) else Color(0xFFE7C5B1), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.6.sp)
                Text("${state.pendingCount} pendientes", color = Color(0xFFE4CFC2), style = MaterialTheme.typography.labelSmall)
            }
        }

        when {
            state.sales.isEmpty() -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyPanel("Todavía no hay ventas", "Las operaciones aparecerán aquí una vez registradas.")
                }
            }
            filteredSales.isEmpty() -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyPanel("No hay operaciones con estos filtros", "Cambia la trabajadora, el período, el método de pago o la búsqueda.")
                }
            }
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(filteredSales, key = { it.id }) { sale ->
                    SaleRow(
                        sale,
                        state.session?.businessTimeZone,
                        if (sale.workerId == state.session?.userId) ({ vm.retrySale(sale.id) }) else null
                    )
                }
            }
        }
    }
}


@Composable
private fun SaleRow(sale: SaleSummary, timeZoneId: String? = null, onRetry: (() -> Unit)? = null) {
    val statusColor = when (sale.status) {
        "SYNCED" -> Color(0xFF638066)
        "NEEDS_REVIEW" -> Color(0xFF9A3D32)
        else -> Color(0xFFB8794C)
    }
    val statusText = when (sale.status) {
        "SYNCED" -> "ENVIADA"
        "NEEDS_REVIEW" -> "REVISAR"
        else -> "GUARDADA"
    }
    val transfer = sale.paymentMethod == PaymentMethods.TRANSFER_CUP
    Card(
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(if (transfer) Color(0xFFE5E8DA) else Color(0xFFF1E0D4)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (transfer) Icons.Outlined.CloudSync else Icons.Outlined.PointOfSale, null, tint = if (transfer) Color(0xFF648068) else Color(0xFF9A6345))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(sale.workerName, style = MaterialTheme.typography.labelMedium, color = Color(0xFF8A766A))
                    Text(formatDateTime(sale.soldAt, timeZoneId), style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A8A80))
                }
                Text(formatCup(sale.totalCUP), style = MaterialTheme.typography.titleMedium, color = Color(0xFF754834), fontWeight = FontWeight.Bold)
            }
            Text(sale.summary, style = MaterialTheme.typography.titleSmall, color = Color(0xFF38241B), maxLines = 3, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(7.dp), color = if (transfer) Color(0xFFE6ECDD) else Color(0xFFF2E1D6)) {
                        Text(
                            if (transfer) "TRANSFERENCIA" else "EFECTIVO CUP",
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = if (transfer) Color(0xFF4E6B50) else Color(0xFF89583F),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Surface(shape = RoundedCornerShape(7.dp), color = statusColor.copy(alpha = 0.12f)) {
                        Text(statusText, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = statusColor, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (sale.status == "NEEDS_REVIEW" && onRetry != null) {
                    TextButton(onClick = onRetry) { Text("Reintentar", color = Color(0xFF9A3D32)) }
                }
            }
            sale.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, maxLines = 3, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun ReportsScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val businessZone = remember(state.session?.businessTimeZone) {
        runCatching { ZoneId.of(state.session?.businessTimeZone ?: "America/Havana") }.getOrDefault(ZoneId.of("America/Havana"))
    }
    val today = LocalDate.now(businessZone)
    val periodStart = when (state.reportPeriod) {
        "WEEK" -> today.with(java.time.DayOfWeek.MONDAY)
        "MONTH" -> today.withDayOfMonth(1)
        else -> today
    }
    val periodEnd = when (state.reportPeriod) {
        "WEEK" -> periodStart.plusWeeks(1)
        "MONTH" -> periodStart.plusMonths(1)
        else -> periodStart.plusDays(1)
    }
    val periodLabel = when (state.reportPeriod) {
        "WEEK" -> "Semana del ${periodStart.format(DateTimeFormatter.ofPattern("dd/MM"))} al ${periodEnd.minusDays(1).format(DateTimeFormatter.ofPattern("dd/MM"))}"
        "MONTH" -> periodStart.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es"))).replaceFirstChar { it.uppercase(Locale("es")) }
        else -> "Hoy · ${today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}"
    }
    val salesInPeriod = state.sales.filter { sale ->
        runCatching {
            val date = OffsetDateTime.parse(sale.soldAt).atZoneSameInstant(businessZone).toLocalDate()
            !date.isBefore(periodStart) && date.isBefore(periodEnd)
        }.getOrDefault(false)
    }
    val dashboard = state.dashboard
    val totalRevenue = dashboard?.let { runCatching { Math.addExact(it.cashCup, it.transferCup) }.getOrNull() }
    val averageTicket = dashboard?.let { if (it.saleCount > 0) totalRevenue?.div(it.saleCount) else 0L }
    val confirmedProducts = dashboard?.productSales.orEmpty()
    val workers = dashboard?.workerSales.orEmpty()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("CONTROL DE RESULTADOS", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.6.sp)
                Text("Informes", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38241B))
                Text(periodLabel, color = Color(0xFF8A766A), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(enabled = !state.reportLoading, onClick = { vm.refreshReports() }) {
                Icon(Icons.Outlined.Refresh, "Actualizar estadísticas", tint = Color(0xFF754834))
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = state.reportPeriod == "DAY", enabled = !state.reportLoading, onClick = { vm.refreshReports("DAY") }, label = { Text("Hoy") })
            FilterChip(selected = state.reportPeriod == "WEEK", enabled = !state.reportLoading, onClick = { vm.refreshReports("WEEK") }, label = { Text("Semana") })
            FilterChip(selected = state.reportPeriod == "MONTH", enabled = !state.reportLoading, onClick = { vm.refreshReports("MONTH") }, label = { Text("Mes") })
        }
        if (state.reportLoading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Color(0xFF9B6347))
        state.reportError?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7E4DF)),
                border = BorderStroke(1.dp, Color(0xFFE8C5BC))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No se pudieron cargar las estadísticas", fontWeight = FontWeight.Bold, color = Color(0xFF8E3429))
                    Text(message, color = Color(0xFF754A40), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { vm.refreshReports() }) { Text("Reintentar", color = Color(0xFF8E3429)) }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF352119))
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("VENTAS CONFIRMADAS", color = Color(0xFFE7C5B1), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.4.sp)
                Text(if (dashboard == null) "—" else totalRevenue?.let(::formatCup) ?: "Fuera de rango", color = Color.White, style = MaterialTheme.typography.displaySmall)
                Text(dashboard?.let { "${it.saleCount} operaciones · ticket medio ${averageTicket?.let(::formatCup) ?: "Fuera de rango"}" } ?: "Esperando confirmación del servidor.", color = Color(0xFFE4CFC2), style = MaterialTheme.typography.bodySmall)
            }
        }

        if (dashboard != null) {
            PaymentMixPanel(dashboard.cashCup, dashboard.transferCup)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CommerceMetricTile("Ventas", dashboard.saleCount.toString(), Icons.Outlined.History, Color(0xFFAC7955), Modifier.weight(1f))
                CommerceMetricTile("Stock por reponer", dashboard.lowStockCount.toString(), Icons.Outlined.WarningAmber, Color(0xFFB17C4C), Modifier.weight(1f))
            }
        } else {
            EmptyPanel("Estadísticas no disponibles", "No se sustituyen los datos del servidor con cálculos locales no confirmados.")
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Productos vendidos", style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B))
                Text("Unidades y porciones de operaciones aceptadas", color = Color(0xFF8A766A), style = MaterialTheme.typography.bodySmall)
            }
        }
        when {
            dashboard == null -> EmptyPanel("Datos no disponibles", "El servidor no ha confirmado el detalle de productos.")
            confirmedProducts.isEmpty() -> EmptyPanel("Sin productos vendidos", "No se registraron ventas confirmadas en este período.")
            else -> confirmedProducts.forEach { ProductSalesReportCard(it) }
        }

        if (state.pendingProductSales.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF2E4D7)),
                border = BorderStroke(1.dp, Color(0xFFE2CFBF))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CloudOff, null, tint = Color(0xFF98623F))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Pendientes o por revisar", fontWeight = FontWeight.Bold, color = Color(0xFF493025))
                            Text("Todavía no están confirmadas por el servidor.", fontSize = 11.sp, color = Color(0xFF806E62))
                        }
                    }
                    state.pendingProductSales.forEach { PendingProductSalesCard(it) }
                }
            }
        }

        if (workers.isNotEmpty()) {
            Text("Ventas por trabajadora", style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B))
            workers.forEach { WorkerSalesReportCard(it) }
        }

        Text("Valor potencial de existencias", style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CommerceMetricTile("En efectivo", dashboard?.totalInventoryValueCash?.let(::formatCup) ?: "Sin dato", Icons.Outlined.Inventory2, Color(0xFFAC7955), Modifier.weight(1f))
            CommerceMetricTile("Por transferencia", dashboard?.totalInventoryValueTransfer?.let(::formatCup) ?: "Sin dato", Icons.Outlined.CloudSync, Color(0xFF6A8F6D), Modifier.weight(1f))
        }
        InfoPanel(
            "Cómo se calcula",
            "Las cantidades vendidas se calculan desde cada artículo de las ventas, no desde el stock disponible. Las operaciones pendientes se muestran aparte para evitar duplicar o dar por confirmados datos que aún no llegaron al servidor.",
            PanelType.INFO
        )
        Text(if (dashboard == null) "Detalle local · no sustituye estadísticas" else "Operaciones locales del período", style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B))
        if (salesInPeriod.isEmpty()) {
            EmptyPanel("Sin operaciones locales", "El detalle de ventas disponibles en este teléfono aparecerá aquí.")
        } else {
            salesInPeriod.forEach { SaleRow(it, state.session?.businessTimeZone) }
        }
    }
}

@Composable
private fun ProductSalesReportCard(item: ProductSalesSummary) {
    val quantity = buildList {
        if (item.unitQuantity > 0) add("${item.unitQuantity} ${item.unitName}")
        if (item.subunitQuantity > 0) add("${item.subunitQuantity} ${item.subunitName ?: "porciones"}")
    }.joinToString(" · ").ifBlank { "Sin cantidad" }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(quantity, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Text(formatCup(item.totalCup), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Efectivo", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Text(formatCup(item.cashCup), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Transferencia", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Text(formatCup(item.transferCup), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun PendingProductSalesCard(item: PendingProductSalesSummary) {
    val quantity = buildList {
        if (item.unitQuantity > 0) add("${item.unitQuantity} ${item.unitName}")
        if (item.subunitQuantity > 0) add("${item.subunitQuantity} ${item.subunitName ?: "porciones"}")
    }.joinToString(" · ").ifBlank { "Sin cantidad" }
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f), RoundedCornerShape(14.dp)).padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(item.productName, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(quantity, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
        Text("Efectivo ${formatCup(item.cashCup)}  ·  Transferencia ${formatCup(item.transferCup)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WorkerSalesReportCard(item: WorkerSalesSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.workerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(formatCup(item.totalCup), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text("${item.saleCount} operaciones registradas", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Efectivo: ${formatCup(item.cashCup)}", fontSize = 12.sp)
                Text("Transferencia: ${formatCup(item.transferCup)}", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun AnnouncementsScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    val owner = state.session?.role == Roles.OWNER
    var showCreate by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (owner) "Avisos y ofertas" else "Avisos de la cafetería", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(if (owner) "Publica novedades ahora o programa su hora." else "Novedades y ofertas publicadas por la cafetería.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            IconButton(onClick = vm::refreshAnnouncements) { Icon(Icons.Outlined.Refresh, "Actualizar avisos") }
        }
        if (owner) Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(8.dp)); Text("Crear aviso u oferta") }
        if (state.announcements.isEmpty()) EmptyPanel("No hay avisos para mostrar", "Los anuncios publicados o programados aparecerán aquí cuando el servicio esté conectado.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(state.announcements, key = { it.id }) { announcement ->
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(announcement.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(announcement.message, fontSize = 14.sp)
                        Text("Publicación: ${formatDateTime(announcement.publishAt, state.session?.businessTimeZone)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        announcement.expiresAt?.let { Text("Vence: ${formatDateTime(it, state.session?.businessTimeZone)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        if (owner && announcement.status != "CANCELLED") TextButton(onClick = { vm.cancelAnnouncement(announcement.id) }, modifier = Modifier.align(Alignment.End)) { Icon(Icons.Outlined.DeleteOutline, null); Spacer(Modifier.width(4.dp)); Text("Cancelar aviso") }
                    }
                }
            }
        }
    }
    if (showCreate) AnnouncementEditorDialog(
        busy = state.busy,
        businessTimeZone = state.session?.businessTimeZone ?: "America/Havana",
        onDismiss = { showCreate = false },
        onPublish = { title, message, publish, expiry -> vm.publishAnnouncement(title, message, publish, expiry) { showCreate = false } }
    )
}

@Composable
private fun AnnouncementEditorDialog(busy: Boolean, businessTimeZone: String, onDismiss: () -> Unit, onPublish: (String, String, String, String?) -> Unit) {
    val announcementZone = remember(businessTimeZone) {
        runCatching { ZoneId.of(businessTimeZone) }.getOrDefault(ZoneId.of("America/Havana"))
    }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var publishAt by remember(announcementZone) { mutableStateOf(OffsetDateTime.now(announcementZone).withSecond(0).withNano(0).toString()) }
    var expiresAt by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    fun chooseDateTime(initialValue: String?, onSelected: (String) -> Unit) {
        val initial = runCatching { OffsetDateTime.parse(initialValue).atZoneSameInstant(announcementZone).toOffsetDateTime() }
            .getOrElse { OffsetDateTime.now(announcementZone) }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val selected = LocalDate.of(year, month + 1, day)
                            .atTime(hour, minute)
                            .atZone(announcementZone)
                            .toOffsetDateTime()
                        onSelected(selected.toString())
                    },
                    initial.hour,
                    initial.minute,
                    true
                ).show()
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear aviso") },
        text = {
            Column(Modifier.heightIn(max = 510.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(message, { message = it }, label = { Text("Mensaje") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Text("Cuándo se publicará", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                OutlinedButton(onClick = { chooseDateTime(publishAt) { publishAt = it } }, modifier = Modifier.fillMaxWidth()) {
                    Text(formatDateTime(publishAt, businessTimeZone))
                }
                Text("El servidor deberá publicar el aviso a esta hora aunque el teléfono de la dueña esté apagado.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Vencimiento", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (expiresAt == null) {
                    OutlinedButton(onClick = { chooseDateTime(null) { expiresAt = it } }, modifier = Modifier.fillMaxWidth()) { Text("Añadir fecha de vencimiento") }
                } else {
                    OutlinedButton(onClick = { chooseDateTime(expiresAt) { expiresAt = it } }, modifier = Modifier.fillMaxWidth()) { Text(formatDateTime(expiresAt!!, businessTimeZone)) }
                    TextButton(onClick = { expiresAt = null }, modifier = Modifier.align(Alignment.End)) { Text("No poner vencimiento") }
                }
                error?.let { InfoPanel("Revisa el aviso", it, PanelType.ERROR) }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                val expiryValue = expiresAt
                error = when {
                    title.isBlank() -> "Escribe un título."
                    message.isBlank() -> "Escribe un mensaje."
                    runCatching { OffsetDateTime.parse(publishAt) }.isFailure -> "La fecha de publicación no es válida."
                    expiryValue != null && runCatching { OffsetDateTime.parse(expiryValue) }.isFailure -> "La fecha de vencimiento no es válida."
                    expiryValue != null && runCatching { OffsetDateTime.parse(expiryValue).isAfter(OffsetDateTime.parse(publishAt)) }.getOrDefault(false).not() -> "El vencimiento debe ser posterior a la publicación."
                    else -> null
                }
                if (error == null) onPublish(title, message, publishAt, expiryValue)
            }) { Text(if (busy) "Guardando…" else "Publicar / programar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}


@Composable
private fun TeamScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
    var showAdd by remember { mutableStateOf(false) }
    val periodLabel = when (state.reportPeriod) {
        "WEEK" -> "Esta semana"
        "MONTH" -> "Este mes"
        else -> "Hoy"
    }
    val workerStats = state.dashboard?.workerSales.orEmpty().associateBy { it.workerId }
    val activeCount = state.team.count { it.active }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 15.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("PERSONAS Y ACCESOS", color = Color(0xFF9B7059), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.6.sp)
                Text("Equipo", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38241B))
                Text("Cuentas, actividad y rendimiento de caja", color = Color(0xFF8A766A), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = vm::refreshTeam) { Icon(Icons.Outlined.Refresh, "Actualizar equipo", tint = Color(0xFF754834)) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF352119))
        ) {
            Row(Modifier.fillMaxWidth().padding(17.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("TRABAJADORAS", color = Color(0xFFE7C5B1), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                    Text(state.team.size.toString(), color = Color.White, style = MaterialTheme.typography.displaySmall)
                    Text("Cuentas registradas", color = Color(0xFFE4CFC2), style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ACTIVAS", color = Color(0xFFE7C5B1), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.3.sp)
                    Text(activeCount.toString(), color = Color(0xFFD4E7D2), style = MaterialTheme.typography.displaySmall)
                    Text("Con acceso habilitado", color = Color(0xFFE4CFC2), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Rendimiento", style = MaterialTheme.typography.titleLarge, color = Color(0xFF38241B))
                Text(periodLabel, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A766A))
            }
            IconButton(onClick = vm::refreshReports, enabled = !state.reportLoading) {
                Icon(Icons.Outlined.Refresh, "Actualizar rendimiento", tint = Color(0xFF754834))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = state.reportPeriod == "DAY", enabled = !state.reportLoading, onClick = { vm.refreshReports("DAY") }, label = { Text("Hoy") })
            FilterChip(selected = state.reportPeriod == "WEEK", enabled = !state.reportLoading, onClick = { vm.refreshReports("WEEK") }, label = { Text("Semana") })
            FilterChip(selected = state.reportPeriod == "MONTH", enabled = !state.reportLoading, onClick = { vm.refreshReports("MONTH") }, label = { Text("Mes") })
        }
        if (state.reportLoading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Color(0xFF9B6347))
        state.reportError?.let { InfoPanel("Rendimiento no actualizado", it, PanelType.ERROR) }

        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF754834), contentColor = Color.White),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Outlined.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Añadir trabajadora")
        }

        if (state.team.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyPanel("No hay cuentas de trabajadoras", "Añade una cuenta cuando el servicio esté conectado.")
            }
        } else {
            LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(state.team, key = { it.id }) { member ->
                    val stats = workerStats[member.id]
                    Card(
                        shape = RoundedCornerShape(21.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
                        border = BorderStroke(1.dp, Color(0xFFE7DCD2))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFEADBD0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(member.displayName.firstOrNull()?.uppercase() ?: "·", color = Color(0xFF754834), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(member.displayName, color = Color(0xFF38241B), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(member.identifier, color = Color(0xFF8A766A), style = MaterialTheme.typography.labelSmall)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(if (member.active) Color(0xFF6F9873) else Color(0xFFB85D50)))
                                        Text(if (member.active) "Cuenta activa" else "Cuenta desactivada", color = if (member.active) Color(0xFF567A5C) else Color(0xFF9A3D32), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                TextButton(
                                    onClick = { vm.setWorkerActive(member.id, !member.active) },
                                    enabled = !state.busy
                                ) {
                                    Text(if (member.active) "Desactivar" else "Activar", color = if (member.active) Color(0xFF9A3D32) else Color(0xFF567A5C))
                                }
                            }
                            HorizontalDivider(color = Color(0xFFEDE3DA))
                            if (stats != null) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("VENTAS", color = Color(0xFF9A8679), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.9.sp)
                                        Text(stats.saleCount.toString(), color = Color(0xFF38241B), style = MaterialTheme.typography.headlineSmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("RECAUDADO", color = Color(0xFF9A8679), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.9.sp)
                                        Text(formatCup(stats.totalCup), color = Color(0xFF754834), style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEAF0E7)) {
                                        Text("Efectivo · ${formatCup(stats.cashCup)}", Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Color(0xFF58745A), style = MaterialTheme.typography.labelSmall)
                                    }
                                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF3E4D9)) {
                                        Text("Transferencia · ${formatCup(stats.transferCup)}", Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Color(0xFF89583F), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            } else {
                                Text(
                                    if (state.dashboard == null) "El servidor no ha confirmado el rendimiento de esta persona durante $periodLabel."
                                    else "Sin ventas confirmadas durante $periodLabel.",
                                    color = Color(0xFF8A766A),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showAdd) AddWorkerDialog(
        state.busy,
        onDismiss = { showAdd = false },
        onSave = { name, identifier, password -> vm.addWorker(name, identifier, password) { showAdd = false } }
    )
}
@Composable
private fun AddWorkerDialog(busy: Boolean, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir trabajadora") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre visible") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(identifier, { identifier = it }, label = { Text("Nick de la trabajadora") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Contraseña temporal (8+ caracteres)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        },
        confirmButton = { Button(enabled = !busy, onClick = {
            error = when { name.isBlank() -> "Escribe el nombre."; identifier.isBlank() -> "Escribe el usuario."; password.length < 8 -> "La contraseña debe tener 8 caracteres como mínimo."; else -> null }
            if (error == null) onSave(name, identifier, password)
        }) { Text(if (busy) "Creando…" else "Crear cuenta") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CustomerCatalogScreen(state: CafeteriaUiState, vm: CafeteriaViewModel) {
        val categories = remember(state.products) {
        listOf("Todas") + state.products.filter { it.active && it.publicVisible }.map { it.categoryName }.distinct().sorted()
    }
    val filtered = state.products.filter {
        it.active && it.publicVisible &&
            (state.search.isBlank() || it.name.contains(state.search, true) || it.categoryName.contains(state.search, true) || it.description.contains(state.search, true)) &&
            (state.category == "Todas" || it.categoryName == state.category)
    }
    val espresso = Color(0xFF0E2F22)
    val caramel = Color(0xFFD4A961)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 10 })) {
            Box(
                Modifier.fillMaxWidth().height(154.dp).clip(RoundedCornerShape(27.dp))
                    .background(Brush.linearGradient(listOf(espresso, Color(0xFF14452F), Color(0xFF1E5B3A))))
            ) {
                Box(Modifier.size(170.dp).align(Alignment.CenterEnd).offset(x = 34.dp, y = 35.dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
                Box(Modifier.size(105.dp).align(Alignment.TopEnd).offset(x = 15.dp, y = (-34).dp)
                    .clip(CircleShape).background(Color(0xFFD8B28D).copy(alpha = 0.10f)))
                Row(Modifier.fillMaxSize().padding(start = 21.dp, end = 18.dp, top = 19.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Una pausa que sabe bien", color = Color(0xFFFFF3E5), fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                        Text("Descubre tus favoritos de hoy.", color = Color(0xFFEEDBC8), fontSize = 12.sp)
                        Surface(color = Color(0xFFFFEAD5).copy(alpha = 0.16f), shape = RoundedCornerShape(50.dp)) {
                            Text("Hecho con cariño", color = Color(0xFFFFEAD5), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                        }
                    }
                    Box(
                        Modifier.size(82.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFFDDBB96).copy(alpha = 0.42f), Color(0xFF4E3425)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Storefront, null, tint = Color(0xFFFFEBD5), modifier = Modifier.size(41.dp))
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.search,
                onValueChange = vm::setSearch,
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = caramel) },
                placeholder = { Text("Busca café, pan, confituras…", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(19.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = vm::refreshProducts),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Refresh, "Actualizar catálogo", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { category ->
                FilterChip(
                    selected = state.category == category,
                    onClick = { vm.setCategory(category) },
                    label = { Text(category, fontSize = 12.sp) },
                    shape = RoundedCornerShape(50.dp),
                    border = if (state.category == category) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                )
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Para disfrutar", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("${filtered.size} ${if (filtered.size == 1) "producto" else "productos"}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            if (!state.online) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50.dp)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CloudOff, null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Sin conexión", fontSize = 10.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 23.dp, vertical = 27.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            Modifier.size(70.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Inventory2, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                        }
                        Text(
                            if (state.search.isNotBlank() || state.category != "Todas") "No encontramos ese producto" else "Estamos preparando el escaparate",
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (state.search.isNotBlank() || state.category != "Todas") "Prueba con otra búsqueda o categoría."
                            else "Los productos publicados aparecerán aquí con sus fotos, precios y disponibilidad.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        if (state.online) {
                            OutlinedButton(onClick = vm::refreshProducts, shape = RoundedCornerShape(50.dp)) {
                                Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text("Actualizar catálogo")
                            }
                        } else {
                            Text("Vuelve a conectarte para consultar las novedades.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                gridItems(filtered, key = { it.id }) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth().animateContentSize(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box {
                                ProductImage(product.imageUrl, Modifier.fillMaxWidth().height(122.dp))
                                Surface(
                                    modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
                                    color = Color(0xFF2F2119).copy(alpha = 0.82f),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(product.categoryName, color = Color(0xFFFFF0DF), fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                product.unitPriceCup?.let {
                                    Text("${formatCup(it)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("por ${product.unitName}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                                product.subunitPriceCup?.let {
                                    Text("${formatCup(it)} / ${product.subunitName ?: "porción"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            product.unitPriceTransfer?.let {
                                Text("Transferencia: ${formatCup(it)}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            product.subunitPriceTransfer?.let {
                                Text("Transferencia porción: ${formatCup(it)}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF4C9A70)))
                                Text(
                                    when {
                                        product.saleMode == SaleModes.SUBUNIT && product.subunitsPerUnit == null && product.stockUnits == 0L -> "Por porciones"
                                        product.stockUnits > 0L -> "Disponible"
                                        else -> "Agotado"
                                    },
                                    fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class PanelType { INFO, SUCCESS, ERROR }

@Composable
private fun InfoPanel(title: String, message: String, type: PanelType) {
    val bg = when (type) {
        PanelType.INFO -> MaterialTheme.colorScheme.surfaceVariant
        PanelType.SUCCESS -> MaterialTheme.colorScheme.secondaryContainer
        PanelType.ERROR -> MaterialTheme.colorScheme.errorContainer
    }
    val fg = when (type) {
        PanelType.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
        PanelType.SUCCESS -> MaterialTheme.colorScheme.onSecondaryContainer
        PanelType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(when (type) { PanelType.INFO -> Icons.Outlined.CloudSync; PanelType.SUCCESS -> Icons.Outlined.CheckCircle; PanelType.ERROR -> Icons.Outlined.WarningAmber }, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(message, color = fg, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun EmptyPanel(title: String, message: String) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Inventory2, null, tint = accentColor(), modifier = Modifier.size(36.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

private fun formatDateTime(value: String, zoneId: String? = null): String {
    return runCatching {
        val targetZone = runCatching { ZoneId.of(zoneId ?: ZoneId.systemDefault().id) }.getOrDefault(ZoneId.systemDefault())
        val dateTime = OffsetDateTime.parse(value).atZoneSameInstant(targetZone)
        dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm", Locale.getDefault()))
    }.getOrElse { value }
}
