package com.github.bumblebee202111.doubean.feature.doulists.mydoulists

import com.github.bumblebee202111.doubean.model.doulist.DouListPostItem
import com.github.bumblebee202111.doubean.ui.model.UiMessage

data class MyCollectedItemsUiState(
    val isLoading: Boolean = false,
    val items: List<DouListPostItem> = emptyList(),
    val errorMessage: UiMessage? = null,
)
