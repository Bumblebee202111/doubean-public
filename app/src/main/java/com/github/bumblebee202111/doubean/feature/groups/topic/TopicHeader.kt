package com.github.bumblebee202111.doubean.feature.groups.topic

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.ReactionType
import com.github.bumblebee202111.doubean.model.group.TopicDetail
import com.github.bumblebee202111.doubean.ui.common.group.SmallGroupAvatar
import com.github.bumblebee202111.doubean.ui.common.rememberContextualColors
import com.github.bumblebee202111.doubean.ui.component.DateTimeText
import com.github.bumblebee202111.doubean.ui.component.DoubeanTonalButton
import com.github.bumblebee202111.doubean.ui.component.ListItemCount
import com.github.bumblebee202111.doubean.ui.component.UserProfileImage
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes
import com.github.bumblebee202111.doubean.util.DateTimeStyle
import com.github.bumblebee202111.doubean.util.ShareUtil
import com.github.bumblebee202111.doubean.util.toRelativeString
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@SuppressLint("ClickableViewAccessibility")
@Composable
fun TopicHeader(
    topic: TopicDetail,
    shouldShowPhotoList: Boolean?,
    isLoggedIn: Boolean,
    onImageClick: (String) -> Unit,
    onGroupClick: (String, String?) -> Unit,
    onUserClick: (String) -> Unit,
    onReshareStatusesClick: (String) -> Unit,
    onOpenDeepLinkUrl: (String) -> Boolean,
    displayInvalidImageUrl: () -> Unit,
    onReact: (Boolean) -> Unit,
    onCollectActionInitiated: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(12.dp))
        topic.group?.let { group ->
            val groupColors = rememberContextualColors(group.color)
            Surface(
                onClick = { onGroupClick(group.id, null) },
                shape = MaterialTheme.shapes.small,
                color = groupColors.container,
                contentColor = groupColors.onContainer,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallGroupAvatar(avatarUrl = group.avatar)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = group.name,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserProfileImage(
                url = topic.author.avatar,
                size = 40.dp,
                onClick = { onUserClick(topic.author.id) }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.author.name,
                    modifier = Modifier.clickable { onUserClick(topic.author.id) },
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TopicTimeDisplay(
                        createTime = topic.createTime,
                        editTime = topic.editTime
                    )
                    topic.ipLocation?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = " · $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        val showPhotos = remember(shouldShowPhotoList, topic.images) {
            shouldShowPhotoList == true && !topic.images.isNullOrEmpty()
        }
        if (showPhotos) {
            Spacer(Modifier.height(8.dp))
            topic.images?.let { images ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = images, key = { it.normal.url }) { image ->
                        AsyncImage(
                            model = image.normal.url,
                            contentDescription = null,
                            modifier = Modifier
                                .height(320.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable {
                                    onImageClick(image.large.url)
                                },
                            contentScale = ContentScale.FillHeight
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = topic.title,
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.headlineSmallEmphasized
        )
        Spacer(Modifier.height(8.dp))
        topic.tag?.let { tag ->
            AssistChip(
                onClick = { topic.group?.let { group -> onGroupClick(group.id, tag.id) } },
                label = { Text(tag.name) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (!topic.content.isNullOrEmpty()) {
            ContentWebView(
                topic = topic,
                onImageClick = onImageClick,
                displayInvalidImageUrl = displayInvalidImageUrl,
                onOpenDeepLinkUrl = onOpenDeepLinkUrl
            )
        }
        TopicActionBar(
            topic = topic,
            isLoggedIn = isLoggedIn,
            onReact = onReact,
            onCollectClick = onCollectActionInitiated,
            onReshareStatusesClick = onReshareStatusesClick,
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun TopicTimeDisplay(createTime: LocalDateTime, editTime: LocalDateTime?) {
    var showCreateTime by rememberSaveable { mutableStateOf(true) }

    if (editTime != null && editTime != createTime) {

        LaunchedEffect(createTime, editTime) {
            while (true) {
                delay(3000L)
                showCreateTime = !showCreateTime
            }
        }

        AnimatedContent(
            targetState = showCreateTime,
            transitionSpec = {
                (fadeIn(tween(300)) togetherWith fadeOut(tween(300)))
                    .using(SizeTransform(clip = false))
            },
            label = "timeAnimation"
        ) { targetStateIsCreateTime ->
            val timeToShow = if (targetStateIsCreateTime) createTime else editTime
            val text = if (targetStateIsCreateTime) {
                timeToShow.toRelativeString(style = DateTimeStyle.FULL)
            } else {
                stringResource(
                    R.string.content_edited,
                    timeToShow.toRelativeString(style = DateTimeStyle.FULL)
                )
            }
            DateTimeText(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        DateTimeText(
            text = createTime.toRelativeString(style = DateTimeStyle.FULL),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TopicActionBar(
    topic: TopicDetail,
    isLoggedIn: Boolean,
    onReact: (Boolean) -> Unit,
    onCollectClick: () -> Unit,
    onReshareStatusesClick: (String) -> Unit,
) {
    val context = LocalContext.current
    val likeCount = topic.likeCount ?: 0
    val collectionsCount = topic.collectionsCount ?: 0
    val resharesCount = topic.resharesCount ?: 0

    val neutralContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val neutralContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    val buttonContentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

    val actionButtonColors = ButtonDefaults.filledTonalButtonColors(
        containerColor = neutralContainerColor,
        contentColor = neutralContentColor,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoggedIn) {
            val toggleColors = FilledTonalToggleButtonDefaults.colors(
                containerColor = neutralContainerColor,
                contentColor = neutralContentColor,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            val isVoted = topic.reactionType == ReactionType.TYPE_VOTE
            val isCollected = topic.isCollected == true

            Row(
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalToggleButton(
                    checked = isVoted,
                    onCheckedChange = onReact,
                    enabled = topic.reactionType != null,
                    shapes = doubeanConnectedToggleButtonShapes(index = 0, count = 2),
                    colors = toggleColors,
                    contentPadding = buttonContentPadding,
                ) {
                    Icon(
                        imageVector = if (isVoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = pluralStringResource(
                            R.plurals.likes,
                            likeCount,
                            likeCount
                        ),
                        modifier = Modifier.size(18.dp),
                    )
                    if (likeCount > 0) {
                        Spacer(modifier = Modifier.width(ToggleButtonDefaults.IconSpacing))
                        Text(
                            text = likeCount.toString(),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                FilledTonalToggleButton(
                    checked = isCollected,
                    onCheckedChange = { onCollectClick() },
                    enabled = topic.isCollected != null,
                    shapes = doubeanConnectedToggleButtonShapes(index = 1, count = 2),
                    colors = toggleColors,
                    contentPadding = buttonContentPadding,
                ) {
                    Icon(
                        imageVector = if (isCollected) {
                            Icons.Filled.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = pluralStringResource(
                            R.plurals.collections,
                            collectionsCount,
                            collectionsCount,
                        ),
                        modifier = Modifier.size(18.dp),
                    )
                    if (collectionsCount > 0) {
                        Spacer(modifier = Modifier.width(ToggleButtonDefaults.IconSpacing))
                        Text(
                            text = collectionsCount.toString(),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            if (resharesCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                DoubeanTonalButton(
                    onClick = { onReshareStatusesClick(topic.id) },
                    colors = actionButtonColors,
                    contentPadding = buttonContentPadding,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Repeat,
                        contentDescription = pluralStringResource(
                            R.plurals.reshares,
                            resharesCount,
                            resharesCount,
                        ),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text(
                        text = resharesCount.toString(),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            FilledTonalIconButton(
                onClick = { shareTopic(context, topic) },
                shapes = IconButtonDefaults.shapes(
                    shape = CircleShape,
                    pressedShape = MaterialTheme.shapes.small,
                ),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = neutralContainerColor,
                    contentColor = neutralContentColor,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.share),
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (likeCount > 0) {
                    ListItemCount(
                        iconVector = Icons.Outlined.ThumbUp,
                        count = likeCount,
                    )
                }
                if (collectionsCount > 0) {
                    ListItemCount(
                        iconVector = Icons.Outlined.BookmarkBorder,
                        count = collectionsCount,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (resharesCount > 0) {
                    DoubeanTonalButton(
                        onClick = { onReshareStatusesClick(topic.id) },
                        colors = actionButtonColors,
                        contentPadding = buttonContentPadding,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Repeat,
                            contentDescription = pluralStringResource(
                                R.plurals.reshares,
                                resharesCount,
                                resharesCount,
                            ),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            text = resharesCount.toString(),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                DoubeanTonalButton(
                    onClick = { shareTopic(context, topic) },
                    colors = actionButtonColors,
                    contentPadding = buttonContentPadding,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text(
                        text = stringResource(R.string.share),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

private fun shareTopic(context: Context, topic: TopicDetail) {
    val shareText = buildString {
        topic.group?.name?.let { append(it) }
        topic.tag?.let { append("|${it.name}") }
        if (topic.group != null || topic.tag != null) append(" ")

        append("@${topic.author.name}${context.getString(R.string.colon)} ${topic.title}\n${topic.url}")
    }
    ShareUtil.share(context = context, shareText = shareText)
}