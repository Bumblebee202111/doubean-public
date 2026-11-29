package com.github.bumblebee202111.doubean.feature.groups.topic

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.TopicComment
import com.github.bumblebee202111.doubean.model.group.TopicDetail
import com.github.bumblebee202111.doubean.util.ShareUtil

private fun TopicComment.createShareText(
    topic: TopicDetail,
    context: Context,
): String {
    return buildString {
        topic.group?.let { group -> append(group.name) }
        topic.tag?.let { tag -> append("|" + tag.name) }
        append("@${author.name}${context.getString(R.string.colon)}${text}")
        refComment?.let { repliedTo ->
            append("${context.getString(R.string.repliedTo)}@${repliedTo.author.name}： ${repliedTo.text}")
        }
        append("${context.getString(R.string.topic)}@${topic.author.name}${context.getString(R.string.colon)}\n${topic.title} ${topic.url}\n")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicCommentActionsBottomSheet(
    comment: TopicComment,
    topic: TopicDetail,
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        ListItem(
            headlineContent = { Text(stringResource(id = R.string.share)) },
            leadingContent = {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable {
                val shareText = comment.createShareText(topic, context)
                ShareUtil.share(context, shareText)
                onDismissRequest()
            }
        )
    }
}