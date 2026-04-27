package com.mytvonline.app.data.model

data class Category(
    val categoryId: String,
    val categoryName: String,
    val parentId: Int = 0
)
