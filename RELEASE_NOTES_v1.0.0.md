# ShaftR18G v1.0.0

The first release.

**Derived from [CeuiLiSA/Pixiv-Shaft](https://github.com/CeuiLiSA/Pixiv-Shaft), `classic` branch `85e62a2` (v4.9.14).**

Every original feature (recommended feed, rankings, tags, bookmarks, FANBOX, pixiv COMIC, novel reader,
batch download, AI upscaling, smart cut-out, manga translation, ugoira interpolation, multi-account
switching, network self-check) is retained. On top of that, the whole R-18G pipeline has been wired up.

---

## New

### R-18 and R-18G badges are distinguished

Pixiv's `x_restrict` has two values: `1` = R-18, `2` = R-18G.
The original app shows both as `R-18`; this build shows them separately.

### Home R page can be switched to G-only

Settings → Appearance → "R page shows R-18G only".
When enabled, all five rankings are replaced with their G counterparts:

| Original | Becomes |
|---|---|
| Daily R / Weekly R / Male R / Female R / AI R | Daily G / Weekly G / Male G / Female G / AI G |

"Weekly G" uses Pixiv's official `week_r18g` ranking natively; the other four are filtered client-side
from the corresponding R18 rankings by `x_restrict == 2`.

### Home recommendations can be R-18G-only

Settings → Browsing & Search → "Home feed shows R-18G works only".
The entire feed (illust / manga / novel) keeps only R-18G works.

### Discovery shelves controlled independently

Settings → Browsing & Search → "R18G boost (Discovery)" master switch + three child switches:

- "Latest" shows R-18G only
- "Hot now" shows R-18G only
- "Most bookmarked this month" shows R-18G only

The child switches are gated by the master switch and apply to all three tabs (illust / manga / novel).

### Search gains an "R-18G only" filter

Search → Filter → Other conditions → R-18 restriction: four options become five.

### Search auto-fill

With the R-18G filter, a whole page (30 items) can be filtered down to 0, leaving the list empty and
unscrollable (so "load more" never triggers). With auto-fill on, when the filtered page has fewer
items than the target, the next page is fetched and merged automatically.

| Item | Description |
|---|---|
| Target count | Presets 30 / 60 / 90 / 120 / 240, plus custom input (max 3000) |
| Page cap | 10 pages |
| Applies to | "R-18G only" search mode only |
| Popularity sort | Off by default (each extra page burns one borrowed-account quota); needs explicit opt-in |

### New "18G" settings category

An 11th category on the settings home page, gathering the scattered R-18G switches in one place.
It stays in sync with the original locations (both read/write the same fields).

---

## Fixes

| Issue | Fix |
|---|---|
| "System file manager not found" when picking a custom download folder | Package visibility on targetSdk ≥ 30 made `resolveActivity` unable to see DocumentsUI. Added the `<queries>` declaration and fall back to an implicit intent when resolution fails |
| Version `A1.0.0` made "check for updates" always report an update | `isNewerVersion` now extracts numeric segments with a regex |

---

## Install

- Package name `nina.pixiv18g.pshaft`; coexists with upstream Shaft (`ceui.pixiv.pshaft`) and the official Pixiv app
- You need to sign in to your Pixiv account on first launch
- To see R-18 content, enable R-18 browsing on your Pixiv account web settings

---

## Known limitations

- **R-18G content is inherently scarce.** Pixiv only produces a limited number of G-rated works per week,
  so short lists after filtering are expected.
- "Most bookmarked this month" ranks by a composite server-side score; G-rated works naturally have fewer
  bookmarks, so it is often empty even with auto-fill.
- "Sort by popularity" borrows a Premium account; when the quota runs out it falls back to the preview tier.
  This is the upstream server-side policy and is unchanged.

---

## License

GPL-2.0. Core work by [CeuiLiSA](https://github.com/CeuiLiSA) and
[all contributors](https://github.com/CeuiLiSA/Pixiv-Shaft/graphs/contributors).
This build only adds R-18G-related features on top of that.

---
---

# 中文

# ShaftR18G v1.0.0

第一个发行版本。

**衍生自 [CeuiLiSA/Pixiv-Shaft](https://github.com/CeuiLiSA/Pixiv-Shaft) 的 `classic` 分支 `85e62a2`（v4.9.14）。**

原版的全部功能（推荐流 / 排行榜 / 标签 / 收藏 / FANBOX / pixiv COMIC / 小说阅读器 /
批量下载 / AI 超分 / 智能抠图 / 漫画翻译 / 动图插帧 / 多账号切换 / 网络自检）全部保留，
在此基础上打通了 R-18G 相关的整条链路。

---

## 新增

### 角标区分 R-18 与 R-18G

Pixiv 的 `x_restrict` 分两档：`1` = R-18，`2` = R-18G。
原版把两者都显示成 `R-18`，本版本分别显示。

### 主页 R 页面可切换为 G 版

设置 → 界面 →「R 页面仅显示 R-18G 内容」。

开启后 5 个榜全部换成 G 版：

| 原 | 改为 |
|---|---|
| 今日R / 本周R / 男性R / 女性R / AI生成R | 今日G / 本周G / 男性G / 女性G / AI生成G |

「本周G」用 Pixiv 官方原生 `week_r18g` 榜，其余四个由对应 R18 榜按 `x_restrict == 2` 客户端过滤。

### 首页推荐可只推 R-18G

设置 → 浏览与搜索 →「首页推荐仅包含 R-18G 作品」。
整条推荐流（插画 / 漫画 / 小说）只保留 R-18G。

### 发现页三个货架独立控制

设置 → 浏览与搜索 →「R18G 强化（发现页）」总开关 + 三个子开关：

- 「最新」仅显示 R-18G
- 「当前最热」仅显示 R-18G
- 「本月收藏」仅显示 R-18G

子开关受总开关约束，插画 / 漫画 / 小说三个 tab 全部生效。

### 搜索新增「仅 R-18G」筛选

搜索页 → 筛选 → 其他条件 → R-18 限制，四档扩为五档。

### 搜索自动补页

R-18G 筛选会把一整页（30 条）滤到 0 条，列表空着又滑不动，触发不了「加载更多」。
开启补页后，筛完不足目标条数就自动连拉下一页合并。

| 项 | 说明 |
|---|---|
| 目标条数 | 预设 30 / 60 / 90 / 120 / 240，支持自定义（上限 3000） |
| 页数上限 | 10 页 |
| 生效条件 | 仅「仅 R-18G」搜索档 |
| 热度排序 | 默认不补（每页消耗一次借号额度），需单独授权 |

### 新增「18G」设置分类

设置主页面第 11 个分类，把散落的 R-18G 开关集中一份，与旧位置双向同步。

---

## 修复

| 问题 | 说明 |
|---|---|
| 自选下载目录提示「未找到系统文件管理器」 | targetSdk ≥ 30 的包可见性导致 `resolveActivity` 查不到 DocumentsUI。补 `<queries>` 声明 + 解析失败时降级发隐式 intent |
| 版本号 `A1.0.0` 让「检查更新」永远误报 | `isNewerVersion` 改用正则抽数字段 |

---

## 安装

- 包名 `nina.pixiv18g.pshaft`，与上游 Shaft（`ceui.pixiv.pshaft`）以及官方 Pixiv 客户端**可以共存**
- 首次启动需要自行登录 Pixiv 账号
- 要看到 R-18 内容，需要账号在 Pixiv 网页端已开启 R-18 浏览

---

## 已知限制

- **R-18G 内容本身就少**。Pixiv 全站一周的 G 向作品数量有限，筛选后列表很短是正常现象。
- 「本月收藏」按综合热度分排序，G 向收藏数天然偏低，即使补页也常常是空的。
- 「按热度」搜索需要借号，额度用完后会降级成预览档。这是上游的服务端策略，本版本未改动。

---

## 协议

GPL-2.0。核心工作来自 [CeuiLiSA](https://github.com/CeuiLiSA) 与
[全体贡献者](https://github.com/CeuiLiSA/Pixiv-Shaft/graphs/contributors)，
本版本仅在其基础上增加了 R-18G 相关功能。
