package com.github.bumblebee202111.doubean.navigation

import androidx.navigation3.runtime.entryProvider
import com.github.bumblebee202111.doubean.feature.doulists.createddoulists.navigation.createdDouListsEntry
import com.github.bumblebee202111.doubean.feature.doulists.doulist.navigation.douListEntry
import com.github.bumblebee202111.doubean.feature.doulists.doulist.navigation.navigateToDouList
import com.github.bumblebee202111.doubean.feature.doulists.mydoulists.navigation.myDouListsEntry
import com.github.bumblebee202111.doubean.feature.groups.groupdetail.navigation.groupDetailEntry
import com.github.bumblebee202111.doubean.feature.groups.groupdetail.navigation.navigateToGroup
import com.github.bumblebee202111.doubean.feature.groups.home.navigation.groupsHomeEntry
import com.github.bumblebee202111.doubean.feature.groups.resharestatuses.navigation.navigateToReshareStatuses
import com.github.bumblebee202111.doubean.feature.groups.resharestatuses.navigation.reshareStatusesEntry
import com.github.bumblebee202111.doubean.feature.groups.search.navigation.groupsSearchEntry
import com.github.bumblebee202111.doubean.feature.groups.search.navigation.navigateToSearch
import com.github.bumblebee202111.doubean.feature.groups.topic.navigation.topicEntry
import com.github.bumblebee202111.doubean.feature.groups.topic.web.navigation.navigateToTopicWeb
import com.github.bumblebee202111.doubean.feature.groups.topic.web.navigation.topicWebEntry
import com.github.bumblebee202111.doubean.feature.imageviewer.navigation.imageViewerEntry
import com.github.bumblebee202111.doubean.feature.imageviewer.navigation.navigateToImageViewer
import com.github.bumblebee202111.doubean.feature.login.navigation.LoginNavKey
import com.github.bumblebee202111.doubean.feature.login.navigation.loginEntry
import com.github.bumblebee202111.doubean.feature.login.navigation.navigateToLogin
import com.github.bumblebee202111.doubean.feature.login.navigation.verifyPhoneEntry
import com.github.bumblebee202111.doubean.feature.notifications.navigation.navigateToNotifications
import com.github.bumblebee202111.doubean.feature.notifications.navigation.notificationsEntry
import com.github.bumblebee202111.doubean.feature.settings.navigation.groupDefaultNotificationsPreferencesSettingsEntry
import com.github.bumblebee202111.doubean.feature.settings.navigation.navigateToGroupDefaultNotificationsPreferencesSettings
import com.github.bumblebee202111.doubean.feature.settings.navigation.navigateToSettings
import com.github.bumblebee202111.doubean.feature.settings.navigation.settingsEntry
import com.github.bumblebee202111.doubean.feature.statuses.navigation.statusesEntry
import com.github.bumblebee202111.doubean.feature.subjects.detail.navigation.navigateToSubjectDetail
import com.github.bumblebee202111.doubean.feature.subjects.detail.navigation.subjectDetailEntry
import com.github.bumblebee202111.doubean.feature.subjects.elessar.navigation.elessarSubjectEntry
import com.github.bumblebee202111.doubean.feature.subjects.interests.navigation.interestsEntry
import com.github.bumblebee202111.doubean.feature.subjects.interests.navigation.navigateToInterests
import com.github.bumblebee202111.doubean.feature.subjects.navigation.subjectsEntry
import com.github.bumblebee202111.doubean.feature.subjects.ranklist.navigation.navigateToRankList
import com.github.bumblebee202111.doubean.feature.subjects.ranklist.navigation.rankListEntry
import com.github.bumblebee202111.doubean.feature.subjects.review.navigation.navigateToReview
import com.github.bumblebee202111.doubean.feature.subjects.review.navigation.reviewEntry
import com.github.bumblebee202111.doubean.feature.subjects.search.navigation.navigateToSearchSubjects
import com.github.bumblebee202111.doubean.feature.subjects.search.navigation.searchSubjectsEntry
import com.github.bumblebee202111.doubean.feature.userprofile.navigation.navigateToUserProfile
import com.github.bumblebee202111.doubean.feature.userprofile.navigation.userProfileEntry
import com.github.bumblebee202111.doubean.model.subject.SubjectType

