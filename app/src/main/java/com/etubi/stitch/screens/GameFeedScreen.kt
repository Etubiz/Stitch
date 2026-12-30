package com.etubi.stitch.screens

import android.R.attr.onClick
import android.R.attr.text
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.etubi.stitch.uiComponents.FeedFilter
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
        refresh("popular")
    }

    fun refresh(sort: String) {
        viewModelScope.launch {
            runCatching { repo.fetchAndroidGames(sort) }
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
    var listView by rememberSaveable { mutableStateOf(true) }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp)
    ) {
        item(/*key = "filter_section"*/) {
            Column() {
                Spacer(
                    modifier = Modifier.height(32.dp)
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
                    modifier = Modifier.height(32.dp)
                )

                FeedFilter(
                    onTag = { },
                    onSort = { sort ->
                        vm.refresh(sort)
                    },
                    onListView = { listView = true },
                    onGridView = { listView = false }
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }
        }

        items(games.chunked(2)) { gamePair ->

            val game1 = gamePair[0]
            val game2 = gamePair.getOrNull(1)

            if (listView) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FeedCardHorizontal(
                        modifier = Modifier.clickable { onGameClick(game1) },
                        game1
                    );

                    if (game2 != null) {
                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )
                        FeedCardHorizontal(
                            modifier = Modifier.clickable { onGameClick(game2) },
                            game2
                        );
                    }
                }
                Spacer(
                    modifier = Modifier.height(12.dp)
                )
            }
            else {
                Row(modifier = Modifier.fillMaxWidth()) {
                    FeedCardVertical(
                        modifier = Modifier
                            .clickable{ onGameClick(game1) }
                            .weight(1f),
                        game1
                    );
                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )
                    if (game2 != null)
                        FeedCardVertical(
                            modifier = Modifier
                                .clickable{ onGameClick(game2) }
                                .weight(1f),
                            game2
                        );
                    else
                        Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
            };


        }

//        item {
//            Spacer(
//                modifier = Modifier.height(48.dp)
//            )
//        }
    }

}