package com.github.bumblebee202111.doubean.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.ui.graphics.vector.ImageVector
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.home.navigation.GroupsHomeNavKey
import com.github.bumblebee202111.doubean.feature.statuses.navigation.StatusesNavKey
import com.github.bumblebee202111.doubean.feature.subjects.navigation.SubjectsNavKey
import com.github.bumblebee202111.doubean.feature.userprofile.navigation.UserProfileNavKey

enum class TopLevelDestination(
    val route: Any,
    @StringRes val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home(
        route = StatusesNavKey,
        labelResId = R.string.title_statuses,
        selectedIcon = Icons.Filled.Timeline,
        unselectedIcon = Icons.Outlined.Timeline,
    ),
    Subjects(
        route = SubjectsNavKey,
        labelResId = R.string.title_subjects,
        selectedIcon = Icons.Filled.Collections,
        unselectedIcon = Icons.Outlined.Collections,
    ),
    Groups(
        route = GroupsHomeNavKey,
        labelResId = R.string.title_groups,
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
    ),
    Me(
        route = UserProfileNavKey(),
        labelResId = R.string.title_me,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
    )
}