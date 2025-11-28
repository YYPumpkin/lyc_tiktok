package com.example.myapplication

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load   // ★ 记得导入 Coil

class ExperienceDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_experience_detail)

        val ivCover = findViewById<ImageView>(R.id.ivDetailCover)
        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvUserName = findViewById<TextView>(R.id.tvDetailUserName)
        val tvLikes = findViewById<TextView>(R.id.tvDetailLikes)
        val tvContent = findViewById<TextView>(R.id.tvDetailContent)

        // 从 Intent 中取出数据（同时兼容 URL 和 本地 resId）
        val title = intent.getStringExtra("title") ?: ""
        val userName = intent.getStringExtra("userName") ?: ""
        val likeCount = intent.getIntExtra("likeCount", 0)

        val imageUrl = intent.getStringExtra("imageUrl")           // 你在 Adapter 里 putExtra("imageUrl", item.imageUrl)
        val imageResId = intent.getIntExtra("imageResId", 0)       // 如果以后传本地 drawable，用这个

        tvTitle.text = title
        tvUserName.text = userName
        tvLikes.text = "$likeCount likes"

        // ★ 优先用 URL（网络 / 本地路径），否则用本地资源 ID
        when {
            !imageUrl.isNullOrBlank() -> {
                ivCover.load(imageUrl) {
                    crossfade(true)
                }
            }
            imageResId != 0 -> {
                ivCover.setImageResource(imageResId)
            }
            else -> {
                // 实在没有，就可以设个占位图（可选）
                // ivCover.setImageResource(R.drawable.your_placeholder)
            }
        }

        // 简单一点的“详情内容”，你可以自己写更具体的
        tvContent.text = """
            Example:

            $title

            This trip mainly focuses on this topic. I planned the route, transportation and budget carefully, and here are some small tips and personal experiences that might help you plan your own journey.
        """.trimIndent()
    }
}
