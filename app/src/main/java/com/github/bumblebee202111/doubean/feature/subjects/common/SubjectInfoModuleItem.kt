package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.ImageItem
import com.github.bumblebee202111.doubean.model.PhotoList
import com.github.bumblebee202111.doubean.model.SizedImage
import com.github.bumblebee202111.doubean.model.SizedPhoto
import com.github.bumblebee202111.doubean.model.subject.BookSeries
import com.github.bumblebee202111.doubean.model.subject.BookVersions
import com.github.bumblebee202111.doubean.model.subject.Celebrity
import com.github.bumblebee202111.doubean.model.subject.CreditList
import com.github.bumblebee202111.doubean.model.subject.MovieTrailer
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.RecommendSubject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestWithUser
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestWithUserList
import com.github.bumblebee202111.doubean.model.subject.SubjectReview
import com.github.bumblebee202111.doubean.model.subject.SubjectReviewList
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.user.User
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectRatingBar
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectRatingBarSize
import com.github.bumblebee202111.doubean.ui.component.DateTimeText
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBar
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBarSize
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTonalButton
import com.github.bumblebee202111.doubean.ui.component.ExpandCollapseText
import com.github.bumblebee202111.doubean.ui.component.ListItemCount
import com.github.bumblebee202111.doubean.ui.component.ListItemImages
import com.github.bumblebee202111.doubean.ui.component.UserProfileImage
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes
import com.github.bumblebee202111.doubean.ui.component.preferenceItemColors
import com.github.bumblebee202111.doubean.util.DateTimeStyle
import com.github.bumblebee202111.doubean.util.toRelativeString
import java.time.LocalDateTime

enum class CountType(val icon: ImageVector) {
    REACTIONS(Icons.AutoMirrored.Outlined.Reply),
    USEFUL(Icons.Outlined.ThumbUp),
    RESHARES(Icons.Outlined.Repeat);
}

private const val CollapsedTextMaxLines = 4
private const val CollapsedSongsCount = 5
private const val PreviewReviewsCount = 3
private val TrackNumberPrefixRegex = Regex("^\\d+[.\\s、）)\\-].*")

fun LazyListScope.subjectGenericModuleItem(
    titleResId: Int,
    body: @Composable ColumnScope.() -> Unit,
    total: Int? = null,
) {
    item {
        SubjectModuleContainer(
            titleResId = titleResId,
            body = body,
            modifier = Modifier.padding(vertical = 16.dp),
            total = total
        )
    }
}

