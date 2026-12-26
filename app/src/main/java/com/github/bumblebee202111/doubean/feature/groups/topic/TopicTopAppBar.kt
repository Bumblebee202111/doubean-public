package com.github.bumblebee202111.doubean.feature.groups.topic

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.TopicDetail
import com.github.bumblebee202111.doubean.ui.common.HeaderWashIntensity
import com.github.bumblebee202111.doubean.ui.common.headerWashBackground
import com.github.bumblebee202111.doubean.ui.common.rememberContextualColors
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.MoreButton

@Composable
fun TopicTopAppBar(
    topic: TopicDetail?,
    canJump: Boolean,
    onBackClick: () -> Unit,
    onJumpToCommentClick: () -> Unit,
    onWebViewClick: (String) -> Unit,
    onOpenInDoubanClick: (String) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    val contextualColors = rememberContextualColors(
        rawHex = topic?.group?.color,
        washIntensity = HeaderWashIntensity.Subtle,
    )
    val animatedWashColor by animateColorAsState(
        targetValue = contextualColors.wash,
        label = "topicHeaderWash",
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer

    DoubeanTopAppBar(
        modifier = Modifier.headerWashBackground(
            washColor = animatedWashColor,
            surfaceColor = surfaceColor,
            fadeFraction = { scrollBehavior?.state?.overlappedFraction ?: 0f },
        ),
        title = {
            topic?.title?.let {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            BackButton(onClick = onBackClick)
        },
        actions = {
            if (topic != null) {
                MoreButton(onClick = { menuExpanded = !menuExpanded })

                DropdownMenuPopup(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    val groupCount = if (canJump) 2 else 1
                    if (canJump) {
                        DropdownMenuGroup(
                            shapes = MenuDefaults.groupShape(index = 0, count = groupCount),
                        ) {
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.jump_to_comment)) },
                                onClick = {
                                    menuExpanded = false
                                    onJumpToCommentClick()
                                },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapVert,
                                        contentDescription = null,
                                        modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                                    )
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(MenuDefaults.GroupSpacing))
                    }

                    DropdownMenuGroup(
                        shapes = MenuDefaults.groupShape(
                            index = groupCount - 1,
                            count = groupCount,
                        ),
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.view_in_douban)) },
                            onClick = {
                                menuExpanded = false
                                onOpenInDoubanClick(topic.uri)
                            },
                            shape = MenuDefaults.itemShape(0, 2).shape,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.view_in_web)) },
                            onClick = {
                                menuExpanded = false
                                onWebViewClick(topic.url)
                            },
                            shape = MenuDefaults.itemShape(1, 2).shape,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                                )
                            },
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = scrolledContainerColor.copy(alpha = 0f),
            scrolledContainerColor = scrolledContainerColor,
        ),
        scrollBehavior = scrollBehavior,
    )
}