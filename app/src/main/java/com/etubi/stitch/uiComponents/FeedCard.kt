package com.etubi.stitch.uiComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.etubi.stitch.itchParser.ItchGame

@Preview(showBackground = true)
@Composable
fun FeedCardHorizontal(
    modifier: Modifier = Modifier,
    game: ItchGame = ItchGame(
        "Dummy Game",
        listOf("Shooter", "Bright",  "Carcass"),
        "",
        "The game where you play as a player and your goal is to win the game",
        "")
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .fillMaxWidth()
                .height(72.dp)
                .padding(end = 12.dp)
        ) {
            AsyncImage(
                model = game.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1.26f)
//                .border(1.dp, color = Color(0xff000000))
                    .background(color = Color(0xff010101))
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = game.title,
                        maxLines = 1,

                        //modifier = Modifier.weight(1.5f, true),
                        overflow = TextOverflow.Ellipsis,

                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = game.tags.joinToString(separator = " "),
                        maxLines = 1,

                        textAlign = TextAlign.Right,

                        modifier = Modifier.fillMaxWidth(),//.weight(1.0f, false),
                        overflow = TextOverflow.Clip,

                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    game.description,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .fillMaxWidth()
                .height(4.dp)
        )
    }

}

@Preview(showBackground = true)
@Composable
fun FeedCardVertical(
    modifier: Modifier = Modifier,
    game: ItchGame = ItchGame(
        "Dummy Game",
        listOf("Shooter", "Bright",  "Carcass"),
        "",
        "The game where you play as a player and your goal is to win the game",
        "https://img.itch.zone/aW1nLzEzNTg4MTkwLnBuZw==/315x250%23c/rHs394.png")
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer)
            //.padding(24.dp)
            //.height(196.dp)
    ) {
        AsyncImage(
            model = game.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.26f)
                .background(color = Color(0xff010101))
        )
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = game.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = game.tags.joinToString(separator = " "),
                maxLines = 1,
                overflow = TextOverflow.Clip,
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                game.description,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium

            )
        }
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .fillMaxWidth()
                .height(4.dp)
        )
    }
}