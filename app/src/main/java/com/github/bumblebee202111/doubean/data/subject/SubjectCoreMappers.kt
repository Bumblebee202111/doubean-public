package com.github.bumblebee202111.doubean.data.subject

import com.github.bumblebee202111.doubean.core.network.model.NetworkBook
import com.github.bumblebee202111.doubean.core.network.model.NetworkBookWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkBookWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkBookWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkMovie
import com.github.bumblebee202111.doubean.core.network.model.NetworkMovieWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkMovieWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkMovieWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkMusic
import com.github.bumblebee202111.doubean.core.network.model.NetworkMusicWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkMySubject
import com.github.bumblebee202111.doubean.core.network.model.NetworkMySubjectTab
import com.github.bumblebee202111.doubean.core.network.model.NetworkRating
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubject
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectInterestStatus
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectType
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkTv
import com.github.bumblebee202111.doubean.core.network.model.NetworkTvWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkTvWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkTvWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubject
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithRank
import com.github.bumblebee202111.doubean.core.network.model.NetworkUnknownSubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.core.network.model.NetworkUserProfileSubjects
import com.github.bumblebee202111.doubean.core.network.model.subject.AbstractNetworkSubjectInterest
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSimpleCelebrity
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSubjectInterest
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSubjectInterestWithSubject
import com.github.bumblebee202111.doubean.model.subject.Book
import com.github.bumblebee202111.doubean.model.subject.Movie
import com.github.bumblebee202111.doubean.model.subject.Music
import com.github.bumblebee202111.doubean.model.subject.MySubject
import com.github.bumblebee202111.doubean.model.subject.MySubjectStatus
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectWithRank
import com.github.bumblebee202111.doubean.model.subject.SubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.model.subject.Tv

fun NetworkRating?.toRating(nullRatingReason: String): Rating {
    return if (this == null || nullRatingReason.isNotEmpty()) {
        Rating.Null(reason = nullRatingReason)
    } else {
        Rating.NonNull(value = value, max = max)
    }
}

fun NetworkRating.toNonNullRating() = Rating.NonNull(value = value, max = max)

fun NetworkRating.toRating(): Rating {
    if (count == 0) return Rating.Null(reason = "")
    return Rating.NonNull(value = value, max = max)
}

fun NetworkSubjectType.toSubjectType(): SubjectType {
    return when (this) {
        NetworkSubjectType.MOVIE -> SubjectType.MOVIE
        NetworkSubjectType.TV -> SubjectType.TV
        NetworkSubjectType.BOOK -> SubjectType.BOOK
        NetworkSubjectType.MUSIC -> SubjectType.MUSIC
        NetworkSubjectType.OTHERS -> SubjectType.UNSUPPORTED
    }
}

fun SubjectType.toNetworkSubjectType(): NetworkSubjectType {
    return when (this) {
        SubjectType.MOVIE -> NetworkSubjectType.MOVIE
        SubjectType.TV -> NetworkSubjectType.TV
        SubjectType.BOOK -> NetworkSubjectType.BOOK
        SubjectType.MUSIC -> NetworkSubjectType.MUSIC
        SubjectType.UNSUPPORTED -> NetworkSubjectType.OTHERS
    }
}

fun NetworkSubjectInterestStatus.toSubjectInterestStatus(): SubjectInterestStatus {
    return when (this) {
        NetworkSubjectInterestStatus.MARK_STATUS_ATTEND -> throw IllegalArgumentException()
        NetworkSubjectInterestStatus.MARK_STATUS_DOING -> SubjectInterestStatus.MARK_STATUS_DOING
        NetworkSubjectInterestStatus.MARK_STATUS_DONE -> SubjectInterestStatus.MARK_STATUS_DONE
        NetworkSubjectInterestStatus.MARK_STATUS_MARK -> SubjectInterestStatus.MARK_STATUS_MARK
        NetworkSubjectInterestStatus.MARK_STATUS_UNMARK -> SubjectInterestStatus.MARK_STATUS_UNMARK
    }
}

fun SubjectInterestStatus.toNetworkStatus(): NetworkSubjectInterestStatus {
    return when (this) {
        SubjectInterestStatus.MARK_STATUS_DOING -> NetworkSubjectInterestStatus.MARK_STATUS_DOING
        SubjectInterestStatus.MARK_STATUS_DONE -> NetworkSubjectInterestStatus.MARK_STATUS_DONE
        SubjectInterestStatus.MARK_STATUS_MARK -> NetworkSubjectInterestStatus.MARK_STATUS_MARK
        SubjectInterestStatus.MARK_STATUS_UNMARK -> NetworkSubjectInterestStatus.MARK_STATUS_UNMARK
    }
}

