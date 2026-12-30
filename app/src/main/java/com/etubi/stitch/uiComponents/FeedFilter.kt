package com.etubi.stitch.uiComponents

import android.R.attr.category
import android.R.attr.direction
import android.R.attr.onClick
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontVariation.weight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.etubi.stitch.R
import com.etubi.stitch.itchParser.FeedCollector
import com.etubi.stitch.itchParser.TagFetcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup

class FeedFilterViewModel(
    private val fetcher: TagFetcher = TagFetcher()
) : ViewModel() {
    private val _tags = MutableStateFlow<List<String>>(emptyList())
    val tags = _tags.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val sortOptions =
        listOf("popular", "new-and-popular", "top-sellers", "top-rated", "newest")

    var sortExpanded by mutableStateOf(false)
        private set
    var selectedSort by mutableStateOf(sortOptions[0])
        private set
    var listView by mutableStateOf(true)
        private set
    var tagExpanded by mutableStateOf(false)
        private set
    var selectedTag by mutableStateOf<String?>(null)
        private set

    fun updateSortExpanded(expanded: Boolean) {
        sortExpanded = expanded
    }
    fun updateSelectedSort(sort: String) {
        selectedSort = sort
    }
    fun updateListView(listView: Boolean) {
        this.listView = listView
    }
    fun updateTagExpanded(expanded: Boolean) {
        tagExpanded = expanded
    }
    fun updateSelectedTag(tag: String) {
        selectedTag = tag
    }

    init {
       loadTags()
    }

    fun loadTags() {
        if (_tags.value.isNotEmpty() || _loading.value) return

        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                _tags.value = fetcher.fetchTags()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load tags"
            } finally {
                _loading.value = false
            }
        }
    }
}

@Composable
fun FeedFilter(
    modifier: Modifier = Modifier,
    vm: FeedFilterViewModel = viewModel(),
    onTag: () -> Unit = {},
    onSort: (sort: String) -> Unit = {},
    onListView: () -> Unit = {},
    onGridView: () -> Unit = {}
) {
    val tags by vm.tags.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

//    var sortExpanded by rememberSaveable { mutableStateOf(false) }
//
//    val sortOptions =
//        listOf("popular", "new-and-popular", "top-sellers", "top-rated", "newest")
//    var selectedSort by rememberSaveable { mutableStateOf(sortOptions[0]) }
//
//    // Uhh this is not good, 'cause the same variable exists in GameFeedScreen
//    var listView by rememberSaveable { mutableStateOf(true) }
//
//    var tagExpanded by rememberSaveable { mutableStateOf(false) }
//    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }

    val sortExpanded = vm.sortExpanded
    val sortOptions = vm.sortOptions
    val selectedSort = vm.selectedSort
    val listView = vm.listView
    val tagExpanded = vm.tagExpanded
    val selectedTag = vm.selectedTag

    Column(
        modifier = modifier
    ) {
        //if (loading) CircularProgressIndicator()

        DropButton(
            onClick = {
                if (tags.isNotEmpty()) vm.updateTagExpanded(true)//tagExpanded = true
             },
            modifier = Modifier
                .fillMaxHeight()
                .width(196.dp),
            contentPadding = PaddingValues(vertical = 6.dp, horizontal = 8.dp),
            style = DropButtonStyles.Base
        ) {

            Icon(
                painterResource(R.drawable.tag),
                modifier = Modifier
                    .width(18.dp)
                    .fillMaxHeight(),
                contentDescription = "tag",
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = if (loading) "Loading..." else selectedTag ?: "Select tags",
                modifier = Modifier.weight(1f, true),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )


        }
        DropdownMenu(
            tagExpanded,
            onDismissRequest = {vm.updateTagExpanded(false)} //{ tagExpanded = false }
        ) {
            tags.forEach { tag ->
                DropdownMenuItem(
                    text = {
                        Text(tag)
                    },
                    onClick = {
                        vm.updateSelectedTag(tag)//selectedTag = tag;
                        vm.updateTagExpanded(false)//tagExpanded = false
                    },
                )
            }
        }


        error?.let {
            Toast.makeText(LocalContext.current, it, Toast.LENGTH_SHORT).show()
            DropButton(text = "Retry", onClick = { vm.loadTags() })
        }


        Spacer(modifier = Modifier.height(4.dp))

        Row() {
            DropButton(
                onClick = { vm.updateSortExpanded(true) }, //{ sortExpanded = true },
                modifier = Modifier
                    .fillMaxHeight()
                    .width(154.dp),
                    //.align(Alignment.CenterStart),
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 8.dp),
                style = DropButtonStyles.Base
            ) {

                Icon(
                    painterResource(R.drawable.sort),
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentDescription = "sort",
                    tint = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = selectedSort
                        .replace("-", " ")
                        .replaceFirstChar { it.uppercase() },
                    modifier = Modifier.weight(1f, true),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )


            }
            DropdownMenu(
                sortExpanded,
                onDismissRequest = { vm.updateSortExpanded(false) }//{ sortExpanded = false }
            ) {
                sortOptions.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                option
                                    .replace("-", " ")
                                    .replaceFirstChar { it.uppercase() }
                            )
                        },
                        onClick = {
                            vm.updateSelectedSort(option) //selectedSort = option
                            vm.updateSortExpanded(false) //sortExpanded = false
                            onSort(option)
                        },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f, true),
                horizontalArrangement = Arrangement.End
                //.align(Alignment.CenterEnd)
            ) {
                DropButton(
                    modifier = Modifier
                        .height(36.dp)
                        .width(32.dp),
                        //.align(Alignment.TopStart),
                    onClick = {
                        vm.updateListView(true) //listView = true
                        onListView()
                    },
                    depth = 4.dp,
                    selected = listView,
                    contentPadding = PaddingValues(6.dp),
                    style = DropButtonStyles.BaseLow.copy(cornerRadius = 4.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.view_list),
                        contentDescription = "view_list",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                DropButton(
                    modifier = Modifier
                        .height(36.dp)
                        .width(32.dp),
                    onClick = {
                        vm.updateListView(false) //listView = false
                        onGridView()
                    },
                    depth = 4.dp,
                    selected = !listView,
                    contentPadding = PaddingValues(6.dp),
                    style = DropButtonStyles.BaseLow.copy(cornerRadius = 4.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.view_grid),
                        contentDescription = "view_grid",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }



    }
}