package com.example.myapplication

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import android.view.Gravity
import android.graphics.Color


class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var adapter: ExperienceAdapter

    // 顶部搜索条里的两个文字
    private lateinit var tvSearchHint: TextView
    private lateinit var tvSearchBtn: TextView

    // 保存完整数据，用于搜索/重置
    private val fullList = mutableListOf<Experience>()

    private var isLoadingMore = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initRecyclerView()
        initRefresh()
        initLoadMore()
        initSearch()
    }

    private fun initViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        recyclerView = findViewById(R.id.recyclerView)

        tvSearchHint = findViewById(R.id.tvSearchHint)
        tvSearchBtn = findViewById(R.id.tvSearchBtn)
    }

    private fun initRecyclerView() {
        // 初始数据
        val initialData = MockRepository.getInitialExperiences()

        // 保存一份完整列表，给搜索用
        fullList.clear()
        fullList.addAll(initialData)

        adapter = ExperienceAdapter(initialData.toMutableList())

        val layoutManager = StaggeredGridLayoutManager(
            2,
            StaggeredGridLayoutManager.VERTICAL
        )
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter

        // 小优化：缓存
        recyclerView.setHasFixedSize(true)
        recyclerView.setItemViewCacheSize(20)
        recyclerView.itemAnimator = null
    }

    // 下拉刷新
    private fun initRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            handler.postDelayed({
                val newData = MockRepository.getInitialExperiences()

                fullList.clear()
                fullList.addAll(newData)

                adapter.setNewData(newData)
                swipeRefreshLayout.isRefreshing = false
            }, 1000)
        }
    }

    // 上拉加载更多
    private fun initLoadMore() {
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                if (dy <= 0) return

                val layoutManager = rv.layoutManager as StaggeredGridLayoutManager
                val lastVisiblePositions = layoutManager.findLastVisibleItemPositions(null)
                val lastVisiblePos = lastVisiblePositions.maxOrNull() ?: 0
                val totalCount = adapter.itemCount

                if (!isLoadingMore && lastVisiblePos >= totalCount - 4) {
                    loadMore()
                }
            }
        })
    }

    private fun loadMore() {
        isLoadingMore = true
        handler.postDelayed({
            val startId = adapter.itemCount
            val moreData = MockRepository.loadMoreExperiences(startId)

            // 追加到完整数据和当前列表
            fullList.addAll(moreData)
            adapter.addMoreData(moreData)

            isLoadingMore = false
        }, 1000)
    }

    // ========= 搜索功能 =========

    private fun initSearch() {
        // 点击中间提示文字
        tvSearchHint.setOnClickListener {
            showSearchDialog()
        }
        // 点击右边“搜索”
        tvSearchBtn.setOnClickListener {
            showSearchDialog()
        }
    }

    private fun showSearchDialog() {
        // 1. 创建一个深色的输入框
        val editText = EditText(this).apply {
            hint = "Enter keywords, such as Tokyo/seaside/First"

            // 字体颜色 / 提示颜色
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#888888"))

            // 背景色（深色块）
            setBackgroundColor(android.graphics.Color.parseColor("#222531"))

            // 内边距好看一点
            val padding = (16 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }

        // 2. 自定义标题 TextView（用来显示“搜索经验”四个字）
        val titleView = TextView(this).apply {
            text = "搜索经验"
            setTextColor(Color.WHITE)      // ← 这里控制标题“搜索经验”的颜色
            textSize = 16f

            val horizontal = (20 * resources.displayMetrics.density).toInt()
            val verticalTop = (16 * resources.displayMetrics.density).toInt()
            val verticalBottom = (8 * resources.displayMetrics.density).toInt()
            setPadding(horizontal, verticalTop, horizontal, verticalBottom)

            gravity = Gravity.START or Gravity.CENTER_VERTICAL
        }

        // 3. 用 AlertDialog.Builder 创建一个对话框，使用自定义标题
        val dialog = AlertDialog.Builder(this)
            .setCustomTitle(titleView)   // ★ 用自定义标题，而不是 setTitle("搜索经验")
            .setView(editText)
            .setPositiveButton("搜索") { _, _ ->
                val keyword = editText.text.toString()
                filterByKeyword(keyword)
            }
            .setNegativeButton("重置") { _, _ ->
                filterByKeyword("")
            }
            .create()

        // 4. 把整个对话框背景也改成深色 + 调整按钮文字颜色
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawable(
                android.graphics.drawable.ColorDrawable(
                    android.graphics.Color.parseColor("#181A24")   // 深一点的灰黑
                )
            )

            val positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // 搜索 / 重置：白色
            positive.setTextColor(android.graphics.Color.parseColor("#ffffff"))
            negative.setTextColor(android.graphics.Color.parseColor("#ffffff"))
        }

        dialog.show()
    }



    private fun filterByKeyword(keyword: String) {
        if (keyword.isBlank()) {
            // 关键字为空：恢复全部列表
            adapter.setNewData(fullList)
        } else {
            val filtered = fullList.filter { item ->
                item.title.contains(keyword, ignoreCase = true) ||
                        item.userName.contains(keyword, ignoreCase = true)
            }
            adapter.setNewData(filtered)
        }
        recyclerView.scrollToPosition(0)
    }
}
