package com.wexec.memorycardgame

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wexec.memorycardgame.common.datastore.UserPreferences
import com.wexec.memorycardgame.repository.GameRepository
import com.wexec.memorycardgame.repository.OnlineGameRepository
import com.wexec.memorycardgame.room.GameDatabase
import com.wexec.memorycardgame.screen.game.GameScreen
import com.wexec.memorycardgame.screen.game.GameViewModel
import com.wexec.memorycardgame.screen.game.GameViewModelFactory
import com.wexec.memorycardgame.screen.menu.MenuScreen
import com.wexec.memorycardgame.screen.menu.MenuViewModel
import com.wexec.memorycardgame.screen.menu.MenuViewModelFactory
import com.wexec.memorycardgame.screen.online.OnlineGameScreen
import com.wexec.memorycardgame.screen.online.OnlineGameViewModel
import com.wexec.memorycardgame.screen.online.OnlineViewModelFactory
import com.wexec.memorycardgame.screen.profile.ProfileEditScreen
import com.wexec.memorycardgame.screen.profile.ProfileViewModel
import com.wexec.memorycardgame.screen.profile.ProfileViewModelFactory
import com.wexec.memorycardgame.screen.scores.ScoresScreen
import com.wexec.memorycardgame.screen.scores.ScoresViewModel
import com.wexec.memorycardgame.screen.scores.ScoresViewModelFactory
import com.wexec.memorycardgame.screen.welcome.WelcomeScreen
import com.wexec.memorycardgame.screen.welcome.WelcomeViewModel
import com.wexec.memorycardgame.screen.welcome.WelcomeViewModelFactory

@Composable
fun MemoryGameApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val userPreferences = UserPreferences(context)
    val database = GameDatabase.getDatabase(context)
    val repository = GameRepository(database.gameScoreDao())

    val welcomeViewModel: WelcomeViewModel = viewModel(
        factory = WelcomeViewModelFactory(context.applicationContext as Application)
    )
    val welcomeUiState by welcomeViewModel.uiState.collectAsState()

    if (welcomeUiState.isLoading) {
        SplashScreen()
    } else {
        NavHost(
            navController = navController,
            startDestination = if (welcomeUiState.shouldShowWelcome) "welcome" else "menu"
        ) {
            composable("welcome") {
                WelcomeScreen(
                    viewModel = welcomeViewModel,
                    onContinue = {
                        navController.navigate("menu") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                )
            }

            composable("profile_edit") {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModelFactory(context.applicationContext as Application)
                )
                ProfileEditScreen(
                    viewModel = profileViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("menu") {
                val menuViewModel: MenuViewModel = viewModel(
                    factory = MenuViewModelFactory(userPreferences)
                )
                MenuScreen(
                    viewModel = menuViewModel,
                    onSinglePlayer = { navController.navigate("game/single") },
                    onDuoPlayer = { navController.navigate("game/duo") },
                    onScores = { navController.navigate("scores") },
                    onEditProfile = { navController.navigate("profile_edit") },
                    onOnlinePlayer = { navController.navigate("game_online") }
                )
            }

            composable(
                route = "game/{mode}",
                arguments = listOf(navArgument("mode") { type = NavType.StringType })
            ) { backStackEntry ->
                val mode = backStackEntry.arguments?.getString("mode") ?: "single"
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(
                        repository,
                        userPreferences,
                        mode,
                        context.applicationContext
                    )
                )
                GameScreen(
                    viewModel = gameViewModel,
                    onBack = { navController.popBackStack() },
                    onGameEnd = { navController.popBackStack() }
                )
            }

            composable("scores") {
                val scoresViewModel: ScoresViewModel = viewModel(
                    factory = ScoresViewModelFactory(repository)
                )
                ScoresScreen(
                    viewModel = scoresViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("game_online") {
                val onlineViewModel: OnlineGameViewModel = viewModel(
                    factory = OnlineViewModelFactory(
                        OnlineGameRepository(),
                        repository,
                        userPreferences,
                        context.applicationContext
                    )
                )
                OnlineGameScreen(
                    viewModel = onlineViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        SplashIconDrawer()
    }

}

@Composable
private fun SplashIconDrawer(){
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier=Modifier.wrapContentSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color = Color.White.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(3.dp, Color.Red, CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color = Color.White.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon2),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(3.dp, Color.Red, CircleShape)
                )
            }
        }
        Row(modifier=Modifier.wrapContentSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color = Color.White.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon3),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(3.dp, Color.Red, CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color = Color.White.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon4),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(3.dp, Color.Red, CircleShape)
                )
            }
        }
    }
}