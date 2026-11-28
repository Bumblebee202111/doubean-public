package com.github.bumblebee202111.doubean.feature.groups.topic

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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

@OptIn(ExperimentalMaterial3Api::class)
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
    var appBarMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var viewInMenuExpanded by rememberSaveable { mutableStateOf(false) }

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
            MoreButton(onClick = { appBarMenuExpanded = !appBarMenuExpanded })

            DropdownMenu(
                expanded = appBarMenuExpanded,
                onDismissRequest = { appBarMenuExpanded = false }) {
                if (topic != null && canJump) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.jump_to_comment)) },
                        onClick = {
                            appBarMenuExpanded = false
                            onJumpToCommentClick()
                        }
                    )
                }
                DropdownMenuItem(
                    text = {
                        Text(text = stringResource(R.string.view_in))
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        appBarMenuExpanded = false
                        viewInMenuExpanded = true
                    })
            }

            DropdownMenu(
                expanded = viewInMenuExpanded,
                onDismissRequest = { viewInMenuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.view_in_web)) },
                    onClick = {
                        viewInMenuExpanded = false
                        topic?.url?.let(onWebViewClick)
                    })
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.view_in_douban)) },
                    onClick = {
                        topic?.uri?.let {
                            viewInMenuExpanded = false
                            onOpenInDoubanClick(it)
                        }
                    })

            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = scrolledContainerColor.copy(alpha = 0f),
            scrolledContainerColor = scrolledContainerColor,
        ),
        scrollBehavior = scrollBehavior,
    )
}