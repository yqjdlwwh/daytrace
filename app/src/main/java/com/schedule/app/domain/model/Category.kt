package com.schedule.app.domain.model

import java.time.Instant

data class Category(
    val id: String,
    val name: String,
    val color: String? = null,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
