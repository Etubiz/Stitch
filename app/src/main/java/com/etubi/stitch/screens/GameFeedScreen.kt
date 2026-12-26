package com.etubi.stitch.screens

import android.R.attr.onClick
import android.R.attr.text
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.etubi.stitch.itchParser.FeedCollector
import com.etubi.stitch.itchParser.ItchGame
import com.etubi.stitch.uiComponents.DropButton
import com.etubi.stitch.uiComponents.DropButtonStyles
import com.etubi.stitch.uiComponents.FeedCardHorizontal
import com.etubi.stitch.uiComponents.FeedCardVertical
import com.etubi.stitch.uiComponents.JerseyFont
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FeedViewModel(
    private val repo: FeedCollector = FeedCollector()
) : ViewModel() {
    private val _games = MutableStateFlow<List<ItchGame>>(emptyList())
    val games = _games.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { repo.fetchAndroidGames() }
                .onSuccess { _games.value = it }
                .onFailure { Log.e("Itch", "Feed failed", it) }
        }
    }
}

@Composable
fun GameFeedScreen(
    onGameClick: (ItchGame) -> Unit,
    vm: FeedViewModel = viewModel()
) {
    val games by vm.games.collectAsState()
    var cardHorizontal by remember { mutableStateOf(true) }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp)
    ) {
        item {
            Column() {
                Spacer(
                    modifier = Modifier.height(48.dp)
                )

                Text(
                    text = "STITCH",
                    fontFamily = JerseyFont,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "The Store for mobile Itch.io games",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(
                    modifier = Modifier.height(48.dp)
                )
            }
        }


        items(games) { game ->
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .fillMaxWidth()
            ) {
                if (cardHorizontal)
                    FeedCardHorizontal(
                        modifier = Modifier.clickable{ onGameClick(game) },
                        game
                    );
                else
                    FeedCardVertical(
                        modifier = Modifier.clickable{ onGameClick(game) },
                        game
                    );
            }
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .fillMaxWidth()
                    .height(4.dp)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

//        item {
//            Spacer(
//                modifier = Modifier.height(48.dp)
//            )
//        }
    }

}