package com.github.bumblebee202111.doubean.feature.subjects.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.bumblebee202111.doubean.feature.subjects.SubjectsScreen
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import kotlinx.serialization.Serializable

@Serializable
data object SubjectsNavKey : NavKey

fun EntryProviderScope<NavKey>.subjectsEntry(
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRankListClick: (collectionId: String) -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<SubjectsNavKey>(metadata = metadata) {
        SubjectsScreen(
            onMenuClick = onMenuClick,
            onSearchClick = onSearchClick,
            onRankListClick = onRankListClick,
            onSubjectClick = onSubjectClick
        )
    }
}