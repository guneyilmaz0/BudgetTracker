package budgettracker.ui.components

import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
private fun BoxScope.Scrollbar(adapter: ScrollbarAdapter) {
    VerticalScrollbar(
        adapter,
        Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 16.dp),
        style = LocalScrollbarStyle.current.copy(
            thickness = 6.dp,
            unhoverColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(.26f),
            hoverColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(.6f),
        ),
    )
}

@Composable
fun ScrollColumn(content: @Composable ColumnScope.() -> Unit) {
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(end = 12.dp).verticalScroll(scroll).padding(bottom = 24.dp), content = content)
        Scrollbar(rememberScrollbarAdapter(scroll))
    }
}

@Composable
fun CardGrid(content: LazyGridScope.() -> Unit) {
    val grid = rememberLazyGridState()
    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(340.dp),
            modifier = Modifier.padding(end = 12.dp),
            state = grid,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            content = content,
        )
        Scrollbar(rememberScrollbarAdapter(grid))
    }
}

@Composable
fun PanelList(content: LazyListScope.() -> Unit) {
    val list = rememberLazyListState()
    Box {
        LazyColumn(Modifier.padding(horizontal = 20.dp), state = list, content = content)
        Box(Modifier.matchParentSize().padding(end = 5.dp)) {
            Scrollbar(rememberScrollbarAdapter(list))
        }
    }
}
