package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.ReelEntity
import com.example.ui.auth.AuthGateScreen
import com.example.ui.wallet.WalletView
import com.example.ui.admin.AdminDashboardView
import com.example.ui.upload.UploadScreen
import com.example.ui.components.CommentBottomSheetContent
import com.example.ui.components.CreatorProfileView
import com.example.ui.components.ReelPagerView
import com.example.ui.components.CustomBottomNavigationBar
import com.example.ui.components.FriendsView
import com.example.ui.components.PersonalProfileView
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ReelViewModel

class MainActivity : ComponentActivity() {
  
  private val viewModel: ReelViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    setContent {
      MyApplicationTheme {
        val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

        if (!isLoggedIn) {
          AuthGateScreen(
            onLoginSuccess = { phoneNumber ->
              viewModel.loginUser(phoneNumber)
            }
          )
        } else {
          var commentsReel by remember { mutableStateOf<ReelEntity?>(null) }
          var showCreateDialog by remember { mutableStateOf(false) }
          var selectedBottomTab by remember { mutableStateOf("Home") }
          
          val viewingCreatorProfile by viewModel.viewingCreatorProfile.collectAsStateWithLifecycle()
          val reels by viewModel.reels.collectAsStateWithLifecycle()
          val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

          Scaffold(
            modifier = Modifier
              .fillMaxSize()
              .testTag("main_scaffold"),
            bottomBar = {
              CustomBottomNavigationBar(
                selectedTab = selectedBottomTab,
                onTabSelected = { selectedBottomTab = it },
                onOpenCreateDialog = { showCreateDialog = true }
              )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0) // Full bleed edge-to-edge
          ) { innerPadding ->
            Box(
              modifier = Modifier
                .fillMaxSize()
            ) {
              // Main content based on active bottom navigation tab
              when (selectedBottomTab) {
                "Home" -> {
                  ReelPagerView(
                    viewModel = viewModel,
                    onOpenComments = { reel -> commentsReel = reel },
                    onOpenCreateDialog = { showCreateDialog = true },
                    onNavigateToWallet = { selectedBottomTab = "Wallet" },
                    modifier = Modifier.fillMaxSize()
                  )
                }
                "Friends" -> {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(bottom = innerPadding.calculateBottomPadding())
                  ) {
                    FriendsView(
                      viewModel = viewModel
                    )
                  }
                }
                "Wallet" -> {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(innerPadding)
                  ) {
                    WalletView(
                      viewModel = viewModel,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                }
                "Profile" -> {
                  if (isAdmin) {
                    Box(
                      modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                    ) {
                      AdminDashboardView(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                      )
                    }
                  } else {
                    Box(
                      modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                      PersonalProfileView(
                        viewModel = viewModel,
                        onSelectReel = { selectedReel ->
                          val idx = reels.indexOfFirst { it.id == selectedReel.id }
                          if (idx != -1) {
                            viewModel.setActiveIndex(idx)
                            selectedBottomTab = "Home"
                          }
                        }
                      )
                    }
                  }
                }
              }

              // Overlays Layer: Comment slide-up drawer
              commentsReel?.let { reel ->
                CommentBottomSheetContent(
                  reelId = reel.id,
                  viewModel = viewModel,
                  onClose = { commentsReel = null },
                  modifier = Modifier.fillMaxSize()
                )
              }

              // Overlays Layer: Creator Profile Viewer slide-up card
              viewingCreatorProfile?.let { creatorReel ->
                CreatorProfileView(
                  reel = creatorReel,
                  onClose = { viewModel.closeCreatorProfile() },
                  modifier = Modifier.fillMaxSize()
                )
              }

              // Overlays Layer: Custom user post creator compression pipeline
              if (showCreateDialog) {
                UploadScreen(
                  viewModel = viewModel,
                  onUploadCompleted = { showCreateDialog = false },
                  modifier = Modifier.fillMaxSize()
                )
              }
            }
          }
        }
      }
    }
  }
}
