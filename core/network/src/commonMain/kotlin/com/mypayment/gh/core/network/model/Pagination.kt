package com.mypayment.gh.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaginationDto(
    val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 20,
    val total: Int = 0,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("has_next") val hasNext: Boolean = false,
    @SerialName("has_prev") val hasPrev: Boolean = false
) {
    fun toInfo() = PaginationInfo(
        page = page,
        perPage = perPage,
        total = total,
        totalPages = totalPages,
        hasNext = hasNext,
        hasPrev = hasPrev
    )
}

data class PaginationInfo(
    val page: Int,
    val perPage: Int,
    val total: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrev: Boolean
)

data class PaginatedResult<T>(
    val data: List<T>,
    val pagination: PaginationInfo
)

fun defaultPagination(page: Int = 1) = PaginationInfo(
    page = page, perPage = 20, total = 0, totalPages = 1, hasNext = false, hasPrev = false
)