fun AbstractNetworkSubjectInterest.toSubjectInterest(): SubjectInterest {
    return SubjectInterest(
        comment = comment.takeIf(String::isNotEmpty),
        rating = rating?.toRating(),
        status = NetworkSubjectInterestStatus.of(status).toSubjectInterestStatus(),
        createTime = createTime,
    )
}

fun NetworkSubjectInterestWithSubject.toSubjectWithInterest() =
    SubjectWithInterest(
        subject = subject.toSubject(),
        interest = toSubjectInterest(),
    )

fun NetworkMovie.toMovie() = Movie(
    rating = rating.toRating(nullRatingReason),
    cardSubtitle = cardSubtitle,
    title = title,
    imageUrl = pic.normal,
    id = id,
    uri = uri
)

fun NetworkTv.toTv() = Tv(
    rating = rating.toRating(nullRatingReason),
    cardSubtitle = cardSubtitle,
    title = title,
    imageUrl = pic.normal,
    id = id,
    uri = uri
)

fun NetworkBook.toBook() = Book(
    rating = rating.toRating(nullRatingReason),
    cardSubtitle = cardSubtitle,
    title = title,
    imageUrl = pic.normal,
    id = id,
    subtitle = bookSubtitle.takeIf(String::isNotEmpty),
    uri = uri
)

fun NetworkMusic.toMusic() = Music(
    rating = rating.toRating(nullRatingReason),
    cardSubtitle = cardSubtitle,
    title = title,
    imageUrl = pic.normal,
    id = id,
    uri = uri,
    singer = singer.map(NetworkSimpleCelebrity::name)
)

fun NetworkUnknownSubject.toUnsupportedSubject() = Subject.Unsupported(
    id,
    rating = rating.toRating(nullRatingReason),
    title = title,
    cardSubtitle = cardSubtitle,
    imageUrl = pic.normal,
    uri = uri
)

fun NetworkSubject.toSubject(): Subject {
    return when (this) {
        is NetworkMovie -> toMovie()
        is NetworkTv -> toTv()
        is NetworkBook -> toBook()
        is NetworkMusic -> toMusic()
        is NetworkUnknownSubject -> toUnsupportedSubject()
    }
}

internal fun <T : Subject> T.withInterest(
    networkInterest: NetworkSubjectInterest?,
): SubjectWithInterest<T> =
    networkInterest?.toSubjectInterest()?.let {
        SubjectWithInterest(subject = this, interest = it)
    } ?: SubjectWithInterest(subject = this)

fun NetworkMovieWithInterest.toMovieWithInterest(): SubjectWithInterest<Movie> =
    Movie(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = cover.url,
        id = id,
        uri = uri
    ).withInterest(interest)

fun NetworkTvWithInterest.toTvWithInterest(): SubjectWithInterest<Tv> =
    Tv(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = cover.url,
        id = id,
        uri = uri
    ).withInterest(interest)

fun NetworkBookWithInterest.toBookWithInterest(): SubjectWithInterest<Book> =
    Book(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = cover.url,
        id = id,
        subtitle = bookSubtitle.takeIf(String::isNotEmpty),
        uri = uri
    ).withInterest(interest)

fun NetworkMusicWithInterest.toMusicWithInterest(): SubjectWithInterest<Music> =
    Music(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = cover.url,
        id = id,
        uri = uri,
        singer = singer
    ).withInterest(interest)

fun NetworkUnknownSubjectWithInterest.toUnsupportedSubjectWithInterest(): SubjectWithInterest<Subject.Unsupported> =
    Subject.Unsupported(
        id = id,
        rating = rating.toRating(nullRatingReason),
        title = title,
        cardSubtitle = cardSubtitle,
        imageUrl = cover.url,
        uri = uri
    ).withInterest(interest)

fun NetworkSubjectWithInterest.toSubjectWithInterest(): SubjectWithInterest<*> {
    return when (this) {
        is NetworkMovieWithInterest -> toMovieWithInterest()
        is NetworkBookWithInterest -> toBookWithInterest()
        is NetworkTvWithInterest -> toTvWithInterest()
        is NetworkMusicWithInterest -> toMusicWithInterest()
        is NetworkUnknownSubjectWithInterest -> toUnsupportedSubjectWithInterest()
    }
}

fun NetworkMovieWithRank.toMovieWithRank(rankValue: Int): SubjectWithRank<Movie> {
    val movie = Movie(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        uri = uri
    )
    return SubjectWithRank(subject = movie, rankValue = rankValue)
}

fun NetworkTvWithRank.toTvWithRank(rankValue: Int): SubjectWithRank<Tv> {
    val tv = Tv(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        uri = uri
    )
    return SubjectWithRank(subject = tv, rankValue = rankValue)
}

