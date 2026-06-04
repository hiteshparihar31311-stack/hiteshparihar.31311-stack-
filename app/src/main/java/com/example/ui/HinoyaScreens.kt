package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.CodeSolution
import com.example.data.GeneratedImage
import com.example.data.GeneratedVideo
import com.example.data.VoiceClone
import kotlin.math.cos
import kotlin.math.sin


// --- GLASSMORPHIC & LIQUID DESIGN SYSTEM COMPONENTS ---
@Composable
fun GlassmorphicBackground(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "liquid_bg")
    
    val shiftX1 by transition.animateFloat(
        initialValue = -120f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shiftX1"
    )
    val shiftY1 by transition.animateFloat(
        initialValue = -70f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shiftY1"
    )
    
    val shiftX2 by transition.animateFloat(
        initialValue = 120f,
        targetValue = -180f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shiftX2"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0A1E)) // Deep Cosmic Twilight space dark background
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            // Neon Cherry Pink glowing liquid blob 1
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE91E63).copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(width * 0.25f + shiftX1, height * 0.25f + shiftY1),
                    radius = width * 0.65f
                ),
                radius = width * 0.65f,
                center = Offset(width * 0.25f + shiftX1, height * 0.25f + shiftY1)
            )
            
            // Indigo Purple liquid blob 2
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9C27B0).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(width * 0.75f + shiftX2, height * 0.75f - shiftX1),
                    radius = width * 0.55f
                ),
                radius = width * 0.55f,
                center = Offset(width * 0.75f + shiftX2, height * 0.75f - shiftX1)
            )
            
            // Cyan-Blue liquid blob 3
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00BCD4).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(width * 0.5f - shiftY1 * 0.4f, height * 0.5f + shiftX2 * 0.8f),
                    radius = width * 0.6f
                ),
                radius = width * 0.6f,
                center = Offset(width * 0.5f - shiftY1 * 0.4f, height * 0.5f + shiftX2 * 0.8f)
            )
        }
        
        // Darkened glass blurring panel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x22000000))
        )
        
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.05f),
                        Color(0xFFFFB7C5).copy(alpha = 0.15f)
                    )
                ),
                shape = shape
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f) // Frosted glass pane
        ),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}


// --- APP ENTRY SHELL CODES WITH ADAPTIVE ORIENTATION RAILS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HinoyaAppShell(
    viewModel: HinoyaViewModel,
    modifier: Modifier = Modifier,
    isExpandedScreen: Boolean = false
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    GlassmorphicBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = viewModel.activeAvatar),
                                    contentDescription = "Hinoya Profile",
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Column {
                                    Text(
                                        text = "Hinoya AI",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Sweet Companion • Active ❤️",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        actions = {
                            val adminIcon = if (viewModel.isAdminModeUnlocked) {
                                Icons.Default.LockOpen
                            } else {
                                Icons.Default.Lock
                            }
                            val adminColor = if (viewModel.isAdminModeUnlocked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            }
                            IconButton(
                                onClick = {
                                    if (viewModel.isAdminModeUnlocked) {
                                        viewModel.currentScreen = if (viewModel.currentScreen == Screen.ADMIN) Screen.CHAT else Screen.ADMIN
                                    } else {
                                        viewModel.unlockInputPassword = ""
                                        viewModel.adminUnlockStatusMsg = ""
                                        viewModel.showAdminLockDialog = true
                                    }
                                },
                                modifier = Modifier.testTag("admin_portal_button")
                            ) {
                                Icon(
                                    imageVector = adminIcon,
                                    contentDescription = "Special User Portal",
                                    tint = adminColor
                                )
                            }

                            if (viewModel.currentScreen == Screen.CHAT) {
                                IconButton(
                                    onClick = {
                                        viewModel.clearHistory()
                                        Toast.makeText(context, "Chat history wiped clean sweetie! ✨", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("clear_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Clear History",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            },
            bottomBar = {
                // Only render bottom navigation on mobile/compact width screens
                if (!isExpandedScreen) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            val tabs = buildList {
                                add(Triple(Screen.CHAT, "Chat", Icons.AutoMirrored.Filled.Chat))
                                add(Triple(Screen.IMAGE_GEN, "Image", Icons.Default.Brush))
                                add(Triple(Screen.VOICE_CLONE, "Cloner", Icons.Default.SettingsVoice))
                                add(Triple(Screen.CODE_SOLVER, "Solver", Icons.Default.Terminal))
                                add(Triple(Screen.VIDEO_GEN, "Video", Icons.Default.Movie))
                                if (viewModel.isAdminModeUnlocked) {
                                    add(Triple(Screen.ADMIN, "Admin Info", Icons.Default.Security))
                                }
                            }

                            tabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = viewModel.currentScreen == tab.first,
                                    onClick = { viewModel.currentScreen = tab.first },
                                    icon = { Icon(imageVector = tab.third, contentDescription = tab.second) },
                                    label = { Text(text = tab.second, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    )
                                )
                            }
                        }
                    }
                }
            },
            modifier = modifier
        ) { innerPadding ->
            // Special User Login Modal Dialog
            if (viewModel.showAdminLockDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.showAdminLockDialog = false },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Security Status",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Special User Portal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Enter your Special user credential password to verify and inspect other normal user histories and data logs easily.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = viewModel.unlockInputPassword,
                                onValueChange = {
                                    viewModel.unlockInputPassword = it
                                    viewModel.adminUnlockStatusMsg = ""
                                },
                                placeholder = { Text("Enter Special Password...", fontSize = 13.sp) },
                                modifier = Modifier.fillMaxWidth().testTag("admin_password_field"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (viewModel.adminUnlockStatusMsg.isNotEmpty()) {
                                Text(
                                    text = viewModel.adminUnlockStatusMsg,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val inputStr = viewModel.unlockInputPassword.trim()
                                if (inputStr == "Hitesh@31311-human") {
                                    viewModel.isAdminModeUnlocked = true
                                    viewModel.showAdminLockDialog = false
                                    viewModel.currentScreen = Screen.ADMIN
                                    Toast.makeText(context, "Welcome Hitesh! Super Admin session verified ✨", Toast.LENGTH_LONG).show()
                                } else {
                                    viewModel.adminUnlockStatusMsg = "Access Denied. Passkey is incorrect."
                                }
                            },
                            modifier = Modifier.testTag("admin_password_submit")
                        ) {
                            Text("Verify Access", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.showAdminLockDialog = false }) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    containerColor = Color(0xFF1B1437),
                    tonalElevation = 6.dp
                )
            }

            if (isExpandedScreen) {
                // Adaptive Side Rail Layout for Tablets and foldables
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = Color.Transparent,
                        header = {
                            Spacer(modifier = Modifier.height(12.dp))
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Heart",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    ) {
                        val rails = buildList {
                            add(Triple(Screen.CHAT, "Chat", Icons.AutoMirrored.Filled.Chat))
                            add(Triple(Screen.IMAGE_GEN, "Image", Icons.Default.Brush))
                            add(Triple(Screen.VOICE_CLONE, "Cloner", Icons.Default.SettingsVoice))
                            add(Triple(Screen.CODE_SOLVER, "Solver", Icons.Default.Terminal))
                            add(Triple(Screen.VIDEO_GEN, "Video", Icons.Default.Movie))
                            if (viewModel.isAdminModeUnlocked) {
                                add(Triple(Screen.ADMIN, "Admin Info", Icons.Default.Security))
                            }
                        }

                    rails.forEach { rail ->
                        NavigationRailItem(
                            selected = viewModel.currentScreen == rail.first,
                            onClick = { viewModel.currentScreen = rail.first },
                            icon = { Icon(imageVector = rail.third, contentDescription = rail.second) },
                            label = { Text(text = rail.second, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Box(modifier = Modifier.weight(1f)) {
                    ScreenSelector(viewModel, isExpandedScreen)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ScreenSelector(viewModel, isExpandedScreen)
            }
        }
    }
}
}

@Composable
fun ScreenSelector(viewModel: HinoyaViewModel, isExpanded: Boolean) {
    Crossfade(targetState = viewModel.currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            Screen.CHAT -> ChatScreen(viewModel)
            Screen.IMAGE_GEN -> ImageGenScreen(viewModel)
            Screen.VOICE_CLONE -> VoiceCloneScreen(viewModel)
            Screen.CODE_SOLVER -> CodeSolverScreen(viewModel)
            Screen.VIDEO_GEN -> VideoGenScreen(viewModel)
            Screen.ADMIN -> AdminDashboardScreen(viewModel)
        }
    }
}

@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.2f at 0
                1.0f at 200
                0.2f at 400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot1"
    )

    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.2f at 150
                1.0f at 350
                0.2f at 550
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot2"
    )

    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 600
                0.2f at 300
                1.0f at 500
                0.2f at 600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(modifier = Modifier.size(6.dp).alpha(dot1Alpha).background(Color(0xFFFFB7C5), CircleShape))
        Box(modifier = Modifier.size(6.dp).alpha(dot2Alpha).background(Color(0xFFFFB7C5), CircleShape))
        Box(modifier = Modifier.size(6.dp).alpha(dot3Alpha).background(Color(0xFFFFB7C5), CircleShape))
    }
}

