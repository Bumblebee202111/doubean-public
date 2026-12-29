package com.github.bumblebee202111.doubean.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.home.navigation.GroupsHomeNavKey
import com.github.bumblebee202111.doubean.feature.statuses.navigation.StatusesNavKey
import com.github.bumblebee202111.doubean.feature.subjects.navigation.SubjectsNavKey
import com.github.bumblebee202111.doubean.feature.userprofile.navigation.UserProfileNavKey
import com.github.bumblebee202111.doubean.model.AppTab

enum class TopLevelDestination(
    val tab: AppTab,
    val route: NavKey,
    @StringRes val labelResId: Int,
    @DrawableRes val selectedIconResId: Int,
    @DrawableRes val unselectedIconResId: Int,
) {
    Home(
        tab = AppTab.Home,
        route = StatusesNavKey,
        labelResId = R.string.title_statuses,
        selectedIconResId = R.drawable.ic_dynamic_feed_filled,
        unselectedIconResId = R.drawable.ic_dynamic_feed,
    ),
    Subjects(
        tab = AppTab.Subjects,
        route = SubjectsNavKey,
        labelResId = R.string.title_subjects,
        selectedIconResId = R.drawable.ic_interests_filled,
        unselectedIconResId = R.drawable.ic_interests,
    ),
    Groups(
        tab = AppTab.Groups,
        route = GroupsHomeNavKey,
        labelResId = R.string.title_groups,
        selectedIconResId = R.drawable.ic_groups_filled,
        unselectedIconResId = R.drawable.ic_groups,
    ),
    Me(
        tab = AppTab.Me,
        route = UserProfileNavKey(),
        labelResId = R.string.title_me,
        selectedIconResId = R.drawable.ic_person_filled,
        unselectedIconResId = R.drawable.ic_person,
    )
}