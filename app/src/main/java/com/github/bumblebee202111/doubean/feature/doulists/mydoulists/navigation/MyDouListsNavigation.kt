package com.github.bumblebee202111.doubean.feature.doulists.mydoulists.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.bumblebee202111.doubean.feature.doulists.mydoulists.MyDouListsScreen
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object MyDouListsNavKey : NavKey

fun Navigator.navigateToMyDouLists() {
    this.navigate(MyDouListsNavKey)
}

fun EntryProviderScope<NavKey>.myDouListsEntry(
    onBackClick: () -> Unit,
    onOpenDeepLinkUrl: (String) -> Boolean,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUserClick: (userId: String) -> Unit,
    onImageClick: (imageUrl: String) -> Unit,
    onDouListClick: (douListId: String) -> Unit,
) {
    entry<MyDouListsNavKey> {
        MyDouListsScreen(
            onBackClick = onBackClick,
            onTopicClick = onOpenDeepLinkUrl,
            onSubjectClick = onSubjectClick,
            onUserClick = onUserClick,
            onImageClick = onImageClick,
            onDouListClick = onDouListClick
        )
    }
}