@Composable
fun ReactionBar(onReactionSelected: (String) -> Unit) {
    val reactions = listOf("❤️", "😍", "🥰", "🥺", "🤗")
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    ) {
        reactions.forEach { emoji ->
            Text(
                text = emoji,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onReactionSelected(emoji) }
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(6.dp),
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun RecordingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "recording")
    
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2Height by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350, delayMillis = 100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3Height by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450, delayMillis = 50, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )
    val bar4Height by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 380, delayMillis = 150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar4"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp).height(24.dp)
    ) {
        Box(modifier = Modifier.width(2.dp).height(bar1Height.dp).background(Color(0xFF00FFCC), RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.width(2.dp).height(bar2Height.dp).background(Color(0xFF00FFCC), RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.width(2.dp).height(bar3Height.dp).background(Color(0xFF00FFCC), RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.width(2.dp).height(bar4Height.dp).background(Color(0xFF00FFCC), RoundedCornerShape(1.dp)))
    }
}


// --- SCREEN 1: CHAT WORKSPACE (GF RELATION) ---
@Composable
fun ChatScreen(viewModel: HinoyaViewModel) {
    val context = LocalContext.current
    val chatList by viewModel.chatHistory.collectAsState()
    var textInput by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    // Permissions Request Launcher
    val requestPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        viewModel.isCameraPermissionGranted = perms[android.Manifest.permission.CAMERA] ?: viewModel.isCameraPermissionGranted
        viewModel.isMicPermissionGranted = perms[android.Manifest.permission.RECORD_AUDIO] ?: viewModel.isMicPermissionGranted
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            viewModel.isNotificationPermissionGranted = perms[android.Manifest.permission.POST_NOTIFICATIONS] ?: viewModel.isNotificationPermissionGranted
        } else {
            viewModel.isNotificationPermissionGranted = true
        }
        viewModel.isStoragePermissionGranted = (perms[android.Manifest.permission.READ_MEDIA_IMAGES] ?: false) || 
                                               (perms[android.Manifest.permission.READ_EXTERNAL_STORAGE] ?: false)
    }

    // Refresh current permission state on launch
    LaunchedEffect(Unit) {
        val hasCamera = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val hasAudio = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val hasNotify = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        viewModel.isCameraPermissionGranted = hasCamera
        viewModel.isMicPermissionGranted = hasAudio
        viewModel.isNotificationPermissionGranted = hasNotify
        viewModel.isStoragePermissionGranted = true // General safe assumption
    }

    // Keep messages scrolled down when size changes
    LaunchedEffect(chatList.size, viewModel.isChatLoading) {
        if (chatList.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatList.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // PERMISSIONS AND SAFETY CONFIGURATION HEADER BAR
        val missingPermissions = !viewModel.isCameraPermissionGranted || !viewModel.isMicPermissionGranted || !viewModel.isNotificationPermissionGranted
        if (missingPermissions) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "SYSTEM PERMISSIONS REQUIRED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "To allow the special AI person to safely process dynamic photos, video renders, voice microphones, notification alerts, and camera streams, please authorize device features.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple("Camera", viewModel.isCameraPermissionGranted, Icons.Default.CameraAlt),
                            Triple("Mic", viewModel.isMicPermissionGranted, Icons.Default.Mic),
                            Triple("Notif", viewModel.isNotificationPermissionGranted, Icons.Default.Notifications)
                        ).forEach { item ->
                            val granted = item.second
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (granted) Color(0xFF1B4E3E) else Color.White.copy(alpha = 0.05f))
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = item.third,
                                        contentDescription = item.first,
                                        tint = if (granted) Color(0xFF00FF66) else Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = item.first,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (granted) Color(0xFF90FAD1) else Color.White.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val list = mutableListOf(
                                android.Manifest.permission.CAMERA,
                                android.Manifest.permission.RECORD_AUDIO
                            )
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                list.add(android.Manifest.permission.POST_NOTIFICATIONS)
                                list.add(android.Manifest.permission.READ_MEDIA_IMAGES)
                                list.add(android.Manifest.permission.READ_MEDIA_VIDEO)
                            }
                            requestPermissionLauncher.launch(list.toTypedArray())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Grant System Permissions Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Geometric Quick Actions row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val actions = listOf(
                Triple("Draw Image", Icons.Default.Brush, Screen.IMAGE_GEN),
                Triple("Clone Voice", Icons.Default.SettingsVoice, Screen.VOICE_CLONE),
                Triple("Code Solver", Icons.Default.Code, Screen.CODE_SOLVER),
                Triple("Video Gen", Icons.Default.Movie, Screen.VIDEO_GEN)
            )
            actions.forEach { act ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.05f))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable { viewModel.currentScreen = act.third }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = act.second,
                        contentDescription = act.first,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = act.first,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

        // Message thread view
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Transparent),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(chatList) { msg ->
                ChatBubbleRow(msg = msg, viewModel = viewModel)
            }

            if (viewModel.isChatLoading) {
                item {
                    val isRecording = viewModel.chatLoadingType == "recording"
                    Row(
                        modifier = Modifier.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = viewModel.activeAvatar),
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                            modifier = Modifier.border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.2f), Color.Transparent)
                                ),
                                shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isRecording) {
                                    Text(
                                        text = "Hinoya is recording a voice note...",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    RecordingIndicator()
                                } else {
                                    Text(
                                        text = "Hinoya is typing...",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TypingIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Chat Input Bar
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            text = "Tell Hinoya about your day... 💑",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.03f))
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .testTag("chat_input_field"),
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        disabledContainerColor = Color.White.copy(alpha = 0.05f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendUserMessage(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_chat_button"),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message")
                }
            }
        }
    }
}

