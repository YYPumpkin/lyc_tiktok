package com.example.myapplication

data class Experience(
    val id: Int,
    val title: String,
    val userName: String,
    var likeCount: Int,      // 点赞数可以变化
    val imageUrl: String,    // 封面图 URL
    val avatarUrl: String,   // 头像 URL
    var isLiked: Boolean = false  // 是否已点赞
)
