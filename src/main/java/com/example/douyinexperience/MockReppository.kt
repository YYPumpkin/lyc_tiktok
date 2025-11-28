package com.example.myapplication

import kotlin.random.Random

object MockRepository {

    // 随机用的标题 & 用户名
    private val titles = listOf(
        "What’s it like to watch the sunrise alone by the sea?",
        "First trip to Tokyo: 5 must-visit spots",
        "Three days in Kyoto: hidden alleys and authentic Japanese vibes",
        "One food route to eat your way through Osaka",
        "How to see all the key sights in Shanghai in 3 days",
        "First time staying in an Airbnb: tips to avoid common traps",
        "What do you need to prepare for solo skiing in Hokkaido?",
        "7 small habits to boost happiness during travel",
        "How to plan a high cost-performance trip to Japan’s Kansai region",
        "First time traveling abroad on your own: small details you shouldn’t ignore"
    )

    private val userNames = listOf(
        "小鱼干", "高雅人士", "不吃香菜", "愛吃香菜",
        "彭于晏", "我想要兩顆西柚", "南瓜圓圓", "白日梦想家"
    )

    // 使用占位图服务当“网络图片”，不用自己找图
    private const val COVER_BASE_URL = "https://picsum.photos/400/600?random="
    private const val AVATAR_BASE_URL = "https://i.pravatar.cc/100?img="

    /**
     * 初始数据（下拉刷新也用它）
     */
    fun getInitialExperiences(): MutableList<Experience> {
        return generateExperiences(startId = 0, count = 10)
    }

    /**
     * 加载更多（上拉加载时调用）
     */
    fun loadMoreExperiences(startId: Int): List<Experience> {
        return generateExperiences(startId = startId, count = 6)
    }

    /**
     * 生成一批“看起来像网络返回”的 mock 数据
     */
    private fun generateExperiences(startId: Int, count: Int): MutableList<Experience> {
        val list = mutableListOf<Experience>()
        val random = Random(System.currentTimeMillis())

        for (i in 0 until count) {
            val id = startId + i
            val title = titles.random(random)
            val userName = userNames.random(random)
            val likeCount = random.nextInt(50, 5000)

            val imageUrl = "$COVER_BASE_URL$id"
            val avatarUrl = "$AVATAR_BASE_URL${(id % 70) + 1}" // 头像 1~70 随便循环用

            list.add(
                Experience(
                    id = id,
                    title = title,
                    userName = userName,
                    likeCount = likeCount,
                    imageUrl = imageUrl,
                    avatarUrl = avatarUrl
                )
            )
        }
        return list
    }
}
