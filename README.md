# ShaftR18G

Pixiv 第三方 Android 客户端，针对 **R-18G**（グロ / 猎奇向）内容做了专门强化。

基于 [CeuiLiSA/Pixiv-Shaft](https://github.com/CeuiLiSA/Pixiv-Shaft) 修改，遵循 **GPL-2.0** 协议。

---

## 这是派生版本

| | |
|---|---|
| 上游项目 | [CeuiLiSA/Pixiv-Shaft](https://github.com/CeuiLiSA/Pixiv-Shaft) |
| 衍生自 | `classic` 分支 `85e62a2`（v4.9.14） |
| 原作者 | [CeuiLiSA](https://github.com/CeuiLiSA) 及[全体贡献者](https://github.com/CeuiLiSA/Pixiv-Shaft/graphs/contributors) |
| 本版本 | `A1.0.0` |
| 协议 | GPL-2.0（见 [LICENSE](./LICENSE)） |

**本仓库不是上游官方版本**，上游的一切支持、反馈、社群与本版本无关。
上游的完整功能说明见 [README.upstream.md](./README.upstream.md)。

---

## 这个版本改了什么

原有功能（推荐流、排行榜、标签、FANBOX、小说、下载、AI 超分、漫画翻译、动图插帧等）全部保留，
在此基础上打通了 R-18G 相关的整条链路。

### 角标区分

Pixiv 的 `x_restrict` 分两档：`1` = R-18，`2` = R-18G。
原版把两者都显示成 `R-18`，本版本分别显示 **`R-18`** 和 **`R-18G`**。

### 主页 R 页面

设置 → 界面 →「R 页面仅显示 R-18G 内容」。开启后主页 R 页面的 5 个榜全部换成 G 版：

| 原 | 改为 | 数据来源 |
|---|---|---|
| 今日R | 今日G | `day_r18` 客户端筛 `x_restrict == 2` |
| 本周R | 本周G | `week_r18g`（Pixiv 官方原生 G 榜） |
| 男性R | 男性G | `day_male_r18` 客户端筛 |
| 女性R | 女性G | `day_female_r18` 客户端筛 |
| AI生成R | AI生成G | `day_r18_ai` 客户端筛 |

> 除「本周G」外，Pixiv 没有其它原生 G 榜，其余四个由对应 R18 榜按 `x_restrict == 2` 二次过滤。

### 首页推荐

设置 → 浏览与搜索 →「首页推荐仅包含 R-18G 作品」。
整条推荐流（含插画 / 漫画 / 小说）只保留 `x_restrict == 2`。

### 发现页三个货架

设置 → 浏览与搜索 →「R18G 强化（发现页）」总开关 + 三个独立子开关：

- 「最新」仅显示 R-18G
- 「当前最热」仅显示 R-18G
- 「本月收藏」仅显示 R-18G

三个子开关受总开关约束，插画 / 漫画 / 小说三个 tab 全部生效。

### 搜索

搜索页 → 筛选 → 其他条件 → R-18 限制，新增第五档 **「仅 R-18G」**。

### 搜索自动补页

R-18G 筛选会把一整页（30 条）滤到 0 条，列表空着又滑不动，触发不了「加载更多」。
开启补页后，筛完不足目标条数就自动连拉下一页合并：

| 项 | 说明 |
|---|---|
| 目标条数 | 预设 30 / 60 / 90 / 120 / 240，也支持自定义输入（上限 3000） |
| 页数上限 | 10 页 |
| 生效条件 | 仅「仅 R-18G」搜索档 |
| 热度排序 | 默认**不补**——每补一页都要借一次 Premium 号，需在设置里单独授权 |

### 「18G」设置分类

设置主页面新增第 11 个分类「18G」，把散落在「界面」「浏览与搜索」的 R-18G 开关集中一份。
**与旧位置读写同一批 `Settings` 字段**，两处天然同步，改哪边都一样。

### 其它修复

| 问题 | 修复 |
|---|---|
| 自选下载目录时提示「未找到系统文件管理器」 | targetSdk ≥ 30 的包可见性导致 `resolveActivity` 查不到 DocumentsUI。清单补 `OPEN_DOCUMENT_TREE` 的 `<queries>` 声明，并在解析失败时降级发隐式 intent |
| 版本号 `A1.0.0` 让「检查更新」永远误报 | `isNewerVersion` 改用正则抽数字段，`A1.0.0` / `v1.0.0` / `1.0.0` 统一解析为 `[1, 0, 0]` |

---

## 构建

### 环境要求

| 项 | 版本 |
|---|---|
| JDK | **17**（`gradle/gradle-daemon-jvm.properties` 声明，必需） |
| Android SDK | compileSdk **36**、targetSdk **36**、minSdk **24** |
| NDK | 28.2.13676358（CMake 原生编译，首次构建自动下载） |
| Gradle | 9.1.0（wrapper 自带） |

> ⚠️ **项目路径不能含非 ASCII 字符**。AGP 会直接拒绝编译，且本项目有 CMake 原生编译，
> 中文路径下必然出错。建议放在 `G:\AI\Shaft-4.9.14` 这类纯英文路径下。

### 命令

```bash
# debug 包（包名 nina.pixiv18g.cshaft，App 名「ShaftR18G」）
./gradlew :app:assembleGithubDebug

# release 包（包名 nina.pixiv18g.pshaft，走 R8 混淆 + 资源压缩）
./gradlew :app:assembleGithubRelease
```

产物在 `app/build/outputs/apk/github/`。

### flavor 说明

| flavor | IS_LITE | 说明 |
|---|---|---|
| `google` | `true` | 精简版，走 Google Play 更新通道 |
| `github` | `false` | **完整版**，功能全开（本版本只推荐用这个） |

---

## 已知限制

- **R-18G 内容本身就少**。Pixiv 全站一周的 G 向作品数量有限，筛选后列表很短是正常现象，不是 bug。
- 「本月收藏」按服务端综合热度分排序，G 向作品收藏数天然偏低，即使补页也常常是空的。
- 「按热度」搜索需要借号，额度用完后会降级成预览档（结果变少）。这是上游的服务端策略，本版本未改动。
- 检查更新读的是本仓库的 Releases。**发 Release 时 tag 请用 `v1.0.0` 这类纯数字格式**，带字母前缀可能不被识别。

---

## 协议与致谢

本项目的全部修改遵循 **GNU General Public License v2.0**，与上游一致。
你可以自由使用、修改、分发，但分发时必须一并提供完整对应源码，并保留原作者的版权声明。

**核心工作来自上游作者 [CeuiLiSA](https://github.com/CeuiLiSA) 与所有贡献者**，
本仓库仅在其基础上增加了 R-18G 相关的功能。如果你觉得这个 App 好用，
请优先给[上游项目](https://github.com/CeuiLiSA/Pixiv-Shaft)点个 Star。

本应用是 Pixiv 的非官方第三方客户端，与 Pixiv Inc. 无任何关联。
所有插画、漫画、小说作品的版权归各自创作者或 Pixiv 所有。
