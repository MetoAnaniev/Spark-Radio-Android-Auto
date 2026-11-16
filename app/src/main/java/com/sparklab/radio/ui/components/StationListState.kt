package com.sparklab.radio.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Restore the selected station once on entry, never fight the user's scrolling. */
@Composable
fun rememberStationListState(keys: List<String>, selectedId: String?, scopeKey: String): LazyListState {
    val state = rememberLazyListState()
    var located by rememberSaveable(scopeKey) { mutableStateOf(false) }
    LaunchedEffect(keys, selectedId, scopeKey) {
        if (!located && keys.isNotEmpty()) {
            val index = keys.indexOf(selectedId)
            if (index >= 0) {
                if (state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0) {
                    state.scrollToItem(index)
                }
                located = true
            }
        }
    }
    return state
}
