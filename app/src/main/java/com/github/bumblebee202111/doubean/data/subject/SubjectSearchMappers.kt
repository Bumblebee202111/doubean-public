package com.github.bumblebee202111.doubean.data.subject

import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectType
import com.github.bumblebee202111.doubean.core.network.model.search.NetworkBaseSearchItem
import com.github.bumblebee202111.doubean.core.network.model.search.NetworkSearchResult
import com.github.bumblebee202111.doubean.core.network.model.search.NetworkSubjectSearchResults
import com.github.bumblebee202111.doubean.core.network.model.search.NetworkSubjectSubTag
import com.github.bumblebee202111.doubean.model.subject.SearchResultSubjectItem
import com.github.bumblebee202111.doubean.model.subject.SubjectSearchResult
import com.github.bumblebee202111.doubean.model.subject.SubjectSubTag
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectsSearchType

fun NetworkSubjectSubTag.toSubjectSubTag() = type.toApiSubjectsSearchType()?.let {
    SubjectSubTag(
        name = name, total = total, type = it
    )
}

fun NetworkSubjectSearchResults.toSubjectSearchResult(): SubjectSearchResult {
    val banned = banned.takeIf { it.isNotEmpty() }
    val items =
        subjects.items.toSearchResultSubjectItems().filter { it.type != SubjectType.UNSUPPORTED }
    val allSupportedTypes = SubjectsSearchType.entries.map(
        SubjectsSearchType::toApiSubjectsSearchType
    )
        .toSet()
    val currentSupportedTypes =
        types?.filter { it.type in allSupportedTypes }?.mapNotNull { it.toSubjectSubTag() }
    val initialType =
        types?.firstOrNull()?.takeIf { it.type in allSupportedTypes }?.toSubjectSubTag()?.type
    return SubjectSearchResult(
        banned = banned,
        items = items,
        types = currentSupportedTypes,
        initialType = initialType
    )
}

fun SubjectsSearchType.toApiSubjectsSearchType(): String = this.apiValue

fun String.toApiSubjectsSearchType(): SubjectsSearchType? =
    SubjectsSearchType.entries.find { it.apiValue == this }

fun NetworkSearchResult.SearchResultSubject.toSearchResultSubjectItem(): SearchResultSubjectItem {
    return with(target) {
        SearchResultSubjectItem(
            hasLinewatch = hasLinewatch,
            controversyReason = target.controversyReason,
            title = title,
            abstract = abstract.takeIf(String::isNotEmpty),
            uri = uri,
            coverUrl = coverUrl,
            year = year,
            cardSubtitle = cardSubtitle,
            id = id,
            nullRatingReason = nullRatingReason,
            rating = rating.toRating(nullRatingReason),
            type = NetworkSubjectType.of(targetType).toSubjectType()
        )
    }
}

fun List<NetworkSearchResult<NetworkBaseSearchItem>>.toSearchResultSubjectItems() =
    mapNotNull { searchResult ->
        (searchResult as? NetworkSearchResult.SearchResultSubject)?.toSearchResultSubjectItem()
    }
