package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalStrings
import com.example.ui.components.TVMegaLogoMark
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.tvFocusBorder
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    prefsLoaded: Boolean,
    onboardingCompleted: Boolean,
    profileCreated: Boolean,
    onNavigateNext: (toOnboarding: Boolean, toEnterName: Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(600))
    }
    LaunchedEffect(prefsLoaded, onboardingCompleted, profileCreated) {
        if (prefsLoaded) {
            delay(1300)
            when {
                !onboardingCompleted -> onNavigateNext(true, false)
                !profileCreated -> onNavigateNext(false, true)
                else -> onNavigateNext(false, false)
            }
        } else {
            // Safety fallback: never leave the user stuck on splash screen
            delay(2800)
            onNavigateNext(!onboardingCompleted, onboardingCompleted && !profileCreated)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.img_onboarding_cinema_1797894860481),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TVMegaCrimson.copy(alpha = 0.22f), ObsidianBg.copy(alpha = 0.92f)),
                    ),
                ),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
        ) {
            TVMegaLogoMark(iconSize = 68.dp, showWordmark = false)
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "TV",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TVMegaCrimson,
                )
                Text(
                    text = "Mega",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(36.dp))
            CircularProgressIndicator(
                color = TVMegaCrimson,
                trackColor = ObsidianSurfaceVariant,
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
fun OnboardingPart1Screen(
    onContinue: () -> Unit,
    onSkip: () -> Unit,
) {
    val strings = LocalStrings.current
    OnboardingScaffold(
        stepIndex = 0,
        imageRes = R.drawable.img_onboarding_cinema_1797894860481,
        title = strings.onb1Title,
        body = strings.onb1Body,
        topEndAction = {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .height(48.dp)
                    .tvFocusBorder(RoundedCornerShape(10.dp))
                    .testTag("onboarding_skip_button"),
            ) {
                Text(strings.skip, color = TextSecondary, style = MaterialTheme.typography.labelLarge)
            }
        },
        extraContent = {},
        primaryLabel = strings.continueBtn,
        onPrimaryClick = onContinue,
        secondaryLabel = null,
        onSecondaryClick = null,
    )
}

@Composable
fun OnboardingPart2Screen(
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val categories = listOf(
        Triple(Icons.Default.Movie, strings.onb2Movies, TVMegaCrimson),
        Triple(Icons.Default.Tv, strings.onb2Series, TVMegaAmber),
        Triple(Icons.Default.LiveTv, strings.onb2Live, Color(0xFF38BDF8)),
        Triple(Icons.Default.MusicNote, strings.onb2Music, Color(0xFFA855F7)),
    )
    OnboardingScaffold(
        stepIndex = 1,
        imageRes = R.drawable.img_onboarding_categories_1797894861819,
        title = strings.onb2Title,
        body = strings.onb2Body,
        extraContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                categories.forEach { (icon, label, accent) ->
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        },
        primaryLabel = strings.continueBtn,
        onPrimaryClick = onContinue,
        secondaryLabel = strings.back,
        onSecondaryClick = onBack,
    )
}

@Composable
fun OnboardingPart3Screen(
    onGetStarted: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val features: List<Pair<ImageVector, String>> = listOf(
        Icons.Default.AutoAwesome to strings.onb3FeatRecs,
        Icons.Default.Bookmark to strings.onb3FeatWatchlist,
        Icons.Default.History to strings.onb3FeatHistory,
        Icons.Default.Language to strings.onb3FeatLang,
        Icons.Default.Devices to strings.onb3FeatDevices,
    )
    OnboardingScaffold(
        stepIndex = 2,
        imageRes = R.drawable.img_onboarding_personal_1797894861846,
        title = strings.onb3Title,
        body = strings.onb3Body,
        extraContent = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                features.forEach { (icon, label) ->
                    Surface(
                        color = ObsidianSurfaceVariant.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(0.75.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(icon, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(19.dp))
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        },
        primaryLabel = strings.getStarted,
        onPrimaryClick = onGetStarted,
        secondaryLabel = strings.back,
        onSecondaryClick = onBack,
    )
}

@Composable
private fun OnboardingScaffold(
    stepIndex: Int,
    imageRes: Int,
    title: String,
    body: String,
    extraContent: @Composable () -> Unit,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String?,
    onSecondaryClick: (() -> Unit)?,
    topEndAction: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        0f to ObsidianBg.copy(alpha = 0.45f),
                        0.65f to ObsidianBg.copy(alpha = 0.72f),
                        1f to ObsidianBg,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TVMegaLogoMark(iconSize = 26.dp, showWordmark = true)
                topEndAction?.invoke()
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Spacer(modifier = Modifier.height(160.dp))
                Box(modifier = Modifier.widthIn(max = 560.dp)) {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        extraContent()
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Progress dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (i == stepIndex) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (i == stepIndex) TVMegaCrimson else ObsidianBorder),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (secondaryLabel != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .height(52.dp)
                            .weight(0.42f)
                            .tvFocusBorder(RoundedCornerShape(14.dp))
                            .testTag("onboarding_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(secondaryLabel, color = TextPrimary)
                    }
                }
                Button(
                    onClick = onPrimaryClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TVMegaCrimson,
                        contentColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(1f)
                        .tvFocusBorder(RoundedCornerShape(14.dp))
                        .testTag("onboarding_primary_button"),
                ) {
                    Text(primaryLabel, style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun EnterNameScreen(
    initialName: String = "",
    initialUsername: String = "",
    initialAvatarIndex: Int = 0,
    onContinue: (name: String, username: String, avatarIndex: Int) -> Unit,
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(initialUsername) }
    var selectedAvatar by remember { mutableIntStateOf(initialAvatarIndex) }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TVMegaLogoMark(iconSize = 30.dp)
            Spacer(modifier = Modifier.height(28.dp))
            UserAvatarBadge(
                avatarIndex = selectedAvatar,
                size = 86.dp,
                selected = true,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = strings.enterNameTitle,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.enterNameSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (showError && it.isNotBlank()) showError = false
                },
                label = { Text(strings.fullNameLabel) },
                placeholder = { Text(strings.fullNameHint, color = TextTertiary) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(strings.nameRequiredError, color = TVMegaCrimson) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TVMegaCrimson,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianSurfaceVariant,
                    unfocusedContainerColor = ObsidianSurfaceVariant,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(strings.usernameLabel) },
                placeholder = { Text(strings.usernameHint, color = TextTertiary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TVMegaAmber,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianSurfaceVariant,
                    unfocusedContainerColor = ObsidianSurfaceVariant,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_username_input"),
            )

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = strings.chooseAvatarLabel,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                (0 until 4).forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .tvFocusBorder(CircleShape)
                            .clickable { selectedAvatar = idx }
                            .focusable()
                            .testTag("avatar_option_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarBadge(
                            avatarIndex = idx,
                            size = 56.dp,
                            selected = selectedAvatar == idx,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                (4 until 8).forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .tvFocusBorder(CircleShape)
                            .clickable { selectedAvatar = idx }
                            .focusable()
                            .testTag("avatar_option_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarBadge(
                            avatarIndex = idx,
                            size = 56.dp,
                            selected = selectedAvatar == idx,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        showError = true
                    } else {
                        onContinue(name.trim(), username.trim(), selectedAvatar)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TVMegaCrimson,
                    contentColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .tvFocusBorder(RoundedCornerShape(14.dp))
                    .testTag("profile_continue_button"),
            ) {
                Text(strings.continueBtn, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
