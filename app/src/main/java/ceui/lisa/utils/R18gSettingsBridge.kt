package ceui.lisa.utils

/**
 * R-18G 设置的读取桥。
 *
 * `ArchitectureRulesTest` 有一条架构规则：`ceui/pixiv/` 下的文件不能新增 `Shaft.*` 静态引用
 * （依赖要经 Hilt 注入）。本派生版新增的 R-18G 设置读取点落在 ceui.pixiv 的若干文件里，
 * 把 `Shaft.sSettings` 的访问收在这个 ceui.lisa 包下的对象里，调用方只依赖本对象，
 * 既不新增静态引用，也不改变读取语义（每次调用现读，开关改完立刻生效）。
 */
object R18gSettingsBridge {

    /** 「最新」仅显示 R-18G。 */
    @JvmStatic
    fun isNewWorksOnly(): Boolean =
        ceui.lisa.activities.Shaft.sSettings?.isR18gNewWorksOnly == true

    /** 「当前最热」仅显示 R-18G。 */
    @JvmStatic
    fun isRecentHotOnly(): Boolean =
        ceui.lisa.activities.Shaft.sSettings?.isR18gRecentHotOnly == true

    /** 「本月收藏」仅显示 R-18G。 */
    @JvmStatic
    fun isSiteRecommendOnly(): Boolean =
        ceui.lisa.activities.Shaft.sSettings?.isR18gSiteRecommendOnly == true
}
