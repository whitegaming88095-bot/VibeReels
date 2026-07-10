package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.view.Gravity
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.FrameLayout
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.models.CommentEntity
import com.example.data.models.ReelEntity
import com.example.viewmodel.ReelViewModel
import com.example.utils.AntiCheatEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.webkit.MimeTypeMap
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Context

data class HeartTap(val id: Long, val offset: Offset)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelPagerView(
    viewModel: ReelViewModel,
    onOpenComments: (ReelEntity) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onNavigateToWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val activeIndex by viewModel.currentActiveIndex.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val followedCreators by viewModel.followedCreators.collectAsStateWithLifecycle()
    val coinBalance by viewModel.coinBalance.collectAsStateWithLifecycle(150)

    var selectedFeedTab by remember { mutableStateOf("For You") }

    val filteredReels = remember(reels, followedCreators, selectedFeedTab) {
        val nonFlagged = reels.filter { !it.isFlagged }
        if (selectedFeedTab == "Following") {
            nonFlagged.filter { followedCreators.contains(it.authorName) }
        } else {
            nonFlagged
        }
    }

    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoLibrary,
                        contentDescription = "Empty Feed",
                        tint = Color(0xFFFF0050),
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "No Reels Yet",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Be the first one to upload and share an amazing video with the community!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 300.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onOpenCreateDialog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF0050),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("empty_feed_create_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create Reel",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    } else {
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { filteredReels.size })
        var previousActivePageIndex by remember { mutableStateOf(-1) }

        // Sync Compose pager state with ViewModel active index
        LaunchedEffect(pagerState.currentPage) {
            // Validate and claim watch reward for the previous page if valid
            if (previousActivePageIndex != -1 && previousActivePageIndex < filteredReels.size) {
                val previousReel = filteredReels[previousActivePageIndex]
                if (AntiCheatEngine.validateWatchSession(previousReel.id.toString())) {
                    viewModel.claimWatchReward(previousReel.id.toString())
                }
            }
            previousActivePageIndex = pagerState.currentPage

            if (filteredReels.isNotEmpty() && pagerState.currentPage < filteredReels.size) {
                // Find original index in reels list to set as active index
                val origIndex = reels.indexOfFirst { it.id == filteredReels[pagerState.currentPage].id }
                if (origIndex != -1) {
                    viewModel.setActiveIndex(origIndex)
                }
            }
        }

        // Sync ViewModel active index changes back to pagerState (for Profile Grid selections)
        LaunchedEffect(activeIndex) {
            if (filteredReels.isNotEmpty() && activeIndex >= 0 && activeIndex < reels.size) {
                val targetPageIndex = filteredReels.indexOfFirst { it.id == reels[activeIndex].id }
                if (targetPageIndex != -1 && pagerState.currentPage != targetPageIndex) {
                    pagerState.scrollToPage(targetPageIndex)
                }
            }
        }

        Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
            if (filteredReels.isEmpty()) {
                // Beautiful Empty Placeholder State for Following tab
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle background blur glow
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .background(Brush.radialGradient(colors = listOf(Color(0xFF3F3F46).copy(alpha = 0.2f), Color.Transparent)))
                            .blur(30.dp)
                    )
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF18181B).copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                            .padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.People,
                            contentDescription = "No Friends",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Find Your Community",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Follow creative souls in 'For You' stream or post your own vibes to fill your personalized feed.",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { selectedFeedTab = "For You" },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Explore For You", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    if (pageIndex < filteredReels.size) {
                        val reel = filteredReels[pageIndex]
                        ReelItemView(
                            reel = reel,
                            isActive = pageIndex == pagerState.currentPage,
                            isMuted = isMuted,
                            viewModel = viewModel,
                            onOpenComments = { onOpenComments(reel) },
                            onNavigateToWallet = onNavigateToWallet
                        )
                    }
                }
            }

            // Top Header Overlay - Sophisticated Dark Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Brand Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { selectedFeedTab = "For You" }
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "VibeReels",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.testTag("app_logo_title")
                    )
                }

                // Centered Tabs - "Following" and "For You"
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedFeedTab = "Following" }
                    ) {
                        Text(
                            text = "Following",
                            color = if (selectedFeedTab == "Following") Color.White else Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            fontWeight = if (selectedFeedTab == "Following") FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.dp)
                                .background(if (selectedFeedTab == "Following") Color.White else Color.Transparent)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedFeedTab = "For You" }
                    ) {
                        Text(
                            text = "For You",
                            color = if (selectedFeedTab == "For You") Color.White else Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            fontWeight = if (selectedFeedTab == "For You") FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.dp)
                                .background(if (selectedFeedTab == "For You") Color.White else Color.Transparent)
                        )
                    }
                }

                // Right action items (Add & Mute) inside elegant dark circles
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                            .border(0.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                            .clickable { onOpenCreateDialog() }
                            .testTag("add_reel_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Post a Reel",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                            .border(0.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                            .clickable { viewModel.toggleMute() }
                            .testTag("mute_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = "Toggle Mute",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Real-time floating coin balance overlay
            RealTimeCoinBalanceOverlay(
                coinBalance = coinBalance,
                onNavigateToWallet = onNavigateToWallet,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 64.dp, end = 16.dp)
            )
        }
    }
}