fun createDoubeanEntryProvider(
    navigator: Navigator,
    onMenuClick: () -> Unit,
) = entryProvider {

    val navigateToUri = { uriString: String ->
        val key = uriString.toNavKeyOrNull()
        if (key != null) {
            navigator.navigate(key)
            true
        } else {
            false
        }
    }

    val navigateToSubject = { id: String, type: SubjectType ->
        when (type) {
            SubjectType.UNSUPPORTED -> { 
            }

            else -> navigator.navigateToSubjectDetail(id, type)
        }
    }

    
    statusesEntry(
        onMenuClick = onMenuClick,
        onLoginClick = navigator::navigateToLogin,
        onUserClick = navigator::navigateToUserProfile,
        onImageClick = navigator::navigateToImageViewer,
        onOpenDeepLinkUrl = navigateToUri,
        metadata = BottomNavSceneStrategy.topLevelDestination(TopLevelDestination.Home),
    )

    subjectsEntry(
        onMenuClick = onMenuClick,
        onSearchClick = navigator::navigateToSearchSubjects,
        onRankListClick = navigator::navigateToRankList,
        onSubjectClick = navigateToSubject,
        metadata = BottomNavSceneStrategy.topLevelDestination(TopLevelDestination.Subjects),
    )

    groupsHomeEntry(
        onMenuClick = onMenuClick,
        onSearchClick = navigator::navigateToSearch,
        onNotificationsClick = navigator::navigateToNotifications,
        onGroupClick = navigator::navigateToGroup,
        onTopicClick = { navigateToUri(it) },
        metadata = BottomNavSceneStrategy.topLevelDestination(TopLevelDestination.Groups),
    )

    
    userProfileEntry(
        onMenuClick = onMenuClick,
        onBackClick = navigator::goBack,
        onSettingsClick = navigator::navigateToSettings,
        onLoginClick = navigator::navigateToLogin,
        onStatItemUriClick = navigateToUri,
        onSubjectStatusClick = navigator::navigateToInterests,
        metadata = { key ->
            if (key.userId == null) {
                BottomNavSceneStrategy.topLevelDestination(TopLevelDestination.Me)
            } else {
                emptyMap()
            }
        },
    )

    
    groupsSearchEntry(
        onGroupClick = navigator::navigateToGroup,
        onBackClick = navigator::goBack
    )
    notificationsEntry(
        onBackClick = navigator::goBack,
        onTopicClick = { navigateToUri(it) },
        onGroupClick = { groupId -> navigator.navigateToGroup(groupId) },
        onSettingsClick = navigator::navigateToSettings
    )
    groupDetailEntry(
        onBackClick = navigator::goBack,
        onTopicClick = { navigateToUri(it) },
        onUserClick = navigator::navigateToUserProfile
    )
    topicEntry(
        onBackClick = navigator::goBack,
        onWebViewClick = navigator::navigateToTopicWeb,
        onGroupClick = navigator::navigateToGroup,
        onReshareStatusesClick = navigator::navigateToReshareStatuses,
        onUserClick = navigator::navigateToUserProfile,
        onImageClick = navigator::navigateToImageViewer,
        onOpenDeepLinkUrl = navigateToUri
    )
    reshareStatusesEntry(
        onBackClick = navigator::goBack,
        onUserClick = navigator::navigateToUserProfile
    )
    topicWebEntry(onBackClick = navigator::goBack)
    loginEntry(
        onPopBackStack = navigator::goBack,
        onOpenDeepLinkUrl = navigateToUri
    )
    verifyPhoneEntry(
        onBackClick = navigator::goBack,
        onSuccess = { navigator.popUpTo(LoginNavKey::class, true) }
    )
    settingsEntry(
        onBackClick = navigator::goBack,
        onGroupDefaultNotificationsPreferencesSettingsClick =
            navigator::navigateToGroupDefaultNotificationsPreferencesSettings,
        onLoginClick = navigator::navigateToLogin
    )
    groupDefaultNotificationsPreferencesSettingsEntry(
        onBackClick = navigator::goBack
    )
    imageViewerEntry(
        navigateUp = navigator::goBack
    )
    interestsEntry(
        onBackClick = navigator::goBack,
        onSubjectClick = navigateToSubject
    )
    searchSubjectsEntry(
        onBackClick = navigator::goBack,
        onSubjectClick = navigateToSubject
    )
    subjectDetailEntry(
        onBackClick = navigator::goBack,
        onLoginClick = navigator::navigateToLogin,
        onImageClick = navigator::navigateToImageViewer,
        onUserClick = navigator::navigateToUserProfile,
        onSubjectClick = navigateToSubject,
        onCelebrityClick = { navigateToUri(it) },
        onReviewClick = navigator::navigateToReview,
        onOpenDeepLinkUrl = navigateToUri
    )
    elessarSubjectEntry(
        onBackClick = navigator::goBack,
        onImageClick = navigator::navigateToImageViewer,
        onOpenDeepLinkUrl = navigateToUri
    )
    reviewEntry(
        onBackClick = navigator::goBack,
        onWebViewClick = navigator::navigateToTopicWeb,
        onImageClick = navigator::navigateToImageViewer,
        onOpenDeepLinkUrl = navigateToUri
    )
    rankListEntry(
        onBackClick = navigator::goBack,
        onSubjectClick = navigateToSubject
    )
    createdDouListsEntry(
        onBackClick = navigator::goBack,
        onDouListClick = navigator::navigateToDouList
    )
    douListEntry(
        onBackClick = navigator::goBack,
        onOpenDeepLinkUrl = { navigateToUri(it) },
        onSubjectClick = navigateToSubject,
        onUserClick = navigator::navigateToUserProfile,
        onImageClick = navigator::navigateToImageViewer
    )
    myDouListsEntry(
        onBackClick = navigator::goBack,
        onOpenDeepLinkUrl = { navigateToUri(it) },
        onSubjectClick = navigateToSubject,
        onUserClick = navigator::navigateToUserProfile,
        onImageClick = navigator::navigateToImageViewer,
        onDouListClick = navigator::navigateToDouList
    )
}