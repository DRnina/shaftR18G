package ceui.pixiv.ui.newworks

import ceui.pixiv.api.Client
import ceui.loxia.Novel
import ceui.pixiv.feeds.FeedItem
import ceui.pixiv.feeds.pixiv.cachedPixivFeedSource
import ceui.pixiv.feeds.feedViewModels
import ceui.pixiv.ui.common.NovelFeedFragment
import ceui.pixiv.ui.common.NovelFeedItem

/**
 * 最新作品「小说」tab（feeds 框架版，替代 legacy FragmentLatestNovel + NAdapter）。
 * 宿主是 [ceui.lisa.fragments.FragmentNew] 的 ViewPager；卡片/收藏/跳转全部复用基类
 * [NovelFeedFragment] 的主力小说卡（recy_novel）。
 *
 * 懒加载 + 本地优先，同插画 tab。小说没有 DiscoveryPool 采集（对齐 legacy Mapper 小说分支
 * 不喂画像池），mapper 只做内容过滤。
 */
class LatestNovelFeedFragment : NovelFeedFragment() {

    override val feedViewModel by feedViewModels(autoLoad = false) {
        cachedPixivFeedSource(
            slot = "latest-novel",
            initialFetch = { Client.appApi.getNewNovels() },
            // 「仅 R-18G」把整页筛空时，下拉刷新改为续拉下一页
            resumeNextOnEmpty = { ceui.lisa.activities.Shaft.sSettings?.isR18gNewWorksOnly == true },
        ) { resp, _ ->
            mapLatestNovels(resp.displayList)
        }
    }

    companion object {
        /** 页响应 → 条目。跑在 Default 线程、被 VM 长期持有，放伴生对象保证零捕获。 */
        private fun mapLatestNovels(novels: List<Novel>): List<FeedItem> {
            // 「R18G 强化（发现页）」→「最新」子开关：小说 tab 与插画 tab 共用同一个开关
            val r18gOnly = ceui.lisa.activities.Shaft.sSettings?.isR18gNewWorksOnly == true
            return novels.mapNotNull {
                if (r18gOnly && (it.x_restrict ?: 0) != 2) return@mapNotNull null
                NovelFeedItem.of(it)
            }
        }
    }
}
