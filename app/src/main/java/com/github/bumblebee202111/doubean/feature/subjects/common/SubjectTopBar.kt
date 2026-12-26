package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.subject.SubjectDetail
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectTypeLabel
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.MoreButton
import com.github.bumblebee202111.doubean.util.OpenInUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubjectTopBar(
    subjectType: SubjectType,
    subject: SubjectDetail?,
    isLoggedIn: Boolean,
    onBackClick: () -> Unit,
    onCollectClick: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val context = LocalContext.current

    if (subject == null) {
        DoubeanTopAppBar(
            titleResId = subjectType.typeNameResId,
            modifier = modifier,
            navigationIcon = {
                BackButton(onClick = onBackClick)
            },
            scrollBehavior = scrollBehavior,
        )
        return
    }

    DoubeanTopAppBar(
        title = {
            Text(
                text = subject.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        },
        subtitle = {
            SubjectTypeLabel(type = subjectType)
        },
        modifier = modifier,
        navigationIcon = {
            BackButton(onClick = onBackClick)
        },
        actions = {
            var expanded by remember { mutableStateOf(false) }
            MoreButton(onClick = { expanded = !expanded })
            DropdownMenuPopup(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                val itemCount = if (isLoggedIn) 2 else 1
                DropdownMenuGroup(
                    shapes = MenuDefaults.groupShape(index = 0, count = 1),
                ) {
                    var itemIndex = 0
                    if (isLoggedIn) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.title_collect_to_doulist)) },
                            onClick = {
                                expanded = false
                                onCollectClick()
                            },
                            shape = MenuDefaults.itemShape(itemIndex++, itemCount).shape,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                                )
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(text = stringResource(id = R.string.view_in_douban)) },
                        onClick = {
                            expanded = false
                            OpenInUtils.openInDouban(context, subject.uri)
                        },
                        shape = MenuDefaults.itemShape(itemIndex, itemCount).shape,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                            )
                        },
                    )
                }
            }
        },
        scrollBehavior = scrollBehavior,
    )
}