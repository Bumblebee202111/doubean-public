package com.github.bumblebee202111.doubean.model.subject

import java.time.LocalDateTime

data class SubjectInterest(
    val comment: String?,
    val rating: Rating?,
    val status: SubjectInterestStatus,
    val createTime: LocalDateTime? = null,
)