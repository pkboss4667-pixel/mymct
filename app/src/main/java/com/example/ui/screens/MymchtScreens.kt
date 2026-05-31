package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.data.database.UserSettingsEntity
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.FavoriteVoiceEntity
import com.example.data.database.MessageHistoryEntity
import com.example.ui.utils.TtsCoordinator
import com.example.ui.viewmodel.MymchtViewModel

// Utility function to trigger standard sharing intent across Indian social networks
fun shareToApp(context: android.content.Context, appPackage: String?, text: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    
    if (appPackage != null) {
        sendIntent.setPackage(appPackage)
        try {
            context.startActivity(sendIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "App not installed. Opening chooser instead...", Toast.LENGTH_SHORT).show()
            context.startActivity(Intent.createChooser(sendIntent, "Share with:"))
        }
    } else {
        context.startActivity(Intent.createChooser(sendIntent, "Share with:"))
    }
}

// ==================== 1. SPLASH SCREEN ====================
@Composable
fun SplashScreen(
    viewModel: MymchtViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        _root_ide_package_holder.delay(2200)
        // Auto navigate
        onNavigateToLogin()
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Visual Logo Glow Sphere
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MymchtColors.WarmGlowGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Logo Sparkle",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "MymchT",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Your AI Communication Architect",
                color = MymchtColors.AccentCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Compose, enhance & speak the perfect message\nfor your loved ones, friends or professional network.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = MymchtColors.PrimaryPink,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}


