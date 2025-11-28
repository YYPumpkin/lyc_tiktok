package com.example.myapplication

import android.content.Intent              // ★ 新增
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import kotlin.math.max

class ExperienceAdapter(
    private val data: MutableList<Experience>
) : RecyclerView.Adapter<ExperienceAdapter.ExpViewHolder>() {

    inner class ExpViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCover: ImageView = itemView.findViewById(R.id.ivCover)
        val ivAvatar: ImageView = itemView.findViewById(R.id.ivAvatar)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvLikeCount: TextView = itemView.findViewById(R.id.tvLikeCount)
        val ivLike: ImageView = itemView.findViewById(R.id.ivLike)
    }

    // 创建 ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_experience, parent, false)
        return ExpViewHolder(view)
    }

    // 绑定数据
    override fun onBindViewHolder(holder: ExpViewHolder, position: Int) {
        val item = data[position]

        // 文本
        holder.tvTitle.text = item.title
        holder.tvUserName.text = item.userName
        holder.tvLikeCount.text = item.likeCount.toString()

        // 封面图（如果你现在用本地资源，这里改成 setImageResource）
        holder.ivCover.load(item.imageUrl) {
            crossfade(true)
        }

        // 头像
        holder.ivAvatar.load(item.avatarUrl) {
            crossfade(true)
        }

        // 根据点赞状态切换图标
        val likeIconRes = if (item.isLiked) {
            android.R.drawable.btn_star_big_on
        } else {
            android.R.drawable.btn_star_big_off
        }
        holder.ivLike.setImageResource(likeIconRes)

        // 点赞点击事件：切换状态 + 数字
        holder.ivLike.setOnClickListener {
            item.isLiked = !item.isLiked
            if (item.isLiked) {
                item.likeCount += 1
            } else {
                item.likeCount = max(0, item.likeCount - 1)
            }
            // 立即刷新当前这一项
            notifyItemChanged(position)
        }

        // ★★★ 新增：点击整张卡片，跳转到详情页 ★★★
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ExperienceDetailActivity::class.java).apply {
                putExtra("title", item.title)
                putExtra("userName", item.userName)
                putExtra("likeCount", item.likeCount)
                // 如果你希望详情页显示大图 / 头像，也一起传过去：
                putExtra("imageUrl", item.imageUrl)
                putExtra("avatarUrl", item.avatarUrl)
            }
            context.startActivity(intent)
        }
    }

    // 总数
    override fun getItemCount(): Int = data.size

    // 下拉刷新：替换数据
    fun setNewData(newList: List<Experience>) {
        data.clear()
        data.addAll(newList)
        notifyDataSetChanged()
    }

    // 上拉加载更多：在末尾追加数据
    fun addMoreData(moreList: List<Experience>) {
        val start = data.size
        data.addAll(moreList)
        notifyItemRangeInserted(start, moreList.size)
    }
}
