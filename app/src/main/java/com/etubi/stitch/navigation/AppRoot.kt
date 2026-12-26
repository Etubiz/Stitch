package com.etubi.stitch.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.etubi.stitch.R
import com.etubi.stitch.screens.GameFeedScreen
import com.etubi.stitch.screens.GamePageScreen
import com.etubi.stitch.screens.LibraryScreen
import com.etubi.stitch.screens.SettingsScreen
import com.etubi.stitch.uiComponents.DropButton
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic


private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Route.GameFeed::class, Route.GameFeed.serializer())
            subclass(Route.GamePage::class, Route.GamePage.serializer())
            subclass(Route.Library::class, Route.Library.serializer())
            subclass(Route.Settings::class, Route.Settings.serializer())
        }
    }
}

// Used when switching tabs, so that it doesn't slide like a push or pop
private val tabFade = fadeIn(tween(200)) togetherWith fadeOut(tween(200))

private val tabMetadata = metadata {
    put(NavDisplay.TransitionKey) { tabFade }
    put(NavDisplay.PopTransitionKey) { tabFade }
    put(NavDisplay.PredictivePopTransitionKey) { _: Int -> tabFade }
}

// Each back stack is decorated separately, so each tab keeps its own
// saved state and ViewModels, even while it is not on screen
@Composable
private fun rememberTabEntries(
    backStack: NavBackStack<NavKey>,
    entryProvider: (NavKey) -> NavEntry<NavKey>
): List<NavEntry<NavKey>> = rememberDecoratedNavEntries(
    backStack = backStack,
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
        rememberViewModelStoreNavEntryDecorator<NavKey>()
    ),
    entryProvider = entryProvider
)

@Composable
fun AppRoot(
    modifier: Modifier = Modifier
) {
    val backStacks = listOf(
        rememberNavBackStack(navConfig, Route.GameFeed),
        rememberNavBackStack(navConfig, Route.Library),
        rememberNavBackStack(navConfig, Route.Settings)
    )

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val entryProvider: (NavKey) -> NavEntry<NavKey> = { key ->
        when (key) {
            is Route.GameFeed -> NavEntry(key) {
                GameFeedScreen(
                    onGameClick = {
                        backStacks[selectedTab].add(Route.GamePage(it))
                    }
                )
            }
            is Route.GamePage -> NavEntry(key) {
                GamePageScreen(
                    key.game,
                    onBackButtonClick = {
                        val stack = backStacks[selectedTab]
                        if (stack.size > 1) {
                            stack.removeLastOrNull()
                        } else {
                            selectedTab = 0
                        }
                    }
                )
            }
            is Route.Library -> NavEntry(key, metadata = tabMetadata) {
                LibraryScreen()
            }
            is Route.Settings -> NavEntry(key, metadata = tabMetadata) {
                SettingsScreen()
            }
            else -> error("Unknown NavKey $key")
        }
    }

    val tabEntries = backStacks.map { rememberTabEntries(it, entryProvider) }

    // Feed stack is always underneath the other tabs
    val visibleEntries =
        if (selectedTab == 0) tabEntries[0]
        else tabEntries[0] + tabEntries[selectedTab]

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = statusBarHeight)
    ) {

        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                // Navbar Padding. hardcoded height :(
                .padding(bottom = 48.dp),
            entries = visibleEntries,
            onBack = {
                val stack = backStacks[selectedTab]
                if (stack.size > 1) {
                    stack.removeLastOrNull()
                } else {
                    selectedTab = 0
                }
            },
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it / 3 },
                    animationSpec = tween(300)
                )
            },
            popTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300)
                )
            },
            predictivePopTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(400)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(400)
                )
            }
        )

        val items = listOf(
            "Store",
            "Library",
            "Settings"
        )

        val icons = listOf(
            painterResource(id = R.drawable.store),
            painterResource(id = R.drawable.library),
            painterResource(id = R.drawable.settings)
        )

        Surface(
            modifier = Modifier
                .zIndex(1f)
                .fillMaxWidth()
                .height(54.dp)
                //.width(336.dp)
                //.height(72.dp)
                .align(Alignment.BottomCenter),
                //.padding(horizontal = 16.dp)
                //.padding(bottom = 16.dp),
            color = Color.Transparent,
        ) {
            Row() {
                items.forEachIndexed { index, item ->
                    DropNavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            if (selectedTab == index) {
                                // Tapping the current tab again returns to its first screen
                                val stack = backStacks[index]
                                while (stack.size > 1) stack.removeLastOrNull()
                            } else {
                                selectedTab = index
                            }
                        },
                        icon = {
                            Icon(
                                icons[index],
                                contentDescription = item,
                            )
                        },
                        label = { Text(text = item) },
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (index < items.lastIndex) {
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest//Color.Transparent
                        )
                    }
                }
            }
        }
    }
}