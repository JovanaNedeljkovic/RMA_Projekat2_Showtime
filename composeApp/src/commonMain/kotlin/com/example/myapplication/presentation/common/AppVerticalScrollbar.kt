package com.example.myapplication.presentation.common

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun AppVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier
)