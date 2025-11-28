# 📱 Douyin Experience Channel (Simplified) 抖音「经验频道」简版 Demo

一个使用 **Kotlin + Android Studio** 实现的「抖音经验频道」简化版 Demo，包含 **双列瀑布流、经验卡片、点赞交互、下拉刷新 / 上拉加载、搜索过滤、详情页** 等功能，并基于 Mock 数据模拟“网络加载”。

---

## ✨ 功能概览 Features

### 1. 🏠 抖音简版「经验」频道首页

- **双列瀑布流布局**  
  - 使用 `RecyclerView + StaggeredGridLayoutManager(2, VERTICAL)` 实现  
  - 卡片高度随内容和图片自适应，模拟瀑布流效果

- **经验卡片 UI**  
  - 🖼 封面图片  
  - 🧑 用户头像  
  - 📝 标题（英文旅游主题）  
  - 😎 用户名（带点梗的昵称）  
  - ❤️ 点赞图标 + 点赞数量  

---

### 2. ❤️ 点赞交互 Like Interaction

- 点击卡片右下角的图标可以：
  - 切换点赞状态（已点赞 / 未点赞）
  - 实时更新点赞数（+1 / -1，且不会减到 0 以下）
- 使用 `notifyItemChanged(position)` 精准刷新单条 item，避免整列表刷新造成卡顿

---

### 3. 🔄 数据刷新机制 Refresh & Load More

- **下拉刷新（Pull-to-Refresh）**  
  - 使用 `SwipeRefreshLayout`  
  - 模拟网络请求延迟 1s，从 `MockRepository.getInitialExperiences()` 重新获取一批数据

- **上拉加载更多（Load More）**  
  - 监听 `RecyclerView` 滚动状态  
  - 当滚动接近底部时，触发 `loadMore()`，从 `MockRepository.loadMoreExperiences()` 追加数据  
  - 使用 `isLoadingMore` 标记，防止重复触发

---

### 4. 📦 数据配置管理（Mock 数据）

- 使用 `MockRepository` 本地模拟数据源：
  - ✈️ 英文旅游相关标题（Tokyo / Kyoto / Osaka / Shanghai / Hokkaido …）
  - 😜 有梗的用户名（如 `NomadPixel`, `TicketCollector`, `FoodRadar` 等）
  - 本地图片资源 / 图片 URL
- 初始数据 + 分页数据统一通过 `Experience` 数据类管理，后续可以无缝替换为真实网络 API。

---

## 🌟 自定义优化点（加分项）

### ✅ 优化 1：🔍 关键字搜索（顶部搜索框）

- 顶部搜索框可点击，弹出 **深色风格搜索弹窗**：
  - 自定义标题 TextView：**“搜索经验”**（白色文字）
  - 深色背景输入框：白色文字 + 灰色 hint  
  - “搜索” / “重置” 按钮文字颜色可自定义（白色 / 高亮色）

- 搜索逻辑：
  - 支持按 **标题 title** 和 **用户名 userName** 模糊搜索  
  - 不区分大小写 `ignoreCase = true`  

- 数据策略：
  - 使用 `fullList` 保存完整数据
  - `adapter.setNewData(filteredList)` 更新当前展示列表
  - 关键字为空时自动恢复完整数据


### ✅ 优化 2：📖 详情页（Master–Detail 结构）

- 点击任意经验卡片 → 进入 `ExperienceDetailActivity`：
  - 全尺寸大图封面（ImageView + `adjustViewBounds` + `fitCenter`）
  - 标题、用户名、点赞数
  - 一段英文的“旅行详情说明”

- Activity 之间通过 `Intent` 传递数据字段：
  - `"title"`
  - `"userName"`
  - `"likeCount"`
  - `"imageUrl"` / `"imageResId"` 等

- 详情页布局使用 `ScrollView + LinearLayout`，支持内容滚动浏览。


## 🧱 项目结构 Project Structure

```plaintext
app/
├── java/com/example/myapplication
│   ├── MainActivity.kt              # 首页：瀑布流 + 刷新 + 加载更多 + 搜索
│   ├── ExperienceAdapter.kt         # RecyclerView 适配器：卡片绑定、点赞、点击跳转
│   ├── ExperienceDetailActivity.kt  # 详情页：大图 + 标题 + 用户名 + 点赞数 + 文案
│   ├── Experience.kt                # 数据类：一条经验的结构（id, title, userName, imageUrl, ...）
│   └── MockRepository.kt            # Mock 数据源：初始数据 + 分页数据
│
└── res/
    ├── layout/
    │   ├── activity_main.xml             # 首页整体 UI（顶部 Tab + 搜索 + 列表 + 底部导航）
    │   ├── item_experience.xml           # 单个经验卡片布局
    │   └── activity_experience_detail.xml# 详情页布局
    │
    ├── menu/
    │   └── menu_bottom_nav.xml           # 底部导航栏菜单（首页 / 朋友 / 发布 / 消息 / 我）
    │
    ├── drawable/                         # 本地图片资源（旅游封面 & 用户头像）
    └── values/
        ├── colors.xml                    # 主题颜色（深色系）
        ├── strings.xml                   # 字符串资源（App 名称、Tab 文案等）
        └── themes.xml / styles.xml       # 应用主题（如深色主题配置）