fun NetworkBookWithRank.toBookWithRank(rankValue: Int): SubjectWithRank<Book> {
    val book = Book(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        subtitle = bookSubtitle.takeIf(String::isNotEmpty),
        uri = uri
    )
    return SubjectWithRank(subject = book, rankValue = rankValue)
}

fun NetworkUnknownSubjectWithRank.toUnsupportedSubjectWithRank(rankValue: Int): SubjectWithRank<Subject.Unsupported> {
    val unsupportedSubject = Subject.Unsupported(
        id = id,
        rating = rating.toRating(nullRatingReason),
        title = title,
        cardSubtitle = cardSubtitle,
        imageUrl = pic.normal,
        uri = uri
    )
    return SubjectWithRank(subject = unsupportedSubject, rankValue = rankValue)
}

fun NetworkSubjectWithRank.toSubjectWithRank(rankValue: Int): SubjectWithRank<*> {
    return when (this) {
        is NetworkMovieWithRank -> toMovieWithRank(rankValue = rankValue)
        is NetworkBookWithRank -> toBookWithRank(rankValue = rankValue)
        is NetworkTvWithRank -> toTvWithRank(rankValue = rankValue)
        is NetworkUnknownSubjectWithRank -> toUnsupportedSubjectWithRank(rankValue = rankValue)
    }
}

private fun <T : Subject> T.withRankAndInterest(
    rankValue: Int,
    networkInterest: NetworkSubjectInterest?,
): SubjectWithRankAndInterest<T> =
    networkInterest?.toSubjectInterest()?.let {
        SubjectWithRankAndInterest(subject = this, rankValue = rankValue, interest = it)
    } ?: SubjectWithRankAndInterest(subject = this, rankValue = rankValue)

fun NetworkMovieWithRankAndInterest.toMovieWithRankAndInterest(rankValue: Int): SubjectWithRankAndInterest<Movie> =
    Movie(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        uri = uri
    ).withRankAndInterest(rankValue, interest)

fun NetworkTvWithRankAndInterest.toTvWithRankAndInterest(rankValue: Int): SubjectWithRankAndInterest<Tv> =
    Tv(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        uri = uri
    ).withRankAndInterest(rankValue, interest)

fun NetworkBookWithRankAndInterest.toBookWithRankAndInterest(rankValue: Int): SubjectWithRankAndInterest<Book> =
    Book(
        rating = rating.toRating(nullRatingReason),
        cardSubtitle = cardSubtitle,
        title = title,
        imageUrl = pic.normal,
        id = id,
        subtitle = bookSubtitle.takeIf(String::isNotEmpty),
        uri = uri
    ).withRankAndInterest(rankValue, interest)

fun NetworkUnknownSubjectWithRankAndInterest.toUnsupportedSubjectWithRankAndInterest(rankValue: Int): SubjectWithRankAndInterest<Subject.Unsupported> =
    Subject.Unsupported(
        id = id,
        rating = rating.toRating(nullRatingReason),
        title = title,
        cardSubtitle = cardSubtitle,
        imageUrl = pic.normal,
        uri = uri
    ).withRankAndInterest(rankValue, interest)

fun NetworkSubjectWithRankAndInterest.toSubjectWithRankAndInterest(rankValue: Int): SubjectWithRankAndInterest<*> {
    return when (this) {
        is NetworkMovieWithRankAndInterest -> toMovieWithRankAndInterest(rankValue = rankValue)
        is NetworkBookWithRankAndInterest -> toBookWithRankAndInterest(rankValue = rankValue)
        is NetworkTvWithRankAndInterest -> toTvWithRankAndInterest(rankValue = rankValue)
        is NetworkUnknownSubjectWithRankAndInterest -> toUnsupportedSubjectWithRankAndInterest(
            rankValue = rankValue
        )
    }
}

fun NetworkMySubject.asExternalModel(): MySubjectStatus = MySubjectStatus(
    status = NetworkSubjectInterestStatus.of(titleEng).toSubjectInterestStatus(),
    count = count,
    titleEng = titleEng,
    title = title,
    subjectCoverUrl = coverUrls.firstOrNull()
)

fun NetworkMySubjectTab.asExternalModel() = MySubject(
    interests = interests.map(NetworkMySubject::asExternalModel),
    name = tabName,
    type = NetworkSubjectType.of(type).toSubjectType()
)

fun NetworkUserProfileSubjects.toMySubjects(): List<MySubject> {
    return subject.filter { tab ->
        tab.type in setOf(
            NetworkSubjectType.MOVIE,
            NetworkSubjectType.BOOK,
            NetworkSubjectType.MUSIC
        ).map { it.value }
    }
        .map { it.asExternalModel() }
}
