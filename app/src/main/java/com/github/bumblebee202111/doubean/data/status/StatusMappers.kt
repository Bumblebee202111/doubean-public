package com.github.bumblebee202111.doubean.data.status

import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectInterestStatus
import com.github.bumblebee202111.doubean.core.network.model.common.NetworkNonAdFeedItem
import com.github.bumblebee202111.doubean.core.network.model.common.NetworkTimeline
import com.github.bumblebee202111.doubean.core.network.model.status.NetworkStatusInterestInfo
import com.github.bumblebee202111.doubean.core.network.model.status.NetworkSubjectLabel
import com.github.bumblebee202111.doubean.core.network.model.status.NetworkSubjectStatusCard
import com.github.bumblebee202111.doubean.data.common.toFeedItem
import com.github.bumblebee202111.doubean.data.subject.toRating
import com.github.bumblebee202111.doubean.data.subject.toSubjectInterestStatus
import com.github.bumblebee202111.doubean.model.common.FeedContent
import com.github.bumblebee202111.doubean.model.common.FeedItem
import com.github.bumblebee202111.doubean.model.status.SubjectLabel
import com.github.bumblebee202111.doubean.model.status.SubjectStatusCard
import com.github.bumblebee202111.doubean.model.subject.Book
import com.github.bumblebee202111.doubean.model.subject.Movie
import com.github.bumblebee202111.doubean.model.subject.Music
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.Tv

fun NetworkTimeline.toFeedItems(): List<FeedItem<FeedContent>> {
    return items.filterIsInstance<NetworkNonAdFeedItem>().map { it.toFeedItem() }
}

fun NetworkStatusInterestInfo.toSubjectInterestStatus() =
    NetworkSubjectInterestStatus.of(status).toSubjectInterestStatus()

fun NetworkSubjectLabel.toSubjectLabel() = SubjectLabel(icon, uri, title)

fun NetworkSubjectStatusCard.toSubjectStatusCard(): SubjectStatusCard<*> {
    val resolvedRating = rating.toRating(nullRatingReason)
    val resolvedImageUrl = image?.normal?.url.orEmpty()
    val subject: Subject = when (type) {
        "movie" -> Movie(
            id = id,
            rating = resolvedRating,
            cardSubtitle = subtitle,
            title = title,
            imageUrl = resolvedImageUrl,
            uri = uri,
        )

        "tv" -> Tv(
            id = id,
            rating = resolvedRating,
            cardSubtitle = subtitle,
            title = title,
            imageUrl = resolvedImageUrl,
            uri = uri,
        )

        "book" -> Book(
            id = id,
            rating = resolvedRating,
            title = title,
            subtitle = bookSubtitle.takeIf(String::isNotEmpty),
            cardSubtitle = subtitle,
            imageUrl = resolvedImageUrl,
            uri = uri,
        )

        "music" -> Music(
            id = id,
            rating = resolvedRating,
            cardSubtitle = subtitle,
            title = title,
            imageUrl = resolvedImageUrl,
            uri = uri,
            singer = emptyList(),
        )

        else -> Subject.Unsupported(
            id = id,
            rating = resolvedRating,
            title = title,
            cardSubtitle = subtitle,
            imageUrl = resolvedImageUrl,
            uri = uri,
        )
    }
    return SubjectStatusCard(
        subject = subject,
        status = interestInfo?.toSubjectInterestStatus(),
    )
}