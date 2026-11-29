package com.github.bumblebee202111.doubean.ui.common.group

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.model.group.GroupItemWithIntroInfo

@Composable
fun SearchResultGroupItem(group: GroupItemWithIntroInfo?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        GroupItemContent(
            avatarUrl = group?.avatar,
            name = group?.name,
            memberName = group?.memberName,
            memberCount = group?.memberCount,
            descAbstract = group?.descAbstract
        )
    }
}

@Composable
fun DayRankingGroupItem(
    group: GroupItemWithIntroInfo,
    position: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val extendedColors = DoubeanTheme.extendedColors
        val topRankColor = when (position) {
            1 -> extendedColors.rankFirst
            2 -> extendedColors.rankSecond
            3 -> extendedColors.rankThird
            else -> null
        }
        val badgeModifier = if (topRankColor != null) {
            val containerAlpha = if (DoubeanTheme.isDark) 0.16f else 0.14f
            Modifier
                .size(24.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(topRankColor.copy(alpha = containerAlpha))
        } else {
            Modifier.size(24.dp)
        }
        Box(
            modifier = badgeModifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = position.toString(),
                style = if (topRankColor != null) {
                    MaterialTheme.typography.labelMediumEmphasized
                } else {
                    MaterialTheme.typography.labelMedium
                },
                color = topRankColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        GroupItemContent(
            avatarUrl = group.avatar,
            name = group.name,
            memberName = group.memberName,
            memberCount = group.memberCount,
            descAbstract = group.descAbstract
        )
    }
}

@Composable
fun GroupItemContent(
    avatarUrl: String?,
    name: String?,
    memberName: String?,
    memberCount: Int?,
    descAbstract: String?,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        LargeGroupAvatar(avatarUrl = avatarUrl)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = name ?: "",
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = (memberCount?.toString() ?: "") + (memberName ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = descAbstract ?: "",
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}