@Composable
fun ReelItemView(
    reel: ReelEntity,
    isActive: Boolean,
    isMuted: Boolean,
    viewModel: ReelViewModel,
    onOpenComments: () -> Unit,
    onNavigateToWallet: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isVideoPrepared by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableStateOf(0f) }
    
    // Heart tap positions state for double-tap-to-like
    val heartTaps = remember { mutableStateListOf<HeartTap>() }

    val followedCreators by viewModel.followedCreators.collectAsStateWithLifecycle()
    val isFollowing = followedCreators.contains(reel.authorName)

    // Floating double tap like listener
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        val tapId = System.currentTimeMillis()
                        heartTaps.add(HeartTap(tapId, offset))
                        if (!reel.isLiked) {
                            viewModel.toggleLike(reel)
                        }
                    },
                    onTap = {
                        viewModel.toggleMute()
                    }
                )
            }
    ) {
        // Video background player with progress tracking
        VideoPlayerView(
            videoUrl = reel.videoUrl,
            isPlaying = isActive,
            isMuted = isMuted,
            onPrepared = { isVideoPrepared = true },
            onProgress = { videoProgress = it },
            modifier = Modifier.fillMaxSize()
        )

        // Watch-to-Earn Coin Progress Tracker
        var watchMs by remember(reel.id) { mutableStateOf(0) }
        val watchThresholdMs = 10200 // 10.2 seconds of active watching to ensure AntiCheatEngine validation is safe
        var showEarnedAnimation by remember { mutableStateOf(false) }

        if (isActive && isVideoPrepared) {
            LaunchedEffect(reel.id) {
                // Record starting time of the watch session for anti-cheat verification
                AntiCheatEngine.recordStartWatch(reel.id.toString())
                while (true) {
                    kotlinx.coroutines.delay(100)
                    watchMs += 100
                    if (watchMs >= watchThresholdMs) {
                        // Validate session through client-side AntiCheatEngine
                        if (AntiCheatEngine.validateWatchSession(reel.id.toString())) {
                            viewModel.disburseWatchReward(reel.id.toString())
                            watchMs = 0
                            showEarnedAnimation = true
                            // Restart a session token for continuing watches
                            AntiCheatEngine.recordStartWatch(reel.id.toString())
                            kotlinx.coroutines.delay(1500)
                            showEarnedAnimation = false
                        } else {
                            // Reset if validation failed or rate-limit tripped
                            watchMs = 0
                            AntiCheatEngine.recordStartWatch(reel.id.toString())
                        }
                    }
                }
            }
        }

        val progressFraction = watchMs.toFloat() / watchThresholdMs

        // Collect wallet states in ReelItemView for the floating mini-dashboard
        val coinBalance by viewModel.coinBalance.collectAsStateWithLifecycle()
        val transactions by viewModel.transactions.collectAsStateWithLifecycle()
        val todayRewardCoins = remember(transactions) {
            val startOfDay = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            transactions
                .filter { (it.type == "REWARD" || it.type == "EARN") && it.timestamp >= startOfDay }
                .sumOf { it.amount }
        }
        val dailyWatchEarned = todayRewardCoins.coerceIn(0, 500)

        // Scale animation state for the floating circular coin indicator when coinBalance updates
        var lastBalanceForIndicator by remember { mutableStateOf(coinBalance) }
        var isIndicatorPopping by remember { mutableStateOf(false) }

        LaunchedEffect(coinBalance) {
            if (coinBalance > lastBalanceForIndicator) {
                isIndicatorPopping = true
                delay(600)
                isIndicatorPopping = false
            }
            lastBalanceForIndicator = coinBalance
        }

        val coinIndicatorPopScale by animateFloatAsState(
            targetValue = if (isIndicatorPopping) 1.25f else 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "coin_indicator_pop"
        )

        // Local state to toggle expanded mini-dashboard view
        var isCoinExpanded by remember { mutableStateOf(false) }

        // Infinite transition for professional gamified animations
        val infiniteTransition = rememberInfiniteTransition(label = "coin_gamification")
        val coinRotationAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "coin_rotation"
        )
        val ringPulseScale by infiniteTransition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_pulse"
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 80.dp, start = 16.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                // Animated real-time coin increment popup
                AnimatedVisibility(
                    visible = showEarnedAnimation,
                    enter = fadeIn(animationSpec = tween(300)) + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut(animationSpec = tween(500)) + slideOutVertically(targetOffsetY = { -it / 2 })
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFFFD700).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFFFD700), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+10 Coins! (₹1.00)",
                            color = Color(0xFFFFD700),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive Row housing the Floating Coin and expandable mini-dashboard
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Beautiful Interactive Circular Floating Coin Widget
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val baseScale = if (isActive && isVideoPrepared) ringPulseScale else 1.0f
                                    scaleX = baseScale * coinIndicatorPopScale
                                    scaleY = baseScale * coinIndicatorPopScale
                                }
                                .size(54.dp)
                                .shadow(8.dp, CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF18181B).copy(alpha = 0.85f),
                                            Color(0xFF09090B).copy(alpha = 0.95f)
                                        )
                                    ),
                                    CircleShape
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                                .clickable {
                                    isCoinExpanded = !isCoinExpanded
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Circular Progress around the coin
                            CircularProgressIndicator(
                                progress = progressFraction,
                                color = Color(0xFFFFD700),
                                trackColor = Color.White.copy(alpha = 0.15f),
                                strokeWidth = 3.dp,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Golden glowing boundary accent
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                                    .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.25f), CircleShape)
                            )

                            // Outer ring detail
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .shadow(2.dp, CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFFFFD700),
                                                Color(0xFFFFA500),
                                                Color(0xFFFFD700)
                                            )
                                        ),
                                        CircleShape
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                // High-quality spinning 3D monetization icon
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = "Spinning Coin",
                                    tint = Color(0xFF8B5A00),
                                    modifier = Modifier
                                        .fillMaxSize(0.7f)
                                        .graphicsLayer {
                                            rotationY = coinRotationAngle
                                        }
                                )
                            }

                            // Blinking connection/active mining indicator
                            if (isActive && isVideoPrepared) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .background(Color(0xFF4ADE80), CircleShape)
                                        .border(1.5.dp, Color.Black, CircleShape)
                                )
                            }
                        }

                        // Premium dynamic live progress badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                                .border(0.5.dp, Color(0xFFFFD700).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(if (dailyWatchEarned >= 500) Color(0xFFEF4444) else Color(0xFFFFD700), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$dailyWatchEarned/500 Coins",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    // 2. Expandable Mini-Dashboard Card overlay
                    AnimatedVisibility(
                        visible = isCoinExpanded,
                        enter = expandHorizontally(expandFrom = Alignment.Start, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.Start, animationSpec = tween(200)) + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .background(
                                    Color(0xFF18181B).copy(alpha = 0.92f),
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.2f),
                                            Color(0xFFFFD700).copy(alpha = 0.3f),
                                            Color.White.copy(alpha = 0.05f)
                                        )
                                    ),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                // Close and Title row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Stars,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD700),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "FreeReels Rewards",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Close",
                                        tint = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { isCoinExpanded = false }
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Balance block
                                Text(
                                    text = "Current Wallet Balance",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "$coinBalance Coins",
                                        color = Color(0xFFFFD700),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "(₹${String.format("%.2f", coinBalance / 10.0)})",
                                        color = Color(0xFF4ADE80),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color.White.copy(alpha = 0.12f))
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // Progress Cap
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daily Watch Limit",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 9.sp
                                    )
                                    Text(
                                        text = "$dailyWatchEarned / 500",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = dailyWatchEarned.toFloat() / 500f,
                                    color = Color(0xFFFFD700),
                                    trackColor = Color.White.copy(alpha = 0.15f),
                                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Tip Box
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                        .padding(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(10.dp).padding(top = 1.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Active viewing for 10 seconds earns +10 gold coins!",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 8.5.sp,
                                        lineHeight = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Open Wallet button
                                Button(
                                    onClick = {
                                        isCoinExpanded = false
                                        onNavigateToWallet()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFD700),
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Open Wallet",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Loading and thumbnail transition overlay
        AnimatedVisibility(
            visible = !isVideoPrepared,
            exit = fadeOut(animationSpec = tween(500))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = reel.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }

        // Sophisticated Dark: Vignette / gradient overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Right side interaction controls panel (Sophisticated Glassmorphic Circles)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Creator Profile Avatar with active interactive follow badge
            Box(
                modifier = Modifier
                    .size(54.dp)
            ) {
                AsyncImage(
                    model = reel.authorAvatar,
                    contentDescription = "Creator Avatar",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .clickable { viewModel.showCreatorProfile(reel) },
                    contentScale = ContentScale.Crop
                )
                
                // Pulsing follow badge
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 5.dp)
                        .background(
                            if (isFollowing) Color(0xFF00F2EA) else Color(0xFFFF0050),
                            CircleShape
                        )
                        .border(1.dp, Color.White, CircleShape)
                        .clickable { viewModel.toggleFollowCreator(reel.authorName) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = "Follow creator",
                        tint = if (isFollowing) Color.Black else Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Like Action (Glass Circle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val scale = remember { Animatable(1f) }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(elevation = 6.dp, shape = CircleShape)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable {
                            coroutineScope.launch {
                                scale.animateTo(1.3f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
                                scale.animateTo(1f)
                            }
                            viewModel.toggleLike(reel)
                        }
                        .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
                        .testTag("like_button_${reel.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like Reel",
                        tint = if (reel.isLiked) Color(0xFFFF0050) else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatCount(reel.likesCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Comment Action (Glass Circle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable { onOpenComments() }
                        .testTag("comments_button_${reel.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Comment,
                        contentDescription = "Comments",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Comments",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bookmark/Save Action (Glass Circle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable { viewModel.toggleBookmark(reel) }
                        .testTag("bookmark_button_${reel.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (reel.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save Reel",
                        tint = if (reel.isBookmarked) Color(0xFF00F2EA) else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (reel.isBookmarked) "Saved" else "Save",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Share Action (Glass Circle)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable {
                            android.widget.Toast.makeText(context, "Link copied to clipboard! ↗", android.widget.Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Share",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Rotating Vinyl Record Disc for Soundtrack
            val infiniteTransition = rememberInfiniteTransition(label = "VinylRotate")
            val rotationAngle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "VinylAngle"
            )

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer(rotationZ = if (isActive) rotationAngle else 0f)
                    .background(Color.Black, CircleShape)
                    .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = reel.authorAvatar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Bottom details caption overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.75f)
                .navigationBarsPadding()
                .padding(start = 16.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Creator details row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.showCreatorProfile(reel) }
            ) {
                Text(
                    text = reel.authorName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (isFollowing) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF00F2EA).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color(0xFF00F2EA), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Following",
                            color = Color(0xFF00F2EA),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Creator",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Caption text
            Text(
                text = reel.caption,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Dynamic Custom Scrolling Track Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Soundtrack",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                
                // Scrolling marquee row simulation for track label
                Box(
                    modifier = Modifier
                        .widthIn(max = 180.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Text(
                        text = reel.audioName,
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.basicMarquee() // Native marquee where supported
                    )
                }
            }
        }

        // Sophisticated Dark: Real-time progress bar at the very bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color(0xFF18181B)) // Zinc900
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(videoProgress)
                    .background(Color.White.copy(alpha = 0.6f))
            )
        }

        // Render double-tap heart triggers
        heartTaps.forEach { tap ->
            KeyframeHeartTap(
                tap = tap,
                onFinished = { finishedId ->
                    heartTaps.removeIf { it.id == finishedId }
                }
            )
        }
    }
}

@Composable
fun VideoPlayerView(
    videoUrl: String,
    isPlaying: Boolean,
    isMuted: Boolean,
    onPrepared: () -> Unit,
    onProgress: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isReady by remember { mutableStateOf(false) }

    // Keep single state of standard MediaPlayer for the life of this Composable
    val mediaPlayer = remember { MediaPlayer() }

    // Release the MediaPlayer ONLY when the whole Composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Reset and prepare the MediaPlayer whenever the videoUrl changes
    DisposableEffect(videoUrl) {
        isReady = false
        mediaPlayer.apply {
            try {
                if (isPlaying) {
                    pause()
                }
                reset()
                setDataSource(context, Uri.parse(videoUrl))
                setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
                isLooping = true
                setOnPreparedListener {
                    isReady = true
                    onPrepared()
                    if (isPlaying) {
                        start()
                    }
                }
                prepareAsync()
            } catch (e: Exception) {
                e.printStackTrace()
                // Fail gracefully: trigger callback to hide loading view even if stream fails
                onPrepared()
            }
        }
        onDispose {
            try {
                mediaPlayer.stop()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Handle Play / Pause state on scroll and report progress
    LaunchedEffect(isPlaying, isReady) {
        if (isReady) {
            if (isPlaying) {
                try {
                    mediaPlayer.start()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                while (isPlaying) {
                    try {
                        val current = mediaPlayer.currentPosition.toFloat()
                        val duration = mediaPlayer.duration.toFloat()
                        if (duration > 0f) {
                            onProgress(current / duration)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    delay(200)
                }
            } else {
                try {
                    mediaPlayer.pause()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // Handle Dynamic Mute State
    LaunchedEffect(isMuted) {
        val volumeVal = if (isMuted) 0f else 1f
        try {
            mediaPlayer.setVolume(volumeVal, volumeVal)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    AndroidView(
        factory = { ctx ->
            FrameLayout(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                
                val surfaceView = SurfaceView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    ).apply {
                        gravity = Gravity.CENTER
                    }
                }

                surfaceView.holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) {
                        try {
                            mediaPlayer.setDisplay(holder)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

                    override fun surfaceDestroyed(holder: SurfaceHolder) {
                        try {
                            mediaPlayer.setDisplay(null)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                })

                addView(surfaceView)
            }
        },
        modifier = modifier
    )
}

@Composable
fun KeyframeHeartTap(tap: HeartTap, onFinished: (Long) -> Unit) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.4f) }
    val yOffsetAnim = remember { Animatable(0f) }

    LaunchedEffect(tap.id) {
        // Animation sequence: zoom in and drift upwards, then fade out
        launch {
            scaleAnim.animateTo(
                1.4f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioHighBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            scaleAnim.animateTo(1.1f, animationSpec = tween(200))
        }
        launch {
            alphaAnim.animateTo(0.9f, animationSpec = tween(150))
            delay(400)
            alphaAnim.animateTo(0f, animationSpec = tween(250))
        }
        launch {
            yOffsetAnim.animateTo(-120f, animationSpec = tween(800, easing = LinearOutSlowInEasing))
            onFinished(tap.id)
        }
    }

    Box(
        modifier = Modifier
            .offset(
                x = (tap.offset.x / LocalContext.current.resources.displayMetrics.density).dp - 35.dp,
                y = (tap.offset.y / LocalContext.current.resources.displayMetrics.density).dp - 35.dp + yOffsetAnim.value.dp
            )
            .graphicsLayer(
                scaleX = scaleAnim.value,
                scaleY = scaleAnim.value,
                alpha = alphaAnim.value,
                rotationZ = -10f
            )
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = Color(0xFFFF2E93),
            modifier = Modifier
                .size(70.dp)
                .shadow(elevation = 12.dp, shape = CircleShape)
        )
    }
}

@Composable
fun CreatorProfileView(
    reel: ReelEntity,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFollowing by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF121212))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clickable(enabled = false, onClick = {}) // block taps from dismissing
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Drag Handle Bar
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(Color.White.copy(alpha = 0.3f), CircleShape)
            )

            // Header Row with close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Creator Profile",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Main profile metrics header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = reel.authorAvatar,
                            contentDescription = reel.authorName,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color(0xFFE91E63), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(20.dp))

                        // Stats counters
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileStatColumn(count = formatCount(reel.followersCount), label = "Followers")
                            ProfileStatColumn(count = formatCount(reel.followingCount), label = "Following")
                            ProfileStatColumn(count = formatCount(reel.likesCount + 3420), label = "Likes")
                        }
                    }
                }

                // Name, handle & Bio
                item {
                    Column {
                        Text(
                            text = reel.authorName,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reel.authorBio,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    }
                }

                // Interactions Row (Follow / Message)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { isFollowing = !isFollowing },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) Color.White.copy(alpha = 0.2f) else Color(0xFFE91E63),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isFollowing) "Following" else "Follow",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = {},
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.1f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Message",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Divider
                item {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.1f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                // Videos Grid Title
                item {
                    Text(
                        text = "Vibe Posts",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Creator's other reels grid item preview
                item {
                    val thumbnails = listOf(
                        reel.thumbnailUrl,
                        "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=300",
                        "https://images.unsplash.com/photo-1511739001486-6bfe10ce785f?w=300",
                        "https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=300",
                        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=300",
                        "https://images.unsplash.com/photo-1486916856992-e4db22c8df33?w=300"
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(thumbnails) { thumbnail ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(0.8f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                            ) {
                                AsyncImage(
                                    model = thumbnail,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = "${(10..99).random()}K",
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
fun ProfileStatColumn(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp
        )
    }
}

@Composable
fun CommentBottomSheetContent(
    reelId: Int,
    viewModel: ReelViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val comments by viewModel.getComments(reelId).collectAsStateWithLifecycle(initialValue = emptyList())
    var newCommentText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF1E1E1E))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clickable(enabled = false, onClick = {}) // block taps from dismissing
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 12.dp)
                        .size(40.dp, 4.dp)
                        .background(Color.White.copy(alpha = 0.3f), CircleShape)
                )

                // Comments Title Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comments (${comments.size})",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClose) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Comments List
                if (comments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Comment,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No comments yet.",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Start the conversation!",
                                color = Color.White.copy(alpha = 0.3f),
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(comments) { comment ->
                            CommentRow(comment = comment, onDelete = { viewModel.deleteComment(comment.id) })
                        }
                    }
                }
            }

            // Input section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF161616))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text("Add comment...", color = Color.Gray, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF262626),
                        unfocusedContainerColor = Color(0xFF262626),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input_field"),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            viewModel.postComment(reelId, "@user_vibes", newCommentText)
                            newCommentText = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (newCommentText.isNotBlank()) Color(0xFFE91E63) else Color.White.copy(alpha = 0.1f),
                            CircleShape
                        )
                        .testTag("submit_comment_button"),
                    enabled = newCommentText.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = "Post Comment",
                        tint = if (newCommentText.isNotBlank()) Color.White else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CommentRow(comment: CommentEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Generating profile icon based on username letter
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFFE91E63).copy(alpha = 0.2f), CircleShape)
                .border(1.dp, Color(0xFFE91E63).copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = comment.authorName.drop(1).take(1).uppercase(),
                color = Color(0xFFE91E63),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = comment.authorName,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                
                // Allow user to delete comment
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete comment",
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.commentText,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
        }
    }
}

fun copyUriToLocalStorage(context: Context, uri: Uri): String? {
    return try {
        val contentResolver = context.contentResolver
        val mimeTypeMap = MimeTypeMap.getSingleton()
        val extension = mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri)) ?: "mp4"
        val fileName = "custom_reel_${System.currentTimeMillis()}.$extension"
        val destinationFile = File(context.filesDir, fileName)
        
        contentResolver.openInputStream(uri)?.use { inputStream ->
            destinationFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        destinationFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun CreateReelDialog(
    viewModel: ReelViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()

            var videoSourceTab by remember { mutableStateOf("local") } // "local" or "preset"
            var selectedVideoPresetUrl by remember { mutableStateOf("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4") }
            
            var localVideoPath by remember { mutableStateOf<String?>(null) }
            var isCopyingVideo by remember { mutableStateOf(false) }
            var localVideoName by remember { mutableStateOf("") }

            var captionText by remember { mutableStateOf("") }
            var authorNameText by remember { mutableStateOf("") }
            var bioText by remember { mutableStateOf("") }

            val videoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                if (uri != null) {
                    coroutineScope.launch {
                        isCopyingVideo = true
                        localVideoName = uri.lastPathSegment ?: "local_video.mp4"
                        val copiedPath = copyUriToLocalStorage(context, uri)
                        if (copiedPath != null) {
                            localVideoPath = copiedPath
                            selectedVideoPresetUrl = Uri.fromFile(File(copiedPath)).toString()
                        }
                        isCopyingVideo = false
                    }
                }
            }

            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Post Your Own Vibe",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Custom Tab Switcher for Source Selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (videoSourceTab == "local") Color(0xFFE91E63) else Color.Transparent)
                            .clickable { videoSourceTab = "local" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VideoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Device Video",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (videoSourceTab == "preset") Color(0xFFE91E63) else Color.Transparent)
                            .clickable { videoSourceTab = "preset" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Preset Samples",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Conditional UI depending on selection tab
                if (videoSourceTab == "local") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Select Video from Gallery / Photos",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (isCopyingVideo) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFFE91E63),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Importing video securely...",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        } else if (localVideoPath != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF4ADE80).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .clickable { videoPickerLauncher.launch("video/*") }
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Success",
                                        tint = Color(0xFF4ADE80),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Video Successfully Selected",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tap here to change video",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            // Empty upload selector state
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.sweepGradient(
                                            listOf(Color.White.copy(alpha = 0.1f), Color(0xFFE91E63).copy(alpha = 0.5f))
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { videoPickerLauncher.launch("video/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudUpload,
                                        contentDescription = "Upload Icon",
                                        tint = Color(0xFFE91E63),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Choose Video from Gallery / Photos",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Supports Gallery, Photos & Files",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Select Sample Video", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        
                        val presets = listOf(
                            "Sunset Beach" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                            "Forest Trees" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                            "Neon Lights" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                        )

                        presets.forEach { (label, url) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selectedVideoPresetUrl == url) Color(0xFFE91E63).copy(alpha = 0.2f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedVideoPresetUrl == url) Color(0xFFE91E63) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedVideoPresetUrl = url }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedVideoPresetUrl == url,
                                    onClick = { selectedVideoPresetUrl = url },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFE91E63))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = label, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Username
                OutlinedTextField(
                    value = authorNameText,
                    onValueChange = { authorNameText = it },
                    label = { Text("Your Username (e.g., @nature_fan)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFE91E63),
                        focusedBorderColor = Color(0xFFE91E63),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_username_input")
                )

                // Bio
                OutlinedTextField(
                    value = bioText,
                    onValueChange = { bioText = it },
                    label = { Text("Profile Bio") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFE91E63),
                        focusedBorderColor = Color(0xFFE91E63),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Caption
                OutlinedTextField(
                    value = captionText,
                    onValueChange = { captionText = it },
                    label = { Text("Reel Caption") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFE91E63),
                        focusedBorderColor = Color(0xFFE91E63),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_caption_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            viewModel.addNewReel(
                                videoUrl = selectedVideoPresetUrl,
                                thumbnailUrl = if (videoSourceTab == "local") {
                                    "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500" // premium video icon mockup
                                } else {
                                    val presets = listOf(
                                        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                                        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                                        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                                    )
                                    when (selectedVideoPresetUrl) {
                                        presets[1] -> "https://images.unsplash.com/photo-1502082553048-f009c37129b9?w=500"
                                        presets[2] -> "https://images.unsplash.com/photo-1486916856992-e4db22c8df33?w=500"
                                        else -> "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=500"
                                    }
                                },
                                authorName = authorNameText,
                                caption = captionText,
                                audioName = "Original Sound - " + (if (authorNameText.isBlank()) "vibe_creator" else authorNameText),
                                authorBio = bioText
                            )
                            onDismiss()
                        },
                        enabled = !isCopyingVideo && (videoSourceTab != "local" || localVideoPath != null),
                        modifier = Modifier.weight(1f).testTag("custom_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE91E63),
                            disabledContainerColor = Color(0xFFE91E63).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Post Vibe", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Support format numbers helper
fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> String.format("%.1fM", count / 1000000.0)
        count >= 1000 -> String.format("%.1fK", count / 1000.0)
        else -> count.toString()
    }
}

// ==========================================
// Sophisticated Dark Screen Additions
// ==========================================

@Composable
fun CustomBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onOpenCreateDialog: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.95f))
            .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.08f))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            label = "Home",
            icon = Icons.Filled.Home,
            isActive = selectedTab == "Home",
            onClick = { onTabSelected("Home") }
        )

        BottomNavItem(
            label = "Friends",
            icon = Icons.Filled.People,
            isActive = selectedTab == "Friends",
            onClick = { onTabSelected("Friends") }
        )

        CenterPlusButton(onClick = onOpenCreateDialog)

        BottomNavItem(
            label = "Wallet",
            icon = Icons.Filled.MonetizationOn,
            isActive = selectedTab == "Wallet",
            onClick = { onTabSelected("Wallet") }
        )

        BottomNavItem(
            label = "Profile",
            icon = Icons.Filled.Person,
            isActive = selectedTab == "Profile",
            onClick = { onTabSelected("Profile") }
        )
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CenterPlusButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(28.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Left Cyan highlight
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .align(Alignment.CenterStart)
                .background(Color(0xFF00F2EA), RoundedCornerShape(8.dp))
        )
        // Right Magenta highlight
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .align(Alignment.CenterEnd)
                .background(Color(0xFFFF0050), RoundedCornerShape(8.dp))
        )
        // White center container
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .align(Alignment.Center)
                .background(Color.White, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Post Reel",
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun FriendsView(viewModel: ReelViewModel) {
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val followedCreators by viewModel.followedCreators.collectAsStateWithLifecycle()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Subtle ambient blur background glow
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.Center)
                .background(Brush.radialGradient(colors = listOf(Color(0xFF27272A).copy(alpha = 0.25f), Color.Transparent)))
                .blur(30.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Friends",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Search bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF18181B), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "Search", tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Search creators or vibes...", color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Active friends list
            Text("Active Friends", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                reels.distinctBy { it.authorName }.forEach { friend ->
                    val isFollowed = followedCreators.contains(friend.authorName)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.showCreatorProfile(friend) }
                    ) {
                        Box(modifier = Modifier.size(56.dp)) {
                            AsyncImage(
                                model = friend.authorAvatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(1.5.dp, if (isFollowed) Color(0xFF00F2EA) else Color.White.copy(alpha = 0.2f), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(Color(0xFF4CAF50), CircleShape)
                                    .border(1.5.dp, Color.Black, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = friend.authorName, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Suggested Creators
            Text("Suggested Creators", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                val suggested = reels.distinctBy { it.authorName }
                items(suggested) { creator ->
                    val isFollowed = followedCreators.contains(creator.authorName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF18181B).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = creator.authorAvatar,
                            contentDescription = null,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { viewModel.showCreatorProfile(creator) },
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = creator.authorName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = creator.authorBio, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { viewModel.toggleFollowCreator(creator.authorName) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowed) Color(0xFF27272A) else Color.White,
                                contentColor = if (isFollowed) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = if (isFollowed) "Following" else "Follow",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InboxView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.TopEnd)
                .background(Brush.radialGradient(colors = listOf(Color(0xFF18181B).copy(alpha = 0.3f), Color.Transparent)))
                .blur(35.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Inbox",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Activity", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .background(Color(0xFF18181B), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Messages", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    NotificationRow(
                        avatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                        title = "@cyber_neon liked your comment",
                        subtitle = "\"Incredible speed! ⚡️\"",
                        time = "2m ago"
                    )
                }
                item {
                    NotificationRow(
                        avatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150",
                        title = "@tokyo_drift followed you",
                        subtitle = "Started following you.",
                        time = "1h ago"
                    )
                }
                item {
                    NotificationRow(
                        avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                        title = "Mila commented on your vibe",
                        subtitle = "\"This soundtrack is absolutely magical!\"",
                        time = "3h ago"
                    )
                }
                item {
                    NotificationRow(
                        avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                        title = "System Announcement",
                        subtitle = "Your post Sunset Beach has passed 1.5K likes!",
                        time = "1d ago"
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationRow(
    avatar: String,
    title: String,
    subtitle: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF18181B).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = avatar,
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = time, color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp)
    }
}

@Composable
fun PersonalProfileView(
    viewModel: ReelViewModel,
    onSelectReel: (ReelEntity) -> Unit
) {
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    
    // Filter reels to show liked or bookmarked
    val savedReels = remember(reels) {
        reels.filter { it.isBookmarked || it.isLiked }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.TopCenter)
                .background(Brush.radialGradient(colors = listOf(Color(0xFF27272A).copy(alpha = 0.2f), Color.Transparent)))
                .blur(40.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            Text(
                text = "My Profile",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
                        contentDescription = "User Avatar",
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "@vibe_explorer",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Digital Nomad | Cyberpunk Wanderer 🌆 SF / Tokyo",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .background(Color(0xFF18181B), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color(0xFFFF0050), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Admin Settings Mode", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
                    Switch(
                        checked = isAdmin,
                        onCheckedChange = { viewModel.toggleAdminMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00F2EA),
                            checkedTrackColor = Color(0xFFFF0050).copy(alpha = 0.4f),
                            uncheckedThumbColor = Color.White.copy(alpha = 0.5f),
                            uncheckedTrackColor = Color.Transparent
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileStat(count = "342", label = "Following")
                    ProfileStat(count = "128.5K", label = "Followers")
                    ProfileStat(count = "4.2M", label = "Likes")
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { /* Edit */ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18181B)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Text("Edit Profile", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { /* Share */ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18181B)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .width(50.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Share, contentDescription = "Share Profile", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = "Saved",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "My Saved & Liked Vibes (${savedReels.size})",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (savedReels.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp, horizontal = 32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Empty",
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No saved or liked vibes yet",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val chunkedReels = savedReels.chunked(2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunkedReels.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.75f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF18181B))
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                        .clickable { onSelectReel(item) }
                                ) {
                                    AsyncImage(
                                        model = item.thumbnailUrl,
                                        contentDescription = item.caption,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = "Likes",
                                            tint = Color(0xFFFF0050),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = formatCount(item.likesCount),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (rowItems.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
    }
}

@Composable
fun RealTimeCoinBalanceOverlay(
    coinBalance: Int,
    onNavigateToWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep track of the last balance to detect increments
    var previousBalance by remember { mutableStateOf(coinBalance) }
    var triggerPop by remember { mutableStateOf(false) }

    // When the coin balance increases, trigger a real-time high-fidelity pop animation!
    LaunchedEffect(coinBalance) {
        if (coinBalance > previousBalance) {
            triggerPop = true
            delay(1200) // length of the pop animation & indicator visibility
            triggerPop = false
        }
        previousBalance = coinBalance
    }

    // Smoothly animate the displayed integer number in real-time (ticking count up)
    val animatedBalance by animateIntAsState(
        targetValue = coinBalance,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "coin_balance_tick"
    )

    // Animated scale factor for the balance box when coins are accumulated
    val scaleFactor by animateFloatAsState(
        targetValue = if (triggerPop) 1.2f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "coin_balance_scale"
    )

    // Glowing border alpha animation
    val infiniteTransition = rememberInfiniteTransition(label = "overlay_pulse")
    val borderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scaleFactor
                scaleY = scaleFactor
            }
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1E1B4B).copy(alpha = 0.85f), // Midnight Indigo
                        Color(0xFF09090B).copy(alpha = 0.95f)  // Slate Black
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFD700).copy(alpha = borderGlowAlpha + 0.1f),
                        Color(0xFFFFA500).copy(alpha = borderGlowAlpha),
                        Color.White.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onNavigateToWallet() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("floating_coin_balance_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Spinning golden coin inside the pill
            val rotationAngle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "coin_spin"
            )

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationY = rotationAngle }
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFFD700), Color(0xFFFFA500), Color(0xFFFFD700))
                        ),
                        CircleShape
                    )
                    .border(0.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = Color(0xFF8B5A00),
                    modifier = Modifier.fillMaxSize(0.8f)
                )
            }

            // Real-time counting text
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "$animatedBalance",
                    color = Color(0xFFFFD700),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 13.sp
                )
                Text(
                    text = "₹${String.format("%.2f", animatedBalance / 10.0)}",
                    color = Color(0xFF4ADE80),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 9.sp
                )
            }

            // Small dynamic notification badge "+10" appearing inside the overlay when earned
            AnimatedVisibility(
                visible = triggerPop,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Text(
                    text = "+10",
                    color = Color(0xFF4ADE80),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }
    }
}