fun LazyListScope.subjectInfoIntroModuleItem(intro: String) {
    if (intro.isBlank()) return

    subjectGenericModuleItem(
        titleResId = R.string.subject_module_title_intro,
        body = {
            ExpandCollapseText(
                text = intro,
                maxLines = CollapsedTextMaxLines,
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    )
}

fun LazyListScope.subjectInfoSongsModuleItem(songs: List<String>) {
    if (songs.isEmpty()) return

    subjectGenericModuleItem(
        titleResId = R.string.subject_item_title_music_album_items,
        total = songs.size,
        body = {
            var expanded by rememberSaveable(songs) { mutableStateOf(false) }
            val hasLeadingNumbers = remember(songs) {
                songs.any { it.trimStart().matches(TrackNumberPrefixRegex) }
            }
            val visibleSongs = if (expanded || songs.size <= CollapsedSongsCount) {
                songs
            } else {
                songs.take(CollapsedSongsCount)
            }
            val itemColors = preferenceItemColors()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                visibleSongs.forEachIndexed { index, song ->
                    SegmentedListItem(
                        shapes = ListItemDefaults.segmentedShapes(
                            index = index,
                            count = visibleSongs.size,
                        ),
                        colors = itemColors,
                        leadingContent = if (!hasLeadingNumbers) {
                            {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            null
                        },
                        content = {
                            Text(
                                text = song.trim(),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            if (songs.size > CollapsedSongsCount) {
                DoubeanTextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (expanded) R.string.collapse else R.string.expand
                        )
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    )
}

fun LazyListScope.subjectInfoCelebritiesModuleItem(
    creditList: CreditList,
    onCelebrityClick: (uri: String) -> Unit = {},
) {
    if (creditList.total == 0) return

    subjectGenericModuleItem(
        titleResId = R.string.subject_module_title_celebrities,
        body = {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                
                items(
                    items = creditList.items,
                    key = { "${it.id}_${it.character}" }
                ) { celebrity ->
                    SubjectInfoCelebrity(
                        celebrity = celebrity,
                        onClick = { onCelebrityClick(celebrity.uri) }
                    )
                }
            }
        },
        total = creditList.total
    )
}

fun LazyListScope.subjectInfoTrailersModuleItem(
    trailers: List<MovieTrailer>,
    photoList: PhotoList,
    onImageClick: (url: String) -> Unit,
    onTrailerClick: (trailer: MovieTrailer) -> Unit,
) {
    if (trailers.isEmpty() && photoList.photos.isEmpty()) return

    subjectGenericModuleItem(
        titleResId = R.string.subject_module_title_trailers,
        body = {
            val trailerHeightModifier = Modifier
                .height(160.dp)
                .clip(MaterialTheme.shapes.extraSmall)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                items(items = trailers, key = { it.id }) { trailer ->
                    Box(
                        modifier = trailerHeightModifier
                            .clickable { onTrailerClick(trailer) }
                    ) {
                        AsyncImage(
                            model = trailer.coverUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillHeight
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(44.dp),
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(id = R.string.play_trailer),
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
                items(items = photoList.photos, key = { it.image.normal.url }) {
                    AsyncImage(
                        model = it.image.normal.url,
                        contentDescription = null,
                        modifier = trailerHeightModifier.clickable {
                            onImageClick(it.image.large.url)
                        },
                        contentScale = ContentScale.FillHeight
                    )
                }
            }
        },
        total = photoList.total
    )
}

fun LazyListScope.subjectInfoInterestsModuleItem(
    interestList: SubjectInterestWithUserList,
    onUserClick: (String) -> Unit,
    sortType: InterestSortType = InterestSortType.DEFAULT,
    onSortChange: ((InterestSortType) -> Unit)? = null,
) {
    item {
        Surface(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            SubjectModuleContainer(
                titleResId = R.string.subject_module_title_interests,
                body = {
                    InterestList(
                        interests = interestList.interests,
                        onUserClick = onUserClick
                    )
                },
                modifier = Modifier.padding(vertical = 16.dp),
                total = interestList.total,
                headerSlot = if (onSortChange != null) {
                    {
                        InterestSortToggle(
                            currentSort = sortType,
                            onSortChange = onSortChange
                        )
                    }
                } else null
            )
        }
    }
}

fun LazyListScope.subjectInfoReviewsModuleItem(
    subjectType: SubjectType,
    reviews: SubjectReviewList,
    onReviewClick: (reviewId: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
    onViewAllClick: () -> Unit,
) {
    if (reviews.reviews.isEmpty()) return
    val titleResId = subjectType.reviewTitleResId ?: return
    val previewReviews = reviews.reviews.take(PreviewReviewsCount)
    val hasMore = reviews.reviews.size > PreviewReviewsCount

    item(key = "reviews") {
        SubjectModuleContainer(
            titleResId = titleResId,
            total = reviews.total.takeIf { it > 0 },
            modifier = Modifier.padding(vertical = 16.dp),
            body = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    previewReviews.forEach { review ->
                        SubjectReviewCard(
                            review = review,
                            onReviewClick = onReviewClick,
                            onUserClick = onUserClick,
                        )
                    }
                    if (hasMore) {
                        DoubeanTonalButton(
                            onClick = onViewAllClick,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.view_all_reviews,
                                    reviews.total.coerceAtLeast(reviews.reviews.size),
                                )
                            )
                        }
                    }
                }
            },
        )
    }
}

fun LazyListScope.subjectInfoBookSeriesModuleItem(
    series: BookSeries,
    onClick: () -> Unit,
) {
    item {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CollectionsBookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = series.publisherBasic,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.book_series_total_count, series.totalNumber),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun LazyListScope.subjectInfoBookVersionsModuleItem(
    versions: BookVersions,
    onBookClick: (String) -> Unit,
) {
    if (versions.versions.isEmpty()) return
    subjectGenericModuleItem(
        titleResId = R.string.title_book_all_versions,
        total = versions.total,
        body = {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = versions.versions, key = { it.id }) { version ->
                    Box(modifier = Modifier.clickable { onBookClick(version.id) }) {
                        SimpleSubjectItemContent(
                            imageUrl = version.imageUrl,
                            title = version.title,
                            rating = version.rating,
                            subtitle = version.cardSubtitle.split("/").lastOrNull()?.trim()
                        )
                    }
                }
            }
        }
    )
}

fun LazyListScope.subjectInfoRecommendModuleItem(
    subjectType: SubjectType,
    recommendations: List<RecommendSubject>,
    onRecommendSubjectClick: (subject: RecommendSubject) -> Unit,
) {
    if (recommendations.isEmpty()) return

    item(contentType = "recommendations") {
        val title = getLikeRecommendTitle(subjectType)
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = recommendations, key = { it.id }) { subject ->
                    Box(modifier = Modifier.clickable { onRecommendSubjectClick(subject) }) {
                        SimpleSubjectItemContent(
                            imageUrl = subject.imageUrl,
                            title = subject.title,
                            rating = subject.rating
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectModuleContainer(
    @StringRes titleResId: Int,
    body: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    total: Int? = null,
    headerSlot: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = titleResId),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.weight(1f))

            if (headerSlot != null) {
                headerSlot()
                if (total != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }

            total?.let {
                Text(text = it.toString(), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.size(12.dp))
        body()
    }
}

@Composable
private fun InterestList(
    interests: List<SubjectInterestWithUser>,
    onUserClick: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        interests.forEachIndexed { index, interest ->
            if (index > 0) {
                Spacer(modifier = Modifier.size(16.dp))
            }
            InterestItem(interest = interest, onUserClick = onUserClick)
            if (index < interests.lastIndex) {
                Spacer(modifier = Modifier.size(16.dp))
                DoubeanHorizontalDivider()
            }
        }
    }
}

@Composable
private fun InterestItem(
    interest: SubjectInterestWithUser,
    onUserClick: (String) -> Unit,
) {
    Column {
        Row {
            UserProfileImage(
                url = interest.user.avatar,
                size = 40.dp,
                onClick = { onUserClick(interest.user.id) }
            )
            Spacer(modifier = Modifier.size(8.dp))
            Column {
                Text(
                    text = interest.user.name,
                    modifier = Modifier.clickable {
                        onUserClick(interest.user.id)
                    },
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
                Spacer(modifier = Modifier.size(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    interest.rating?.let {
                        SubjectRatingBar(
                            rating = it,
                            size = SubjectRatingBarSize.Compact
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                    }
                    DateTimeText(
                        text = interest.createTime.toRelativeString(style = DateTimeStyle.ABBREVIATED)
                    )
                }
            }
        }

        interest.comment?.let { comment ->
            Spacer(modifier = Modifier.size(12.dp))
            ExpandCollapseText(
                text = comment,
                maxLines = CollapsedTextMaxLines,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        ListItemCount(
            iconVector = Icons.Outlined.ThumbUp,
            count = interest.voteCount
        )
    }
}

@Composable
private fun SubjectInfoCelebrity(
    celebrity: Celebrity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = celebrity.avatarUrl,
            contentDescription = null,
            modifier = Modifier
                .width(80.dp)
                .height(112.dp)
                .clip(MaterialTheme.shapes.small),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = celebrity.name,
            style = MaterialTheme.typography.bodySmallEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = celebrity.character,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SubjectReviewCard(
    review: SubjectReview,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    onReviewClick: (reviewId: String) -> Unit = {},
    onUserClick: (userId: String) -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = {
            onReviewClick(review.id)
        },
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(Modifier.padding(16.dp)) {
            ReviewHeader(review = review, onUserClick = onUserClick)

            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = review.title,
                style = MaterialTheme.typography.titleSmallEmphasized,
            )
            Spacer(modifier = Modifier.size(4.dp))

            ExpandCollapseText(
                text = review.abstract,
                maxLines = CollapsedTextMaxLines,
                style = MaterialTheme.typography.bodyMedium
            )

            if (review.photos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                ListItemImages(images = review.photos.map(SizedPhoto::image))
            }

            if (review.reactionsCount > 0 || review.usefulCount > 0 || review.resharesCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                ReviewStats(review = review)
            }
        }
    }
}

@Composable
private fun ReviewHeader(
    review: SubjectReview,
    onUserClick: (userId: String) -> Unit,
) {
    val statusActionResId =
        review.subjectType.statusActionTextResIds[SubjectInterestStatus.MARK_STATUS_DONE]
    val nonNullRating = (review.rating as? Rating.NonNull)?.takeIf { it.value > 0f && it.max > 0 }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserProfileImage(
            url = review.user.avatar,
            size = 28.dp,
            onClick = { onUserClick(review.user.id) },
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = review.user.name,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { onUserClick(review.user.id) },
                )
                Spacer(modifier = Modifier.width(8.dp))
                DateTimeText(
                    text = review.createTime.toRelativeString(style = DateTimeStyle.ABBREVIATED),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (statusActionResId != null || nonNullRating != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    statusActionResId?.let { resId ->
                        Text(
                            text = stringResource(id = resId),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    nonNullRating?.let { rating ->
                        DoubeanRatingBar(
                            rating = (rating.value / rating.max * 5f).coerceIn(0f, 5f),
                            size = DoubeanRatingBarSize.Small,
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun ReviewStats(review: SubjectReview) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOfNotNull(
            review.reactionsCount.takeIf { it > 0 }?.let { CountType.REACTIONS to it },
            review.usefulCount.takeIf { it > 0 }?.let { CountType.USEFUL to it },
            review.resharesCount.takeIf { it > 0 }?.let { CountType.RESHARES to it }
        ).forEach { (type, count) ->
            ListItemCount(
                iconVector = type.icon,
                count = count
            )
        }
    }
}

private val InterestSortOptions = listOf(
    InterestSortType.DEFAULT to R.string.interest_sort_default,
    InterestSortType.HOT to R.string.interest_sort_hot,
)

@Composable
private fun InterestSortToggle(
    currentSort: InterestSortType,
    onSortChange: (InterestSortType) -> Unit,
) {
    val toggleColors = FilledTonalToggleButtonDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )

    Row(
        modifier = Modifier.selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        InterestSortOptions.forEachIndexed { index, (sortType, labelResId) ->
            val isSelected = currentSort == sortType
            FilledTonalToggleButton(
                checked = isSelected,
                onCheckedChange = { checked ->
                    if (checked) {
                        onSortChange(sortType)
                    }
                },
                modifier = Modifier
                    .heightIn(min = ButtonDefaults.ExtraSmallContainerHeight)
                    .semantics { role = Role.RadioButton },
                shapes = doubeanConnectedToggleButtonShapes(
                    index = index,
                    count = InterestSortOptions.size,
                ),
                colors = toggleColors,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(labelResId),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun getTypeUnit(type: SubjectType): String {
    return type.unitResId?.let { stringResource(it) } ?: ""
}

@Composable
private fun getTypeName(type: SubjectType): String {
    return type.typeNameResId?.let { stringResource(it) } ?: ""
}

@Composable
private fun getLikeRecommendTitle(subjectType: SubjectType): String {
    val unit = getTypeUnit(subjectType)
    val typeName = getTypeName(subjectType)
    return stringResource(R.string.like_recommend, unit + typeName)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectReviewsSheet(
    subjectType: SubjectType,
    reviews: SubjectReviewList,
    onDismissRequest: () -> Unit,
    onReviewClick: (reviewId: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
) {
    val titleResId = subjectType.reviewTitleResId ?: return
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = titleResId),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
                Spacer(modifier = Modifier.weight(1f))
                if (reviews.total > 0) {
                    Text(
                        text = reviews.total.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = reviews.reviews, key = { it.id }) { review ->
                    SubjectReviewCard(
                        review = review,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        onReviewClick = { reviewId ->
                            onDismissRequest()
                            onReviewClick(reviewId)
                        },
                        onUserClick = { userId ->
                            onDismissRequest()
                            onUserClick(userId)
                        },
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SubjectReviewCardPreview() {
    SubjectReviewCard(
        review = SubjectReview(
            rating = null,
            usefulCount = 213,
            sharingUrl = "",
            title = "title",
            url = "url",
            abstract = "213",
            uri = "",
            photos = listOf(
                SizedPhoto(
                    id = "0",
                    description = "",
                    image = SizedImage(
                        ImageItem(
                            height = 1,
                            size = null,
                            url = "https:
                            width = 1
                        ),
                        ImageItem(
                            height = 1,
                            size = null,
                            url = "https:
                            width = 1
                        )
                    ), false, ""
                )
            ),
            reactionsCount = 123,
            commentsCount = 12312,
            user = User("213", "etho", name = "Ethos", avatar = "", uri = "", alt = ""),
            createTime = LocalDateTime.now(),
            resharesCount = 1,
            id = "0",
            subjectType = SubjectType.MOVIE,
        ),
        onUserClick = {}
    )
}