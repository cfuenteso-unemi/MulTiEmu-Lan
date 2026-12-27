package com.multiemulan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun PageArrow(theme: ConsoleThemeSpec, label: String, modifier: Modifier, onClick: () -> Unit) {
    Text(label, modifier.padding(4.dp).clip(CircleShape).background(Color.White.copy(alpha = .88f))
        .clickable {
            UiSounds.move()
            onClick()
        }.padding(horizontal = 12.dp, vertical = 10.dp), color = theme.accent, fontSize = 18.sp)
}

/**
 * Pages of square tiles like the Wii U menu: as many columns as fit, up to four rows, page dots below and arrows at the sides.
 * Tiles are placed from left to right, row by row, inside each page. [tile] gets the index of the game and the size modifier.
 */
@Composable
fun GameGrid(theme: ConsoleThemeSpec, count: Int, key: (Int) -> Any, modifier: Modifier = Modifier,
    tile: @Composable (index: Int, tileModifier: Modifier) -> Unit) {
    BoxWithConstraints(modifier) {
        val target = if (maxWidth > 700.dp) 150.dp else 112.dp
        val cols0 = (maxWidth / target).toInt().coerceIn(2, 7)
        val side = minOf(maxWidth / cols0, maxOf(maxHeight - 28.dp, 72.dp))
        val cols = ((maxWidth / side) + 0.01f).toInt().coerceIn(2, 12)
        val gridWidth = maxWidth
        val dotsHeight = 28.dp
        val rows = ((maxHeight - dotsHeight) / side).toInt().coerceIn(1, 4)
        val perPage = cols * rows
        val pages = maxOf(1, (count + perPage - 1) / perPage)
        val state = rememberLazyGridState()
        val page = (state.firstVisibleItemIndex / perPage).coerceIn(0, pages - 1)
        var request by remember { mutableStateOf(-1) }
        LaunchedEffect(request) {
            if (request >= 0) {
                state.animateScrollToItem(request * perPage)
                request = -1
            }
        }
        // The lazy grid fills column by column; this maps each position to the game that reads left to right, row by row.
        fun slot(position: Int): Int {
            val inPage = position % perPage
            return position / perPage * perPage + (inPage % rows) * cols + inPage / rows
        }
        Column {
            Box(Modifier.fillMaxWidth().height(side * rows)) {
                LazyHorizontalGrid(rows = GridCells.Fixed(rows), state = state, modifier = Modifier.fillMaxSize()) {
                    items(pages * perPage, key = { position ->
                        val index = slot(position)
                        if (index < count) key(index) else "blank-$position"
                    }) { position ->
                        val index = slot(position)
                        if (index < count) tile(index, Modifier.size(side)) else Spacer(Modifier.size(side))
                    }
                }
                if (page > 0) PageArrow(theme, "◀", Modifier.align(Alignment.CenterStart)) { request = page - 1 }
                if (page < pages - 1) PageArrow(theme, "▶", Modifier.align(Alignment.CenterEnd)) { request = page + 1 }
            }
            Row(Modifier.fillMaxWidth().height(dotsHeight), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                if (pages > 1) for (index in 0 until pages) {
                    Box(Modifier.padding(4.dp).size(if (index == page) 10.dp else 8.dp).clip(CircleShape)
                        .background(if (index == page) theme.accent else theme.accent.copy(alpha = .3f))
                        .clickable { request = index })
                }
            }
        }
    }
}