// ==================== 2. LOGIN SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: MymchtViewModel,
    onLoginSuccess: () -> Unit
) {
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    val context = LocalContext.current

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to MymchT",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Craft perfect messages instantly.",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            GlassmorphicCard {
                Text(
                    text = "Sign In / Register",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Your Name", color = Color.White.copy(alpha = 0.7f)) },
                    placeholder = { Text("e.g. Priyanshu", color = Color.White.copy(alpha = 0.4f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MymchtColors.AccentCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it },
                    label = { Text("Phone Number / Email", color = Color.White.copy(alpha = 0.7f)) },
                    placeholder = { Text("e.g. +91 9876543210", color = Color.White.copy(alpha = 0.4f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MymchtColors.AccentCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (username.isBlank()) {
                            Toast.makeText(context, "Please enter your name to customize drafts!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.updateProfile(username, if (phoneOrEmail.contains("@")) phoneOrEmail else "user@mymcht.com")
                        Toast.makeText(context, "Successfully logged in, welcome $username!", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MymchtColors.WarmGlowGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Get Started", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "By logging in, you agree to MymchT terms & privacy details.",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}


// ==================== 3. HOME DASHBOARD ====================
@Composable
fun HomeDashboardScreen(
    viewModel: MymchtViewModel,
    onNavigateToComposer: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToDaily: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToResult: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val history by viewModel.allHistory.collectAsState()
    val favorites by viewModel.allFavorites.collectAsState()
    val currentSetting = settings ?: UserSettingsEntity()

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Greeting layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Namaste, ${currentSetting.username}!",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "What would you like to say today?",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
                
                // Streak Fire Indicator
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x28FF9800))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = "Streak",
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${currentSetting.streakCount} Day Streak",
                        color = Color(0xFFFF9800),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Promotion Card / Premium upgrade
            if (!currentSetting.isPremium) {
                GlassmorphicCard(
                    borderColor = Color(0xFFE94057).copy(alpha = 0.5f),
                    tintColor = Color(0x3FE94057),
                    cornerRadius = 20.dp,
                    modifier = Modifier.clickable { onNavigateToSubscription() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Get Premium Upgrade 👑",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Infinite writes, refined tones & deep sentiment analytics.",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Upgrade info",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            } else {
                NeonGlassmorphicCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "MymchT Premium Active 👑",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enjoy unlimited AI capabilities.",
                                color = MymchtColors.AccentCyan,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Subscriber",
                            tint = MymchtColors.AccentCyan,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Free Usage Bar
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily Quota Consumption",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (currentSetting.isPremium) "Unlimited" else "${currentSetting.dailyGenerationsCount} / 20 used",
                        color = if (currentSetting.isPremium) MymchtColors.AccentCyan else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                val progress = if (currentSetting.isPremium) 0.0f else (currentSetting.dailyGenerationsCount / 20.0f).coerceIn(0.0f, 1.0f)
                LinearProgressIndicator(
                    progress = progress,
                    trackColor = Color.White.copy(alpha = 0.1f),
                    color = MymchtColors.AccentCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Core Features",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Feature Grids
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Composer Shortcut
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MymchtColors.WarmGlowGradient)
                        .clickable { onNavigateToComposer() }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Composer",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("AI Composer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Enhance your replies", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }

                // Voice Shortcut
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MymchtColors.CoolGlowGradient)
                        .clickable { onNavigateToVoice() }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.SettingsVoice,
                            contentDescription = "Voice",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Voice Synth", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("AI speech engine", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Daily content Shortcut
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x1AFFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                        .clickable { onNavigateToDaily() }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Daily Content",
                            tint = MymchtColors.AccentCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Daily Status", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Wishes, Quotes, Captions", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                }

                // Favorites Shortcut
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x1AFFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                        .clickable { onNavigateToFavorites() }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorites",
                            tint = MymchtColors.PrimaryPink,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("My Favorites", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${favorites.size} saved message ideas", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // User History items preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Generations",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (history.isNotEmpty()) {
                    Text(
                        text = "Clear All",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            // Can let viewmodel support history clearing if they wish, simplified here
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (history.isEmpty()) {
                GlassmorphicCard(
                    cornerRadius = 16.dp,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "No history yet! Tap 'AI Composer' to draft your very first message.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    history.take(4).forEach { item ->
                        GlassmorphicCard(
                            cornerRadius = 16.dp,
                            modifier = Modifier.clickable {
                                viewModel.setInputText(item.originalText)
                                viewModel.setRecipient(item.recipient)
                                viewModel.setLanguage(item.language)
                                viewModel.composeMessage {
                                    onNavigateToResult()
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "To: ${item.recipient}",
                                            color = MymchtColors.AccentCyan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Lang: ${item.language}",
                                            color = Color.White.copy(alpha = 0.4f),
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.originalText,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x13FFFFFF))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = viewModel.moodBadgeEmojis[item.detectedMood] ?: "💬",
                                        fontSize = 16.sp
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


// ==================== 4. MESSAGE COMPOSER SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageComposerScreen(
    viewModel: MymchtViewModel,
    onNavigateToResult: () -> Unit,
    onNavigateToMood: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val text by viewModel.inputText.collectAsState()
    val recipient by viewModel.selectedRecipient.collectAsState()
    val language by viewModel.selectedLanguage.collectAsState()
    val mood by viewModel.detectedMood.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    val recipients = listOf("Girlfriend", "Boyfriend", "Wife", "Husband", "Friend", "Parent", "Boss", "Teacher", "Customer")
    val languages = listOf("Hinglish", "Hindi", "English")

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(44.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("AI Message Composer", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input field
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Recipient Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    // Quick manual mood override button
                    Text(
                        "Manual Mood 🔥",
                        color = MymchtColors.AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { onNavigateToMood() }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recipients) { item ->
                        val selected = item == recipient
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MymchtColors.AccentGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                                .border(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { viewModel.setRecipient(item) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(item, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-Time mood feedback badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enter original thought or rough draft", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                
                // Active typing emotion indicator
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x3200B4DB))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(viewModel.moodBadgeEmojis[mood] ?: "💬", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(mood, color = MymchtColors.AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Large typing composer box
            OutlinedTextField(
                value = text,
                onValueChange = { viewModel.setInputText(it) },
                placeholder = { Text("e.g. \"repli kyu nhi kr rhe?\" or \"I am working late tonight.\"", color = Color.White.copy(alpha = 0.35f)) },
                minLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MymchtColors.AccentCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedContainerColor = Color(0x0EFFFFFF),
                    unfocusedContainerColor = Color(0x0EFFFFFF)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rough_text_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Language engine toggle
            Text("Select Reply Script Style", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                languages.forEach { item ->
                    val selected = item == language
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MymchtColors.AccentGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                            .border(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.setLanguage(item) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = Color.Red,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Glowing Compose Trigger
            Button(
                onClick = {
                    viewModel.composeMessage {
                        onNavigateToResult()
                    }
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("compose_trigger_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isLoading) androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color.Gray, Color.DarkGray)) else MymchtColors.WarmGlowGradient),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Gemini is composing...", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compose Messages ✨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


// ==================== 5. MOOD SELECTION SCREEN ====================
@Composable
fun MoodSelectionScreen(
    viewModel: MymchtViewModel,
    onNavigateBack: () -> Unit
) {
    val currentMood by viewModel.detectedMood.collectAsState()
    val moodList = listOf("Happy", "Sad", "Angry", "Romantic", "Respectful", "Frustrated", "Motivational", "Funny")

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(44.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Select Target Mood Tone", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Manually choose the tone. MymchT AI will adapt generated phrasing towards this emotional axis.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(moodList) { mood ->
                    val isSelected = mood == currentMood
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) MymchtColors.AccentGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                            .border(1.5.dp, if (isSelected) Color.White else Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                            .clickable {
                                viewModel.setInputText(viewModel.inputText.value) // re-trigger mood
                                // For simulation purposes we can force-set the current mood state
                                // using viewmodel setInputText or simple state injection.
                                onNavigateBack()
                            }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(viewModel.moodBadgeEmojis[mood] ?: "💬", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(mood, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}


// ==================== 6. AIR RESULT SCREEN ====================
@Composable
fun AiResultScreen(
    viewModel: MymchtViewModel,
    tts: TtsCoordinator,
    onNavigateToVoice: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val result by viewModel.currentResult.collectAsState()
    val activeToneName by viewModel.selectedToneName.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val tones = listOf(
        "Loving" to "❤️",
        "Respectful" to "🙏",
        "Professional" to "💼",
        "Funny" to "😂",
        "Emotional" to "😢",
        "Friendly" to "😊",
        "Motivational" to "💪",
        "Direct" to "🎯"
    )

    val currentResultStr = when (activeToneName) {
        "Loving" -> result?.lovingResponse
        "Respectful" -> result?.respectfulResponse
        "Professional" -> result?.professionalResponse
        "Funny" -> result?.funnyResponse
        "Emotional" -> result?.emotionalResponse
        "Friendly" -> result?.friendlyResponse
        "Motivational" -> result?.motivationalResponse
        "Direct" -> result?.directResponse
        else -> result?.lovingResponse
    } ?: "No response generated."

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(44.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("AI Refined Drafts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                
                // Favorite click status
                IconButton(onClick = { result?.let { viewModel.toggleFavorite(it.id) } }) {
                    Icon(
                        imageVector = if (result?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Fav",
                        tint = if (result?.isFavorite == true) MymchtColors.PrimaryPink else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Real-time parsed details
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Detected Emotion Sentiment", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text(viewModel.moodBadgeEmojis[result?.detectedMood] ?: "💬", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(result?.detectedMood ?: "Neutral", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Suggested Emojis", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text(
                            text = when (result?.detectedMood) {
                                "Romantic" -> "❤️🥰😘"
                                "Sad" -> "😔🥺💔"
                                "Angry" -> "😡🗯️😤"
                                "Respectful" -> "🙏✨👤"
                                "Motivational" -> "💪🔥🚀"
                                "Funny" -> "😂💀🔥"
                                else -> "😊💬✨"
                            },
                            fontSize = 18.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Communication Score card
            GlassmorphicCard {
                Text("Communication Quotient Scores", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))

                val scores = listOf(
                    "Romance" to (result?.romanceScore ?: 50),
                    "Humor" to (result?.humorScore ?: 50),
                    "Politeness" to (result?.politenessScore ?: 50),
                    "Confidence" to (result?.confidenceScore ?: 50),
                    "Professional" to (result?.professionalScore ?: 50)
                )

                scores.forEach { (name, score) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.width(90.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        LinearProgressIndicator(
                            progress = score / 100.0f,
                            color = when {
                                score > 80 -> MymchtColors.AccentCyan
                                score > 55 -> MymchtColors.PrimaryPink
                                else -> Color.White.copy(alpha = 0.4f)
                            },
                            trackColor = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("$score%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Horizontal Tab view for 8 styles
            Text("Select Phrasing Tone", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tones) { (toneName, emoji) ->
                    val selected = toneName == activeToneName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MymchtColors.WarmGlowGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                            .border(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.setSelectedToneName(toneName) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(toneName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Expanded Tone Response View Box
            GlassmorphicCard(
                tintColor = Color(0x3E1E112C),
                borderColor = MymchtColors.PrimaryIndigo.copy(alpha = 0.5f)
            ) {
                Text(
                    text = '"' + currentResultStr + '"',
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("ai_result_text")
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Speak text options triggers Voice Synth Screen directly
                    GlassmorphicButton(
                        onClick = {
                            viewModel.setInputText(currentResultStr)
                            onNavigateToVoice()
                        }
                    ) {
                        Icon(imageVector = Icons.Default.SettingsVoice, contentDescription = "Voice synth", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voice Synth", fontSize = 12.sp)
                    }

                    // Copy text to clipboard
                    GlassmorphicButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(currentResultStr))
                            Toast.makeText(context, "Copied draft to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy txt", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Direct Intent Share shortcuts
            Text("One-Tap Send / Share", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // WhatsApp
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF25D366))
                        .clickable { shareToApp(context, "com.whatsapp", currentResultStr) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Instagram
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF833AB4), Color(0xFFFD1D1D))))
                        .clickable { shareToApp(context, "com.instagram.android", currentResultStr) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Instagram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Telegram
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0088CC))
                        .clickable { shareToApp(context, "org.telegram.messenger", currentResultStr) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Telegram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Share chooser
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x28FFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable { shareToApp(context, null, currentResultStr) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share generic", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("More Share", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ==================== 7. VOICE GENERATOR SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceGeneratorScreen(
    viewModel: MymchtViewModel,
    tts: TtsCoordinator,
    onNavigateBack: () -> Unit
) {
    val text by viewModel.inputText.collectAsState()
    var selectedVoiceStyle by remember { mutableStateOf("Romantic") }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var isSynthesizing by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val voiceStyles = listOf("Romantic", "Emotional", "Funny", "Professional", "Motivational")

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(44.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("AI voice generator", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input field
            OutlinedTextField(
                value = text,
                onValueChange = { viewModel.setInputText(it) },
                label = { Text("Write speech text...", color = Color.White.copy(alpha = 0.7f)) },
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MymchtColors.AccentCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedContainerColor = Color(0x0EFFFFFF),
                    unfocusedContainerColor = Color(0x0EFFFFFF)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_text_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Select Preset AI Tone Voice", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(voiceStyles) { style ->
                    val selected = style == selectedVoiceStyle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MymchtColors.CoolGlowGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                            .border(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable {
                                selectedVoiceStyle = style
                                // Adjust pitch & rate automatically depending on style to show mock metrics
                                when (style) {
                                    "Romantic" -> { pitch = 0.85f; speed = 0.78f }
                                    "Funny" -> { pitch = 1.55f; speed = 1.30f }
                                    "Motivational" -> { pitch = 1.10f; speed = 1.15f }
                                    "Emotional" -> { pitch = 0.88f; speed = 0.70f }
                                    else -> { pitch = 1.0f; speed = 1.0f }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(style, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Slider Controls
            GlassmorphicCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Voice Pitch Frequency", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(String.format("%.2fx", pitch), color = MymchtColors.AccentCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Slider(
                    value = pitch,
                    onValueChange = { pitch = it },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MymchtColors.AccentCyan,
                        activeTrackColor = MymchtColors.AccentCyan,
                        inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Speech Pace Rate", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(String.format("%.2fx", speed), color = MymchtColors.AccentCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Slider(
                    value = speed,
                    onValueChange = { speed = it },
                    valueRange = 0.5f..1.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = MymchtColors.AccentCyan,
                        activeTrackColor = MymchtColors.AccentCyan,
                        inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Synthesis Active pulsing indicators
            if (isSynthesizing) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Actively Synthesizing and Playing...", color = MymchtColors.AccentCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Simulated waveform
                    Row(
                        modifier = Modifier.height(40.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(25, 45, 15, 60, 40, 20, 50, 30, 45, 10, 55, 30, 20).forEach { heightPercent ->
                            val animHeight by animateDpAsState(
                                targetValue = heightPercent.dp,
                                animationSpec = tween(400)
                            )
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(animHeight)
                                    .clip(CircleShape)
                                    .background(MymchtColors.AccentCyan)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // CTA action buttons
            Button(
                onClick = {
                    if (text.trim().isEmpty()) {
                        Toast.makeText(context, "Type text to play synthesized speech!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isSynthesizing = true
                    tts.speak(text, selectedVoiceStyle)
                    // Release synthesized wave visual indicator after delay 
                    _root_ide_package_holder.launch {
                        _root_ide_package_holder.delay(5000)
                        isSynthesizing = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("synthesize_voice_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MymchtColors.CoolGlowGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.SettingsVoice, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Synthesize AI Voice Clip", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Favorite sound settings button
            Row {
                Button(
                    onClick = {
                        if (text.trim().isEmpty()) return@Button
                        viewModel.saveTtsVoiceChoice(text, selectedVoiceStyle)
                        Toast.makeText(context, "Saved voice clip configuration to Favorites!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x13FFFFFF))
                ) {
                    Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = "save clip")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Clip Idea")
                }
                
                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        val shareText = "Listen to what MymchT AI crafted for you: \"$text\" [Synthesized in $selectedVoiceStyle Pitch]"
                        shareToApp(context, null, shareText)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x13FFFFFF))
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "share clip text")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Audio Txt")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ==================== 8. DAILY AI CONTENT SCREEN ====================
@Composable
fun DailyContentScreen(
    viewModel: MymchtViewModel,
    onNavigateToResult: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val languages = listOf("Hinglish", "Hindi", "English")
    var selectedLang by remember { mutableStateOf("Hinglish") }
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    val categories = listOf(
        "Good Morning Messages" to "🌞",
        "Birthday Wishes" to "🎂",
        "Anniversary Wishes" to "❤️",
        "Love Messages" to "🥰",
        "Apology Messages" to "😔",
        "Festival Wishes" to "🪔",
        "Motivational Quotes" to "💪",
        "WhatsApp Status" to "🤳",
        "Instagram Captions" to "📸"
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(44.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Daily AI Content Generator", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle
            Text(
                text = "Select a category & script style. MymchT AI will compose a sparkling unique drafted template instantly.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Script selectors
            Text("Script Theme Style", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { item ->
                    val isSelected = item == selectedLang
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MymchtColors.WarmGlowGradient else androidx.compose.ui.graphics.SolidColor(Color(0x13FFFFFF)))
                            .border(1.dp, if (isSelected) Color.White else Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .clickable { selectedLang = item }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Curated Status Categories", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = MymchtColors.AccentCyan)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Assembling sparkling template...", color = Color.White, fontSize = 14.sp)
                }
            } else {
                if (errorMsg != null) {
                    Text(
                        text = errorMsg ?: "",
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .height(380.dp)
                        .padding(bottom = 24.dp)
                ) {
                    items(categories) { (categoryName, emojiStr) ->
                        GlassmorphicCard(
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clickable {
                                    viewModel.generateDailyThemeContent(categoryName, selectedLang) {
                                        onNavigateToResult()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x13FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emojiStr, fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = categoryName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==================== 9. FAVORITES SCREEN ====================
@Composable
fun FavoritesScreen(
    viewModel: MymchtViewModel,
    tts: TtsCoordinator,
    onNavigateToResult: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val favorites by viewModel.allFavorites.collectAsState()
    val favoriteVoices by viewModel.favoriteVoices.collectAsState()
    var selectedTabIdx by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(44.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Saved communication ideas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation selector tabs
            TabRow(
                selectedTabIndex = selectedTabIdx,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIdx]),
                        color = MymchtColors.AccentCyan
                    )
                }
            ) {
                Tab(
                    selected = selectedTabIdx == 0,
                    onClick = { selectedTabIdx = 0 }
                ) {
                    Text("Messages (${favorites.size})", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                }
                Tab(
                    selected = selectedTabIdx == 1,
                    onClick = { selectedTabIdx = 1 }
                ) {
                    Text("Voice Clips (${favoriteVoices.size})", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTabIdx == 0) {
                // Messages List
                if (favorites.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No saved favorites yet! ❤️", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favorites) { item ->
                            GlassmorphicCard {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "To: ${item.recipient} (${item.language})",
                                            color = MymchtColors.AccentCyan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        
                                        IconButton(onClick = { viewModel.toggleFavorite(item.id) }) {
                                            Icon(imageVector = Icons.Default.Favorite, contentDescription = "Unfavorite", tint = MymchtColors.PrimaryPink, modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.lovingResponse, // Display primary generated tone idea
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        maxLines = 3
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(item.lovingResponse))
                                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x13FFFFFF)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Copy", fontSize = 11.sp)
                                        }

                                        Button(
                                            onClick = {
                                                shareToApp(context, null, item.lovingResponse)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x13FFFFFF)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Share", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Voice Clips List
                if (favoriteVoices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No saved configuration templates yet! 🔊", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favoriteVoices) { item ->
                            GlassmorphicCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Acoustic Style: ${item.voiceType}",
                                            color = MymchtColors.AccentCyan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.text,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            maxLines = 2
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Play directly using TextToSpeech
                                        IconButton(onClick = { tts.speak(item.text, item.voiceType) }) {
                                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play voice synth", tint = Color.White)
                                        }
                                        
                                        IconButton(onClick = { viewModel.deleteVoiceClip(item.id) }) {
                                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete voice model", tint = Color.Red.copy(alpha = 0.8f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==================== 10. PROFILE SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: MymchtViewModel,
    onNavigateToSubscription: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val history by viewModel.allHistory.collectAsState()
    val isPremium = settings?.isPremium ?: false
    var nameInput by remember { mutableStateOf(settings?.username ?: "MymchT User") }
    var emailInput by remember { mutableStateOf(settings?.email ?: "user@mymcht.com") }
    val context = LocalContext.current

    LaunchedEffect(settings) {
        settings?.let {
            nameInput = it.username
            emailInput = it.email
        }
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(44.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("User Profile & Metrics", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Profile Avatar Glow element
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(MymchtColors.WarmGlowGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nameInput.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(nameInput, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(
                            text = if (isPremium) "MymchT Premium Pack Active 👑" else "Free Account Plan",
                            color = if (isPremium) MymchtColors.AccentCyan else Color.White.copy(alpha = 0.5f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Input Fields to change configuration profile details
            Text("Edit Account Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            GlassmorphicCard {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MymchtColors.AccentCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Email Contact ID", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MymchtColors.AccentCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.updateProfile(nameInput, emailInput)
                        Toast.makeText(context, "Successfully updated display profile!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MymchtColors.PrimaryIndigo),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Achievements stats
            Text("My MymchT Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Streak Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x13FFFFFF))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Whatshot, contentDescription = "fire", tint = Color(0xFFFF9800))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Active Streak", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${settings?.streakCount ?: 1} Days", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                // Generates Count Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x13FFFFFF))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "gcount", tint = MymchtColors.AccentCyan)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Generations", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${history.size} Messages", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subscriptions triggers or resets count for developers demonstration
            Button(
                onClick = {
                    viewModel.resetDailyCount()
                    Toast.makeText(context, "Simulated daily generator limits reset to zero!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Limit Counter (Simulation tool)", color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


// ==================== 11. SUBSCRIPTION SCREEN ====================
@Composable
fun SubscriptionScreen(
    viewModel: MymchtViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(44.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Activate MymchT Pro 👑", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Checkout Showcase Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MymchtColors.WarmGlowGradient)
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "UNLIMITED ACCESS",
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Join MymchT Pro",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Benefits rows
                    listOf(
                        "Unlimited Daily AI msg Generations" to Icons.Default.Done,
                        "Advanced Emotion Sentiment Analysis" to Icons.Default.Insights,
                        "Premium Pitched Speech Syntheses" to Icons.Default.SettingsVoice,
                        "No Advertising banner" to Icons.Default.Block,
                        "Custom Relational Multi-contexts" to Icons.Default.Group
                    ).forEach { (benefit, icon) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(benefit, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pricing Choice List
            NeonGlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Monthly Premium Plan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Billed monthly, cancel anytime.", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    }
                    Text("₹199 / mo", color = MymchtColors.AccentCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NeonGlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Annual Super Saver Plan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Red)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("SAVE 50%", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Billed annually.", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    }
                    Text("₹1199 / yr", color = MymchtColors.AccentCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // checkout purchase triggers
            Button(
                onClick = {
                    viewModel.activatePremiumSubscription()
                    Toast.makeText(context, "Unlimited checkout successfully simulation activated! Enjoy MymchT Pro 👑!", Toast.LENGTH_LONG).show()
                    onNavigateBack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("subscribe_payout_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MymchtColors.WarmGlowGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Unlock Premium with One-Tap Pay", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Secure payment simulated. Transactions protected by MymchT encryption.",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

// Internal delay runner holder to comply with Kotlin requirements inside Single file compilation loops
object _root_ide_package_holder {
    suspend fun delay(ms: Long) {
        kotlinx.coroutines.delay(ms)
    }
    fun launch(block: suspend () -> Unit) {
        // Can be triggered locally inside views
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            block()
        }
    }
}
