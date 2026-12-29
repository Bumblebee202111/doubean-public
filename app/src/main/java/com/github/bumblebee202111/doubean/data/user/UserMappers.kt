package com.github.bumblebee202111.doubean.data.user

import com.github.bumblebee202111.doubean.core.network.model.NetworkSimpleUser
import com.github.bumblebee202111.doubean.core.network.model.fangorns.NetworkOwner
import com.github.bumblebee202111.doubean.core.network.model.fangorns.NetworkProfileImage
import com.github.bumblebee202111.doubean.core.network.model.fangorns.NetworkUser
import com.github.bumblebee202111.doubean.core.network.model.fangorns.NetworkUserDetail
import com.github.bumblebee202111.doubean.data.db.model.UserEntity
import com.github.bumblebee202111.doubean.model.SimpleUser
import com.github.bumblebee202111.doubean.model.user.HiddenTypeInProfile
import com.github.bumblebee202111.doubean.model.user.ProfileImage
import com.github.bumblebee202111.doubean.model.user.User
import com.github.bumblebee202111.doubean.model.user.UserDetail

fun NetworkUserDetail.toUserDetail() = UserDetail(
    id = id,
    uid = uid,
    name = name,
    avatar = avatar,
    registerTime = registerTime,
    movieCollectedCount = movieCollectedCount,
    bookCollectedCount = bookCollectedCount,
    musicCollectedCount = musicCollectedCount,
    hasCommunityContribution = hasCommunityContribution,
    ipLocation = ipLocation,
    hometown = hometown?.name,
    location = location?.name,
    hiddenTypesInProfile = hiddenTypesInProfile.map(HiddenTypeInProfile::fromString),
    profileHidingReason = profileHidingReason,
    intro = intro,
    profileBanner = profileBanner.toProfileImage(),
)

fun UserEntity.toUser() = User(
    id = id, uid = uid, name = name, avatar = avatar, uri = uri, alt = url
)


fun NetworkUser.toUserEntity() =
    UserEntity(id = id, uid = uid, name = name, avatar = avatar, uri = uri, url = alt)

fun NetworkUserDetail.toUserEntity() =
    UserEntity(id = id, uid = uid, name = name, avatar = avatar, uri = uri, url = alt)

fun NetworkUser.toUser() =
    User(id = id, uid = uid, name = name, avatar = avatar, uri = uri, alt = alt)

fun NetworkOwner.toUser() =
    User(id = id, uid = id, name = name, avatar = avatar, uri = uri, alt = alt)

fun NetworkSimpleUser.toSimpleUser() = SimpleUser(id = id, name = name, avatar = avatar)

fun NetworkProfileImage.toProfileImage() = ProfileImage(
    color = color,
    isDefault = isDefault,
    large = large,
    normal = normal
)