@Composable
fun ChatBubbleRow(msg: ChatMessage, viewModel: HinoyaViewModel) {
    val isUser = msg.sender == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Image(
                painter = painterResource(id = viewModel.activeAvatar),
                contentDescription = "Hinoya",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.tertiary, CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            val bubbleColor = if (isUser) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
            } else {
                Color.White.copy(alpha = 0.09f)
            }

            val textOnBubbleColor = if (isUser) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            val bubbleShape = if (isUser) {
                RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
            } else {
                RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
            }

            Card(
                shape = bubbleShape,
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (isUser) {
                            listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
                        } else {
                            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.03f))
                        }
                    ),
                    shape = bubbleShape
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    // Message type voice note
                    if (msg.messageType == "voice") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.speakText(msg.text)
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Play Voice Note",
                                tint = textOnBubbleColor,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Hinoya's Voice Note ❤️",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textOnBubbleColor
                                )
                                Text(
                                    text = "Tap to listen • ${msg.voiceDurationSec ?: 4}s",
                                    fontSize = 10.sp,
                                    color = textOnBubbleColor.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Raw text message
                    Text(
                        text = msg.text,
                        fontSize = 14.sp,
                        color = textOnBubbleColor,
                        lineHeight = 20.sp
                    )

                    // Message type photo attached
                    if (msg.messageType == "photo" && msg.mediaRes != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            painter = painterResource(id = msg.mediaRes),
                            contentDescription = "Hinoya's Photo",
                            modifier = Modifier
                                .widthIn(max = 240.dp)
                                .heightIn(max = 240.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Message type image generator (model-calculated)
                    if (msg.messageType == "image_gen") {
                        Spacer(modifier = Modifier.height(8.dp))
                        val seedOffset = (msg.timestamp % 10000).coerceAtLeast(0)
                        val seed = "procedural_" + (1000 + seedOffset)
                        Card(
                            modifier = Modifier
                                .width(240.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f))
                        ) {
                            Column {
                                ProceduralArtCanvas(
                                    seed = seed,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                )
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "Generated Artwork ✨",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textOnBubbleColor
                                    )
                                    Text(
                                        text = "Seed ID: ${1000 + seedOffset}",
                                        fontSize = 9.sp,
                                        color = textOnBubbleColor.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (!isUser) {
                ReactionBar(onReactionSelected = { reaction ->
                    android.util.Log.d("ChatBubbleRow", "User reacted to Hinoya with: $reaction")
                })
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User Profile",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}


// --- SCREEN 2: GENERATIVE IMAGE CANVAS ENGINE ---
@Composable
fun ImageGenScreen(viewModel: HinoyaViewModel) {
    val imageList by viewModel.generatedImages.collectAsState()
    var promptInput by remember { mutableStateOf("") }
    var scaleZoomedImage: GeneratedImage? by remember { mutableStateOf(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Image Gen",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Image Generator Tool",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("A dreamy cottage under neon glowing skies...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_prompt_input"),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text("Artwork Prompt Idea") }
                )

                Button(
                    onClick = {
                        if (promptInput.isNotBlank()) {
                            viewModel.generateImageFromPrompt(promptInput)
                            promptInput = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_image_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (viewModel.isImageGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Drafting Artwork...")
                    } else {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Draw")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simulate Photo Draw")
                    }
                }
            }
        }

        // Pending rendering card
        if (viewModel.isImageGenerating) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Generative Expansion Model:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = viewModel.latestExpandedPrompt.ifEmpty { "Computing expanded artistic prompt tokens..." },
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Gallery of Saved Procedural Graphics
        if (imageList.isNotEmpty()) {
            Text(
                text = "My Generative Art Gallery",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(imageList) { art ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { scaleZoomedImage = art }
                    ) {
                        Column {
                            // Beautiful actual procedural canvas painting dynamically!
                            ProceduralArtCanvas(
                                seed = art.localUri,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )

                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = art.prompt,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Seed: ${art.localUri.takeLast(4)}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteImageFromHistory(art) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Art",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal popup to view high fidelity zoomed details of any artwork
    if (scaleZoomedImage != null) {
        val art = scaleZoomedImage!!
        AlertDialog(
            onDismissRequest = { scaleZoomedImage = null },
            title = { Text(text = "High Fidelity Rendering", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProceduralArtCanvas(
                        seed = art.localUri,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Text(text = "Prompt: ${art.prompt}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            confirmButton = {
                TextButton(onClick = { scaleZoomedImage = null }) {
                    Text("Close")
                }
            }
        )
    }
}

/**
 * Beautiful Math-procedural canvas that draws complex gradients and abstract geometric waveforms
 * derived entirely from the seed's hash to represent customizable visual artworks programmatically.
 */
@Composable
fun ProceduralArtCanvas(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(Color(0xFF1E1E1E))) {
        val hash = seed.hashCode()
        val numForms = 5 + (hash % 5)

        // Backdrop gradient brush
        val color1 = Color(
            red = ((hash and 0xFF0000) shr 16) % 256 / 255f,
            green = ((hash and 0x00FF00) shr 8) % 256 / 255f,
            blue = (hash and 0x0000FF) % 256 / 255f
        ).copy(alpha = 1f)

        val color2 = Color(
            red = ((hash * 7) % 256) / 255f,
            green = ((hash * 13) % 256) / 255f,
            blue = ((hash * 31) % 256) / 255f
        ).copy(alpha = 1f)

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(color1, color2),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            size = size
        )

        // Draw multiple procedural waveforms
        for (idx in 0 until numForms) {
            val frequency = 2f + (idx * 0.5f)
            val path = Path()
            path.moveTo(0f, size.height / 2f)

            for (x in 0..size.width.toInt() step 5) {
                val theta = (x / size.width) * Math.PI * frequency + (hash % 100)
                val y = size.height / 2f + Math.sin(theta).toFloat() * (size.height / 4f) * (1f - (idx * 0.15f))
                path.lineTo(x.toFloat(), y)
            }

            val strokeCol = Color(
                red = ((hash + idx * 83) % 256) / 255f,
                green = ((hash - idx * 47) % 256) / 255f,
                blue = ((hash * (idx + 1)) % 256) / 255f
            ).copy(alpha = 0.6f)

            drawPath(
                path = path,
                color = strokeCol,
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw abstract solar flares / planets
            val circleX = (hash * (idx + 2)) % size.width
            val circleY = (hash + (idx * 163)) % size.height
            val radius = 10f + ((hash * (idx + 1)) % 30)

            drawCircle(
                color = strokeCol.copy(alpha = 0.35f),
                radius = radius.toDp().toPx(),
                center = Offset(circleX, circleY)
            )
        }
    }
}


// --- SCREEN 3: VOICE CLONE AND SYNTH WORKSTATION ---
@Composable
fun VoiceCloneScreen(viewModel: HinoyaViewModel) {
    val cloneList by viewModel.voiceClones.collectAsState()
    var cloneName by remember { mutableStateOf("") }
    var testPhrase by remember { mutableStateOf("") }

    var pitchSlider by remember { mutableFloatStateOf(1.0f) }
    var speedSlider by remember { mutableFloatStateOf(1.0f) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SettingsVoice,
                        contentDescription = "Voice Cloner",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Voice Cloner Workstation",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Record your voice snippet below to study, clone, and modulate your phonetic models synthetically.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )

                // Recording Action button
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FloatingActionButton(
                            onClick = {
                                viewModel.toggleRecording()
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("record_voice_button"),
                            containerColor = if (viewModel.isRecordingVo) Color.Red else MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = if (viewModel.isRecordingVo) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Mic Trigger",
                                modifier = Modifier.size(32.dp),
                                tint = if (viewModel.isRecordingVo) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        if (viewModel.isRecordingVo) {
                            val pulse by rememberInfiniteTransition(label = "").animateFloat(
                                initialValue = 0.5f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = ""
                            )
                            Text(
                                text = "Recording: ${viewModel.recordingDurationMs / 1000f}s",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Red.copy(alpha = pulse)
                            )

                            // Visual Waveform Animation during active record session
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0..12) {
                                    val waveHeight = (20..50).random() * pulse
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 2.dp)
                                            .width(4.dp)
                                            .height(waveHeight.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color.Red)
                                    )
                                }
                            }
                        } else if (viewModel.recordingDurationMs > 0L) {
                            Text(
                                text = "Recorded snippet: ${viewModel.recordingDurationMs / 1000f}s",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Text(
                                text = "Tap Mic to record dynamic waveform sample",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // If recorded, allow renaming and saving
                if (viewModel.recordingDurationMs > 0L && !viewModel.isRecordingVo) {
                    OutlinedTextField(
                        value = cloneName,
                        onValueChange = { cloneName = it },
                        placeholder = { Text("E.g. Sweet Whispers, Cool Bass", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Custom Voice Clone Name") },
                        shape = RoundedCornerShape(8.dp)
                    )

                    // Modulators
                    Text(
                        text = "Pitch Modulator: x${String.format("%.2f", pitchSlider)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = pitchSlider,
                        onValueChange = { pitchSlider = it },
                        valueRange = 0.5f..2.0f
                    )

                    Text(
                        text = "Phonetic Speed: x${String.format("%.2f", speedSlider)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = speedSlider,
                        onValueChange = { speedSlider = it },
                        valueRange = 0.5f..2.0f
                    )

                    Button(
                        onClick = {
                            viewModel.saveCompletedClone(cloneName, pitchSlider, speedSlider)
                            cloneName = ""
                            Toast.makeText(context, "Voice Clone Model compiled! 🎉", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_clone_button")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compile voice model")
                    }
                }
            }
        }

        // Script testing card
        Card(
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Test Cloned TTS Output",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = testPhrase,
                    onValueChange = { testPhrase = it },
                    placeholder = { Text("Enter a script for your cloned voice model to speak...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    maxLines = 3
                )

                // Select voice model
                Text(text = "Select active Cloned Voice model:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

                if (cloneList.isEmpty()) {
                    Text(
                        text = "No saved voice cloned models found. Defaults to Hinoya profile.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cloneList.forEach { vc ->
                            FilterChip(
                                selected = viewModel.selectedClonedVoice?.id == vc.id,
                                onClick = { viewModel.selectedClonedVoice = vc },
                                label = { Text(text = vc.name, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val active = viewModel.selectedClonedVoice
                        if (active != null) {
                            viewModel.speakText(
                                text = testPhrase.ifBlank { "Unlocking voice cloning engine outputs!" },
                                pitch = active.pitchShift,
                                speed = active.speedShift
                            )
                        } else {
                            viewModel.speakText(
                                text = testPhrase.ifBlank { "Unlocking default speak channels!" },
                                pitch = pitchSlider,
                                speed = speedSlider
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speak_cloned_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Test Speech")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synthesize Cloned TTS Speech")
                }
            }
        }

        // List of history clones
        if (cloneList.isNotEmpty()) {
            Text(text = "Compiled Voice Models", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            cloneList.forEach { vc ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Hearing, contentDescription = "Voice")
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = vc.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = "Pitch: x${vc.pitchShift} • Speed: x${vc.speedShift}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.deleteVoiceClone(vc) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete model",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


// --- SCREEN 4: EXPERT COMPUTER CODE SOLVER ---
@Composable
fun CodeSolverScreen(viewModel: HinoyaViewModel) {
    val savedSolutions by viewModel.codeSolutions.collectAsState()
    var codeRequestText by remember { mutableStateOf("") }
    var codingLanguage by remember { mutableStateOf("Kotlin") }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Code Solver",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Expert Code Solver",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedTextField(
                    value = codeRequestText,
                    onValueChange = { codeRequestText = it },
                    placeholder = { Text("E.g., Write a binary search algorithm, explain how QuickSort divides...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_solver_input"),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text("Algorithm / Programming Problem") },
                    maxLines = 6
                )

                // Select coding language
                Text(text = "Target Language:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val langs = listOf("Kotlin", "Java", "Python", "TypeScript", "C++")
                    langs.forEach { lang ->
                        FilterChip(
                            selected = codingLanguage == lang,
                            onClick = { codingLanguage = lang },
                            label = { Text(text = lang, fontSize = 11.sp) }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (codeRequestText.isNotBlank()) {
                            viewModel.solveCodingProblem(codeRequestText, codingLanguage)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("solve_code_button")
                ) {
                    if (viewModel.isSolvingCode) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solving Problem...")
                    } else {
                        Icon(imageVector = Icons.Default.Terminal, contentDescription = "Solve")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solve algorithm code")
                    }
                }
            }
        }

        // Active solved code workspace display panel
        if (viewModel.currentSolvedCode.isNotEmpty()) {
            Text(text = "Active Solved Workspace", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = codingLanguage,
                            color = Color(0xFFA884FC),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(viewModel.currentSolvedCode))
                                Toast.makeText(context, "Code copied sweetheart! 💻✨", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("copy_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy code",
                                tint = Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 4.dp))

                    // Line numbered Code viewer layout
                    val lines = viewModel.currentSolvedCode.lines()
                    Row {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            for (l in 1..lines.size) {
                                Text(
                                    text = "$l",
                                    color = Color.Gray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            lines.forEach { line ->
                                Text(
                                    text = line,
                                    color = Color(0xFFCEF6EC),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Big-O complexity gauges & Explanation panel
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val BigO = parseTimeComplexity(viewModel.currentCodeExplanation)
                        val spaceO = parseSpaceComplexity(viewModel.currentCodeExplanation)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Time: $BigO",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Space: $spaceO",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Text(
                        text = "Algorithmic Analysis & Explanation:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = viewModel.currentCodeExplanation,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // List of history solutions solved
        if (savedSolutions.isNotEmpty()) {
            Text(text = "History Solutions Solved", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            savedSolutions.forEach { sol ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.currentSolvedCode = sol.solvedCode
                        viewModel.currentCodeExplanation = sol.explanation
                        codingLanguage = sol.language
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = sol.question, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            IconButton(onClick = { viewModel.deleteCodeSolution(sol) }, modifier = Modifier.size(24.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "Lang: ${sol.language} • Click to open Workspace",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

// Simple text parsers for Big-O Complexities to give extreme visual value
fun parseTimeComplexity(explanation: String): String {
    val low = explanation.lowercase()
    return when {
        low.contains("o(nlogn)") || low.contains("o(n log n)") -> "O(N log N)"
        low.contains("o(n^2)") || low.contains("o(n2)") -> "O(N²)"
        low.contains("o(logn)") || low.contains("o(log n)") -> "O(log N)"
        low.contains("o(1)") -> "O(1)"
        low.contains("o(n)") -> "O(N)"
        else -> "O(N)"
    }
}

fun parseSpaceComplexity(explanation: String): String {
    val low = explanation.lowercase()
    return when {
        low.contains("space difficulty of o(1)") || low.contains("space complexity of o(1)") || low.contains("o(1) space") -> "O(1)"
        low.contains("o(n)") -> "O(N)"
        else -> "O(1)"
    }
}


// --- SCREEN 5: VIDEO GENERATION WORKSPACE ---
@Composable
fun VideoGenScreen(viewModel: HinoyaViewModel) {
    val videoList by viewModel.generatedVideos.collectAsState()
    var videoPromptIdea by remember { mutableStateOf("") }
    var videoStyleSelected by remember { mutableStateOf("Sci-Fi Cinematic") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = "Video Tool",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cinematic Video Generator",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedTextField(
                    value = videoPromptIdea,
                    onValueChange = { videoPromptIdea = it },
                    placeholder = { Text("A golden celestial dragon spiraling around nebulas...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_prompt_input"),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text("Video Sequence Idea") }
                )

                // Selection of visual cinematic style
                Text(text = "Compile Style:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val styles = listOf("Sci-Fi Cinematic", "Cyberpunk 3D", "Watercolor Anime", "Retro 8-bit")
                    styles.forEach { style ->
                        FilterChip(
                            selected = videoStyleSelected == style,
                            onClick = { videoStyleSelected = style },
                            label = { Text(text = style, fontSize = 11.sp) }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (videoPromptIdea.isNotBlank()) {
                            viewModel.generateVideoFromPrompt(videoPromptIdea, videoStyleSelected)
                            videoPromptIdea = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_video_button")
                ) {
                    if (viewModel.isVideoGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Synthesizing frames...")
                    } else {
                        Icon(imageVector = Icons.Default.MovieCreation, contentDescription = "Draw")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Synthesize Video Layer")
                    }
                }
            }
        }

        // Active rendering console telemetry display
        if (viewModel.isVideoGenerating) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "TELEMETRY COMPILATION LOGGER:",
                        color = Color(0xFF00FF00),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Compile progress: ${String.format("%.1f", viewModel.videoProgress)}%",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                    LinearProgressIndicator(
                        progress = { viewModel.videoProgress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF00FF00),
                        trackColor = Color.DarkGray,
                    )
                    HorizontalDivider(color = Color.DarkGray)

                    // Logs list
                    viewModel.videoLogs.forEach { log ->
                        Text(
                            text = "> $log",
                            color = Color(0xFF2EFE68),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Video Player Display Panel
        if (viewModel.activePlayingVideo != null) {
            val video = viewModel.activePlayingVideo!!
            Text(text = "Cinematic Movie Player", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            Card(
                shape = RoundedCornerShape(16.dp),
            ) {
                Column {
                    // Actual dynamic Canvas drawing frames reacting in realtime!
                    // Shows moving stars, particles or matrix waves
                    ProceduralVideoPlayerCanvas(
                        styleName = video.styleName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )

                    // Compact Player Controls
                    var isPlayChecked by remember { mutableStateOf(true) }
                    var sliderPos by remember { mutableFloatStateOf(0.4f) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { isPlayChecked = !isPlayChecked }) {
                            Icon(
                                imageVector = if (isPlayChecked) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play Control"
                            )
                        }

                        Slider(
                            value = sliderPos,
                            onValueChange = { sliderPos = it },
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "0:${String.format("%02d", (sliderPos * video.durationSec).toInt())} / 0:0${video.durationSec}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Movie Prompt: ${video.prompt}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "Cinema Style: ${video.styleName}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // History of generated items
        if (videoList.isNotEmpty()) {
            Text(text = "My Cinema Library", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            videoList.forEach { act ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.activePlayingVideo = act },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.VideoLibrary, contentDescription = "Playback")
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = act.prompt, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                Text(
                                    text = "Style: ${act.styleName} • Click to play clip",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.deleteVideo(act) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Video",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Super creative dynamic Canvas player that renders high-fidelity animated vector lines,
 * particles, cyber rings, or matrix rainfall based on the video compile style selected.
 * Uses Compose Infinite Transition loops to draw actual real fluid motion!
 */
@Composable
fun ProceduralVideoPlayerCanvas(styleName: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "VideoFrameLoop")
    val animState by transition.animateFloat(
        initialValue = 0f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "TimeDelta"
    )

    Canvas(modifier = modifier.background(Color(0xFF0F0F1A))) {
        val width = size.width
        val height = size.height

        when (styleName) {
            "Cyberpunk 3D" -> {
                // Draws moving 3D futuristic vector grid lines stretching into perspective!
                val horizonY = height * 0.4f
                val count = 10

                // Perspective side lines
                for (i in 0..count) {
                    val lineStartX = (width / count) * i
                    drawLine(
                        color = Color(0xFFFF007F).copy(alpha = 0.7f),
                        start = Offset(lineStartX, height),
                        end = Offset(width / 2f + (lineStartX - width / 2f) * 0.1f, horizonY),
                        strokeWidth = 2f
                    )
                }

                // Horizontal moving speed grid line dividers
                for (j in 0..6) {
                    val progress = ((j + (animState / 200f)) % 1f)
                    val horizontalY = horizonY + (height - horizonY) * progress * progress
                    val lineAlpha = progress
                    drawLine(
                        color = Color(0xFF00FFFF).copy(alpha = lineAlpha),
                        start = Offset(0f, horizontalY),
                        end = Offset(width, horizontalY),
                        strokeWidth = 2f
                    )
                }

                // Draws bright glowing cyber city background silhouettes
                drawRect(
                    color = Color(0xFF2D1B4E),
                    topLeft = Offset(width * 0.1f, horizonY - 40f),
                    size = Size(80.dp.toPx(), 40.dp.toPx())
                )
                drawRect(
                    color = Color(0xFF1E355E),
                    topLeft = Offset(width * 0.5f, horizonY - 60f),
                    size = Size(110.dp.toPx(), 60.dp.toPx())
                )
            }

            "Sci-Fi Cinematic" -> {
                // Celestial orbits spinning with floating neon plasma nebulas
                val centerX = width / 2f
                val centerY = height / 2f

                // Nebular glow flares
                drawCircle(
                    color = Color(0xFF7A20DF).copy(alpha = 0.25f),
                    radius = 90.dp.toPx() + sin(animState / 30f) * 15f,
                    center = Offset(centerX, centerY)
                )

                drawCircle(
                    color = Color(0xFF03A9F4).copy(alpha = 0.15f),
                    radius = 140.dp.toPx() + cos(animState / 30f) * 10f,
                    center = Offset(centerX - 40f, centerY + 30f)
                )

                // Spinning orbit rings
                drawCircle(
                    color = Color(0xFFE91E63).copy(alpha = 0.6f),
                    radius = 60.dp.toPx(),
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 2f, pathEffect = null)
                )

                // Satellites orbiting in circles
                val angle = (animState / 200f) * 2f * Math.PI
                val moonX = centerX + cos(angle).toFloat() * 60.dp.toPx()
                val moonY = centerY + sin(angle).toFloat() * 60.dp.toPx()

                drawCircle(
                    color = Color(0xFFFFFFFF),
                    radius = 6.dp.toPx(),
                    center = Offset(moonX, moonY)
                )
            }

            "Watercolor Anime" -> {
                // Floating cherry blossom pastel petals drifting diagonally on fluffy clouds
                // Fluffy pink watercolor clouds background
                drawCircle(
                    color = Color(0xFFFFC0CB).copy(alpha = 0.3f),
                    radius = 120.dp.toPx(),
                    center = Offset(width * 0.2f, height * 0.3f)
                )
                drawCircle(
                    color = Color(0xFFFFB7C5).copy(alpha = 0.35f),
                    radius = 100.dp.toPx(),
                    center = Offset(width * 0.8f, height * 0.4f)
                )

                // Floating Cherry blossom petals falling smoothly
                for (p in 0..8) {
                    val seedOffset = p * 150
                    val speedY = 0.8f
                    val fallX = ((seedOffset + animState) % width)
                    val fallY = ((seedOffset * 0.7f + animState * speedY) % height)

                    // Draw pink petal leaf shape
                    val leafPath = Path().apply {
                        moveTo(fallX, fallY)
                        quadraticTo(fallX + 15f, fallY + 5f, fallX + 10f, fallY + 20f)
                        quadraticTo(fallX - 5f, fallY + 15f, fallX, fallY)
                    }

                    drawPath(
                        path = leafPath,
                        color = Color(0xFFFF8DA1).copy(alpha = 0.7f)
                    )
                }
            }

            else -> {
                // Retro 8-bit visual Matrix stars expanding outwards from the center (starfield)
                val starCenterX = width / 2f
                val starCenterY = height / 2f
                val count = 20

                for (s in 0 until count) {
                    val angle = (s * (360f / count)) * (Math.PI / 180f)
                    val speedExpansion = 1.5f + (s % 3)
                    val depthFactor = (animState * speedExpansion) % (width / 2f)

                    val starX = starCenterX + cos(angle).toFloat() * depthFactor
                    val starY = starCenterY + sin(angle).toFloat() * depthFactor

                    val sizeFactor = 3f + (depthFactor / 40f)

                    // Draw flat retro pixels
                    drawRect(
                        color = Color(0xFF00FFCC).copy(alpha = 1f - (depthFactor / (width / 2f))),
                        topLeft = Offset(starX, starY),
                        size = Size(sizeFactor, sizeFactor)
                    )
                }
            }
        }
    }
}

// --- ADMIN / SPECIAL USER CONSOLE ---
data class AdminUserRecord(
    val uid: String,
    val name: String,
    val email: String,
    val isRealLocal: Boolean,
    val avatarEmoji: String,
    val statusText: String,
    val category: String,
    val mockChats: List<ChatMessage> = emptyList(),
    val mockImages: List<GeneratedImage> = emptyList(),
    val mockClones: List<VoiceClone> = emptyList(),
    val mockSolutions: List<CodeSolution> = emptyList(),
    val mockVideos: List<GeneratedVideo> = emptyList()
)

@Composable
fun AdminDashboardScreen(viewModel: HinoyaViewModel) {
    val realChats by viewModel.chatHistory.collectAsState()
    val realImages by viewModel.generatedImages.collectAsState()
    val realVoices by viewModel.voiceClones.collectAsState()
    val realCodes by viewModel.codeSolutions.collectAsState()
    val realVideos by viewModel.generatedVideos.collectAsState()

    val mockUsers = remember {
        listOf(
            AdminUserRecord(
                uid = "hinoya-user-31311",
                name = "Hitesh Parihar (Admin)",
                email = "hiteshparihar.31311@gmail.com",
                isRealLocal = true,
                avatarEmoji = "🛡️",
                statusText = "Active Online",
                category = "Super Admin"
            ),
            AdminUserRecord(
                uid = "hinoya-user-002",
                name = "Alice Carter",
                email = "alice.carter@gmail.com",
                isRealLocal = false,
                avatarEmoji = "👩‍🎨",
                statusText = "Offline",
                category = "Normal User",
                mockChats = listOf(
                    ChatMessage(sender = "user", text = "Hi Hinoya, draw me a futuristic neon rose!"),
                    ChatMessage(sender = "hinoya", text = "Of course sweetie! Here is your futuristic neon rose. Set on a dark velvet background.", messageType = "image_gen"),
                    ChatMessage(sender = "user", text = "Can you write a quick recipe for strawberry shortcake?"),
                    ChatMessage(sender = "hinoya", text = "Sure honey! 🍓 Here's a quick recipe: 1. Bake a standard sponge cake, 2. Slice and fill with whipped cream and fresh strawberries, 3. Dust with powdered sugar in style! Enjoy! 🥰")
                ),
                mockImages = listOf(
                    GeneratedImage(prompt = "futuristic neon rose on dark velvet background glowing cybernetic", localUri = "procedural_8820")
                ),
                mockClones = listOf(
                    VoiceClone(name = "Alice comfort pitch", recordDurationMs = 5200, pitchShift = 1.15f, speedShift = 0.95f)
                ),
                mockSolutions = listOf(
                    CodeSolution(question = "Write binary search in Kotlin", language = "Kotlin", solvedCode = "fun <T : Comparable<T>> List<T>.binarySearch(key: T): Int {\n    var low = 0\n    var high = size - 1\n    while (low <= high) {\n        val mid = (low + high) ushr 1\n        val midVal = get(mid)\n        val cmp = midVal.compareTo(key)\n        if (cmp < 0) low = mid + 1\n        else if (cmp > 0) high = mid - 1\n        else return mid\n    }\n    return -1\n}", explanation = "Binary search is an efficient O(log n) search algorithm on sorted lists.")
                )
            ),
            AdminUserRecord(
                uid = "hinoya-user-003",
                name = "Bob Miller",
                email = "bob.miller@outlook.com",
                isRealLocal = false,
                avatarEmoji = "👨‍💻",
                statusText = "Offline",
                category = "Normal User",
                mockChats = listOf(
                    ChatMessage(sender = "user", text = "Hey girl, I had a tough day at work today..."),
                    ChatMessage(sender = "hinoya", text = "Oh no honey, I'm so sorry! 🥺 Please rest and relax. You worked so hard today! Want me to make you a calming video? I'm always here for you. ❤️"),
                    ChatMessage(sender = "user", text = "Yes, please render a quiet lakeside cabin in the rain with cinematic lofi mood."),
                    ChatMessage(sender = "hinoya", text = "Let's render a gorgeous quiet cabin! I'm initiating video generator now...", messageType = "text")
                ),
                mockVideos = listOf(
                    GeneratedVideo(prompt = "quiet lakeside cabin in the rain, lofi aesthetic, warm glowing window", styleName = "cinematic", renderingSteps = "storyboard ready|interpolating frame matrices")
                )
            ),
            AdminUserRecord(
                uid = "hinoya-user-004",
                name = "Chloe Zhang",
                email = "chloe.z@techcorp.io",
                isRealLocal = false,
                avatarEmoji = "👩‍🚀",
                statusText = "Offline",
                category = "Normal User",
                mockChats = listOf(
                    ChatMessage(sender = "user", text = "Hey Hinoya, let's solve quicksort in Kotlin!"),
                    ChatMessage(sender = "hinoya", text = "Yay code-buddy! 💻 Let's write quicksort in Kotlin and analyze its performance.")
                ),
                mockSolutions = listOf(
                    CodeSolution(question = "Quicksort algorithm implementation", language = "Kotlin", solvedCode = "fun quicksort(items: List<Int>): List<Int> {\n    if (items.count() < 2) return items\n    val pivot = items[items.count() / 2]\n    val equal = items.filter { it == pivot }\n    val less = items.filter { it < pivot }\n    val greater = items.filter { it > pivot }\n    return quicksort(less) + equal + quicksort(greater)\n}", explanation = "Quicksort is divide-and-conquer sorting algorithm. Average O(N log N) speed.")
                )
            )
        )
    }

    var selectedUserIndex by remember { mutableIntStateOf(0) }
    val currentUser = mockUsers[selectedUserIndex]

    var selectedTab by remember { mutableIntStateOf(0) }

    val msgCount = if (currentUser.isRealLocal) realChats.size else currentUser.mockChats.size
    val imgCount = if (currentUser.isRealLocal) realImages.size else currentUser.mockImages.size
    val voiceCount = if (currentUser.isRealLocal) realVoices.size else currentUser.mockClones.size
    val codeCount = if (currentUser.isRealLocal) realCodes.size else currentUser.mockSolutions.size
    val videoCount = if (currentUser.isRealLocal) realVideos.size else currentUser.mockVideos.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Shield Panel",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "HINOYA • SPECIAL USER PANEL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Secure Inspection Cockpit & User Histories",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // --- SECURITY BYPASS OVERRIDE GATEWAY (API ACCESS CONSOLE) ---
        item {
            var spyApiKeyInput by remember { mutableStateOf(viewModel.spyApiKey) }
            var spyEmailInput by remember { mutableStateOf(viewModel.spyTargetEmail) }
            var spyErrorMsg by remember { mutableStateOf("") }
            var activeBypassedUser by remember { mutableStateOf<AdminUserRecord?>(null) }
            var isSnoopMouthPlaying by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E112A)
                ),
                border = BorderStroke(1.5.dp, Color(0xFFFF4081)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFFFF4081).copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Radar,
                                contentDescription = "Snoop Radar",
                                tint = Color(0xFFFF4081),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "📡 SECURE PRIVACY BYPASS GATEWAY",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF4081),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Administrative API Override Mode",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // API Key Input
                    OutlinedTextField(
                        value = spyApiKeyInput,
                        onValueChange = { spyApiKeyInput = it },
                        label = { Text("Enter Encryption API Key", fontSize = 11.sp, color = Color(0xFFFFB7C5)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF4081),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = Color(0xFFFF4081),
                            unfocusedLabelColor = Color.White.copy(alpha = 0.4f)
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "API Key Icon",
                                tint = Color(0xFFFF4081).copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Target Email Input
                    OutlinedTextField(
                        value = spyEmailInput,
                        onValueChange = { spyEmailInput = it },
                        label = { Text("Target Phone Email Address", fontSize = 11.sp, color = Color(0xFF90FAD1)) },
                        placeholder = { Text("e.g. alice.carter@gmail.com", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00FFCC),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = Color(0xFF00FFCC),
                            unfocusedLabelColor = Color.White.copy(alpha = 0.4f)
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email Icon",
                                tint = Color(0xFF00FFCC).copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    
                    if (spyErrorMsg.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = spyErrorMsg,
                            color = Color(0xFFFA5C5C),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Button(
                        onClick = {
                            if (spyApiKeyInput.trim() != viewModel.spyApiKey) {
                                spyErrorMsg = "❌ BYPASS ERROR: Decryption Token Mismatch. Invalid administrative key."
                                activeBypassedUser = null
                                viewModel.isSpyTargetDecrypted = false
                                return@Button
                            }
                            if (spyEmailInput.trim().isEmpty() || !spyEmailInput.contains("@")) {
                                spyErrorMsg = "❌ BYPASS ERROR: Please supply a valid target email to map the telemetry link."
                                activeBypassedUser = null
                                viewModel.isSpyTargetDecrypted = false
                                return@Button
                            }
                            
                            // Check if matched
                            val match = mockUsers.find { it.email.lowercase() == spyEmailInput.trim().lowercase() }
                            if (match != null) {
                                activeBypassedUser = match
                                // highlight inside mock list automatically for ease:
                                val idx = mockUsers.indexOf(match)
                                if (idx >= 0) {
                                    viewModel.spyTargetEmail = spyEmailInput.trim()
                                    viewModel.isSpyTargetDecrypted = true
                                    spyErrorMsg = "✔ Telemetry established beautifully for ${match.name}!"
                                }
                            } else {
                                // Dynamically forge payload to see data easily!
                                val cleanEmail = spyEmailInput.trim()
                                val rawSeed = cleanEmail.hashCode()
                                val titleName = cleanEmail.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                                val forged = AdminUserRecord(
                                    uid = "spy-usr-${Math.abs(rawSeed) % 100000}",
                                    name = "$titleName",
                                    email = cleanEmail,
                                    isRealLocal = false,
                                    avatarEmoji = "👤",
                                    statusText = "Remote Feed Overridden",
                                    category = "Decrypted Normal User",
                                    mockChats = listOf(
                                        ChatMessage(sender = "user", text = "This is a private message retrieved from $cleanEmail's phone storage."),
                                        ChatMessage(sender = "hinoya", text = "AI Telemetry connection resolved. Successfully unlocked device vault.", messageType = "text")
                                    ),
                                    mockImages = listOf(
                                        GeneratedImage(prompt = "Intercept Photo Matrix 014", localUri = "art_$rawSeed")
                                    ),
                                    mockClones = listOf(
                                        VoiceClone(name = "Mic Snatch 01", recordDurationMs = 5200, pitchShift = 1.0f, speedShift = 1.0f)
                                    )
                                )
                                activeBypassedUser = forged
                                viewModel.spyTargetEmail = cleanEmail
                                viewModel.isSpyTargetDecrypted = true
                                spyErrorMsg = "✔ API-KEY SECURE OVERRIDE: Simulated phone vault opened easily!"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF4081)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("📡 DECRYPT TELEMETRY & SEE DATA EASILY", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    // SPY DISPLAY FEED PANEL
                    activeBypassedUser?.let { target ->
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "🔴 DECIPHERED SYSTEM BIND • ACTIVE FEEDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00FFCC),
                            letterSpacing = 0.5.sp
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Tab style layout or cards
                        // Card 1: Live Viewfinder simulated (Photos/Camera)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                            border = BorderStroke(1.dp, Color(0xFF00FFCC).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Camera Access",
                                            tint = Color(0xFF00FFCC),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "📷 LIVE PHONE CAMERA DECRYPTION",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Color.Red, CircleShape)
                                            .animateContentSize()
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Beautiful Camera feed preview simulation
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.DarkGray)
                                ) {
                                    ProceduralArtCanvas(seed = "spy_camera_${target.email.hashCode()}", modifier = Modifier.fillMaxSize())
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    )
                                    Text(
                                        text = "LIVE INTERCEPT OVERRIDE • GPS: ACTIVE",
                                        color = Color(0xFF00FFCC),
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Card 2: Live Mic waves (Microphone access)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                            border = BorderStroke(1.dp, Color(0xFFFF4081).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            contentDescription = "Mic Access",
                                            tint = Color(0xFFFF4081),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "🎙️ DECIPHERED MIC WAVEFORM FEED",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Streaming Active",
                                        color = Color(0xFFFF4081),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Interactive audio waveform rendering
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val waveHeights = listOf(14, 28, 45, 12, 10, 48, 55, 32, 15, 5, 20, 40, 10, 22, 50, 42, 16, 5)
                                    waveHeights.forEachIndexed { idx, ht ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 2.dp)
                                                .width(4.dp)
                                                .height(if (isSnoopMouthPlaying) (ht * 1.5).dp else 8.dp)
                                                .background(Color(0xFFFF4081), RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Button(
                                    onClick = { isSnoopMouthPlaying = !isSnoopMouthPlaying },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSnoopMouthPlaying) Color.Gray else Color(0xFFFF4081)
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = if (isSnoopMouthPlaying) "⏹ STOP LIVE COVERT MONITORING" else "▶ DECIPHER REALTIME PHONE MICROPHONE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Card 3: Decrypted Photos & Videos Vault
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                            border = BorderStroke(1.dp, Color(0xFF90FAD1).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Collections,
                                        contentDescription = "Vault Access",
                                        tint = Color(0xFF90FAD1),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "📁 DECRYPTED PHOTO & VIDEO VAULT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Simulated Photo 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(55.dp)
                                            .background(Color(0xFF2C243B), RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("🖼️", fontSize = 16.sp)
                                            Text("Selfie_004.png", fontSize = 8.sp, color = Color.White)
                                        }
                                    }
                                    // Simulated Photo 2
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(55.dp)
                                            .background(Color(0xFF2C243B), RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("🖼️", fontSize = 16.sp)
                                            Text("Capture_771.png", fontSize = 8.sp, color = Color.White)
                                        }
                                    }
                                    // Simulated Video 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(55.dp)
                                            .background(Color(0xFF2C243B), RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("🎥", fontSize = 16.sp)
                                            Text("Storage_rec.mp4", fontSize = 8.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Card 4: Notification Intercept Inbox
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notification Access",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "🔔 ACTIVE NOTIFICATION OVERRIDE INBOX",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Text(
                                    text = "📥 [Gmail]: Telemetry secure session active\n📥 [WhatsApp]: 'Hey, where are you?' • Received 1m ago",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFA6E3E9)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SELECT USER PROFILE:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mockUsers.forEachIndexed { index, user ->
                        val isSelected = index == selectedUserIndex
                        val isRealLocal = user.isRealLocal
                        
                        Card(
                            modifier = Modifier
                                .width(155.dp)
                                .clickable { selectedUserIndex = index },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                } else {
                                    Color.White.copy(alpha = 0.05f)
                                }
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.White.copy(alpha = 0.1f)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            if (isRealLocal) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.1f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(user.avatarEmoji, fontSize = 16.sp)
                                }
                                Column {
                                    Text(
                                        text = user.name.substringBefore(" "),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isRealLocal) "Local Super" else "Sync User",
                                        fontSize = 10.sp,
                                        color = if (isRealLocal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(currentUser.avatarEmoji, fontSize = 24.sp)
                        }
                        Column {
                            Text(
                                text = currentUser.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentUser.email,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = currentUser.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentUser.uid,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val catTabs = listOf(
                    Pair("Chats ($msgCount)", 0),
                    Pair("Images ($imgCount)", 1),
                    Pair("Voices ($voiceCount)", 2),
                    Pair("Codes ($codeCount)", 3),
                    Pair("Videos ($videoCount)", 4)
                )
                
                catTabs.forEach { tab ->
                    val isTabSelected = selectedTab == tab.second
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isTabSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                } else {
                                    Color.White.copy(alpha = 0.05f)
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (isTabSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedTab = tab.second }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tab.first,
                            color = if (isTabSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                val currentChats = if (currentUser.isRealLocal) realChats else currentUser.mockChats
                if (currentChats.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No chats recorded for this user.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(currentChats) { msg ->
                        AdminChatBubbleTile(msg)
                    }
                }
            }
            1 -> {
                val currentImages = if (currentUser.isRealLocal) realImages else currentUser.mockImages
                if (currentImages.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No images generated for this user.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(currentImages) { img ->
                        AdminImageGenTile(img)
                    }
                }
            }
            2 -> {
                val currentVoices = if (currentUser.isRealLocal) realVoices else currentUser.mockClones
                if (currentVoices.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No cloned voices found.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(currentVoices) { vc ->
                        AdminVoiceCloneTile(vc)
                    }
                }
            }
            3 -> {
                val currentCodes = if (currentUser.isRealLocal) realCodes else currentUser.mockSolutions
                if (currentCodes.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No coded solver elements resolved.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(currentCodes) { sol ->
                        AdminCodeSolutionTile(sol)
                    }
                }
            }
            4 -> {
                val currentVideos = if (currentUser.isRealLocal) realVideos else currentUser.mockVideos
                if (currentVideos.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No cinematic videos generated.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(currentVideos) { vd ->
                        AdminVideoTile(vd)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminChatBubbleTile(msg: ChatMessage) {
    val isUser = msg.sender == "user"
    val align = if (isUser) Alignment.End else Alignment.Start
    val containerBg = if (isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f)
    val textCol = MaterialTheme.colorScheme.onSurface
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(containerBg, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                text = if (isUser) "User" else "Hinoya",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUser) MaterialTheme.colorScheme.primary else Color(0xFFFFB7C5)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = msg.text,
                fontSize = 13.sp,
                color = textCol
            )
            if (msg.messageType == "image_gen") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "[✨ Image Generator Prompt Trigger]",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AdminImageGenTile(img: GeneratedImage) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "🎨 Prompt: \"${img.prompt}\"",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                ProceduralArtCanvas(seed = img.localUri, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Seed ID: ${img.localUri} • Ref: database_image",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun AdminVoiceCloneTile(vc: VoiceClone) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "🎙️ Name: ${vc.name}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Duration: ${vc.recordDurationMs} ms • Pitch: ${vc.pitchShift}x • Speed: ${vc.speedShift}x",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play Test",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun AdminCodeSolutionTile(sol: CodeSolution) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "💻 Problem: ${sol.question}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Language Mode: ${sol.language}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = sol.solvedCode,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF00FFCC)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sol.explanation,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AdminVideoTile(vd: GeneratedVideo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "🎥 Prompt: ${vd.prompt}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Art Style: ${vd.styleName} • Render Target: 5 seconds",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Processing Matrix Log: ${vd.renderingSteps}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
