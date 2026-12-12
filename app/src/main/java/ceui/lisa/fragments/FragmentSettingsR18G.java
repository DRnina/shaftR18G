package ceui.lisa.fragments;

import android.view.View;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;

import ceui.lisa.R;
import ceui.lisa.activities.Shaft;
import ceui.lisa.databinding.FragmentSettingsR18gBinding;
import ceui.lisa.utils.Common;
import ceui.lisa.utils.Local;
import ceui.pixiv.witstudio.dialog.WitDialog;

/**
 * 「18G」设置分类：把散落在「界面」「浏览与搜索」两处的 R-18G 开关集中一份。
 *
 * 这里的开关与旧位置**读写同一批 [ceui.lisa.utils.Settings] 字段**，不存在第二套存储。
 * 改任意一边，另一边下次打开就是新值——不需要任何同步逻辑，所以旧位置保持原样没动。
 *
 * 依赖关系：
 * - 「最新 / 当前最热 / 本月收藏」三个子开关受「R18G 强化（发现页）」总开关约束，
 *   读取侧一律走 Settings 的组合 getter（isR18gNewWorksOnly 等），总开关关着就恒为 false。
 * - 「首页推荐仅包含 R-18G」受「首页推荐包含 R-18 作品」(HomeR18Prefs) 约束。
 */
public class FragmentSettingsR18G extends SettingsPageFragment<FragmentSettingsR18gBinding> {

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_settings_r18g;
    }

    @NonNull
    @Override
    protected FragmentSettingsR18gBinding bindView(@NonNull View root) {
        return FragmentSettingsR18gBinding.bind(root);
    }

    @Override
    protected void initData() {
        bindDiscoveryBoost();
        bindChildSwitch(
                baseBind.r18gNewWorksOnly,
                baseBind.r18gNewWorksOnlyRela,
                Shaft.sSettings.isR18gNewWorksOnly(),
                Child.NEW_WORKS);
        bindChildSwitch(
                baseBind.r18gRecentHotOnly,
                baseBind.r18gRecentHotOnlyRela,
                Shaft.sSettings.isR18gRecentHotOnly(),
                Child.RECENT_HOT);
        bindChildSwitch(
                baseBind.r18gSiteRecommendOnly,
                baseBind.r18gSiteRecommendOnlyRela,
                Shaft.sSettings.isR18gSiteRecommendOnly(),
                Child.SITE_RECOMMEND);
        applyChildAlpha(Shaft.sSettings.isR18gDiscoveryBoost());

        // 首页推荐：受「首页推荐包含 R-18 作品」约束（HomeR18Prefs，设备本地 MMKV）
        baseBind.r18gFeedOnly.setChecked(ceui.pixiv.ui.home.HomeR18Prefs.isR18GOnly());
        baseBind.r18gFeedOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked == ceui.pixiv.ui.home.HomeR18Prefs.isR18GOnly()) {
                return;
            }
            if (isChecked && !ceui.pixiv.ui.home.HomeR18Prefs.isEnabled()) {
                buttonView.setChecked(false);
                Common.showToast(getString(R.string.r18g_feed_only_need_r18), 2);
                return;
            }
            ceui.pixiv.ui.home.HomeR18Prefs.setR18GOnly(isChecked);
            Common.showToast(getString(R.string.string_428), 2);
        });
        baseBind.r18gFeedOnlyRela.setOnClickListener(v -> baseBind.r18gFeedOnly.performClick());

        // 主页 R 页面：重启生效（tab 列表在建页时定）
        baseBind.r18gRankOnly.setChecked(Shaft.sSettings.isR18gRankOnly());
        baseBind.r18gRankOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Shaft.sSettings.setR18gRankOnly(isChecked);
            Common.showToast(getString(R.string.please_restart_app), 2);
            Local.setSettings(Shaft.sSettings);
        });
        baseBind.r18gRankOnlyRela.setOnClickListener(v -> baseBind.r18gRankOnly.performClick());

        // 搜索自动补页：只在搜索的「仅 R-18G」档生效，两处入口共用同一批 Settings 字段
        refreshAutoFillValue();
        baseBind.searchAutoFillRela.setOnClickListener(v -> showAutoFillPicker());
        baseBind.searchAutoFillPopular.setChecked(Shaft.sSettings.isSearchAutoFillOnPopular());
        baseBind.searchAutoFillPopular.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Shaft.sSettings.setSearchAutoFillOnPopular(isChecked);
            Common.showToast(getString(R.string.string_428), 2);
            Local.setSettings(Shaft.sSettings);
        });
        baseBind.searchAutoFillPopularRela.setOnClickListener(v ->
                baseBind.searchAutoFillPopular.performClick());
    }

    /** 预设档位；0（关闭）与「自定义…」在 [showAutoFillPicker] 里补进去。 */
    private static final int[] AUTO_FILL_PRESETS = {30, 60, 90, 120, 240};

    private void refreshAutoFillValue() {
        int target = Shaft.sSettings.getSearchAutoFillTarget();
        baseBind.searchAutoFillValue.setText(target > 0
                ? getString(R.string.search_auto_fill_count, target)
                : getString(R.string.search_auto_fill_off));
    }

    private void showAutoFillPicker() {
        final java.util.List<String> labels = new java.util.ArrayList<>();
        final java.util.List<Integer> values = new java.util.ArrayList<>();
        labels.add(getString(R.string.search_auto_fill_off));
        values.add(0);
        for (int preset : AUTO_FILL_PRESETS) {
            labels.add(getString(R.string.search_auto_fill_count, preset));
            values.add(preset);
        }
        labels.add(getString(R.string.search_auto_fill_custom));
        values.add(-1);

        final int current = Shaft.sSettings.getSearchAutoFillTarget();
        int checkedIndex = 0;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) == current) {
                checkedIndex = i;
                break;
            }
        }
        new WitDialog.CheckableDialogBuilder(mActivity)
                .setCheckedIndex(checkedIndex)
                .addItems(labels.toArray(new String[0]), (dialog, which) -> {
                    int value = values.get(which);
                    dialog.dismiss();
                    if (value == -1) {
                        showCustomAutoFillInput();
                    } else {
                        Shaft.sSettings.setSearchAutoFillTarget(value);
                        refreshAutoFillValue();
                        Local.setSettings(Shaft.sSettings);
                        Common.showToast(getString(R.string.string_428), 2);
                    }
                })
                .show();
    }

    private void showCustomAutoFillInput() {
        final WitDialog.EditTextDialogBuilder builder =
                new WitDialog.EditTextDialogBuilder(mActivity);
        int current = Shaft.sSettings.getSearchAutoFillTarget();
        builder.setTitle(getString(R.string.search_auto_fill_custom_title))
                .setPlaceholder(getString(R.string.search_auto_fill_custom_hint))
                .setDefaultText(current > 0 ? String.valueOf(current) : "")
                .setInputType(android.text.InputType.TYPE_CLASS_NUMBER)
                .addAction(android.R.string.cancel, (dialog, index) -> dialog.dismiss())
                .addAction(android.R.string.ok, (dialog, index) -> {
                    CharSequence entered = builder.getEditText().getText();
                    int value;
                    try {
                        value = Integer.parseInt(entered.toString().trim());
                    } catch (NumberFormatException e) {
                        value = 0;
                    }
                    // 0 = 关闭；上限 3000——再大只会让一次搜索连拉几十页，服务端也扛不住
                    if (value < 0) value = 0;
                    if (value > 3000) value = 3000;
                    Shaft.sSettings.setSearchAutoFillTarget(value);
                    refreshAutoFillValue();
                    Local.setSettings(Shaft.sSettings);
                    Common.showToast(getString(R.string.string_428), 2);
                    dialog.dismiss();
                })
                .show();
    }

    private void bindDiscoveryBoost() {
        baseBind.r18gDiscoveryBoost.setChecked(Shaft.sSettings.isR18gDiscoveryBoost());
        baseBind.r18gDiscoveryBoost.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Shaft.sSettings.setR18gDiscoveryBoost(isChecked);
            if (!isChecked) {
                Shaft.sSettings.setR18gNewWorksOnly(false);
                Shaft.sSettings.setR18gRecentHotOnly(false);
                Shaft.sSettings.setR18gSiteRecommendOnly(false);
                baseBind.r18gNewWorksOnly.setChecked(false);
                baseBind.r18gRecentHotOnly.setChecked(false);
                baseBind.r18gSiteRecommendOnly.setChecked(false);
            }
            applyChildAlpha(isChecked);
            Common.showToast(getString(R.string.string_428), 2);
            Local.setSettings(Shaft.sSettings);
        });
        baseBind.r18gDiscoveryBoostRela.setOnClickListener(v ->
                baseBind.r18gDiscoveryBoost.performClick());
    }

    private enum Child { NEW_WORKS, RECENT_HOT, SITE_RECOMMEND }

    private void bindChildSwitch(
            android.widget.CompoundButton button,
            View row,
            boolean initial,
            Child which
    ) {
        button.setChecked(initial);
        button.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean current = readChild(which);
            if (isChecked == current) {
                return;
            }
            if (isChecked && !Shaft.sSettings.isR18gDiscoveryBoost()) {
                buttonView.setChecked(false);
                Common.showToast(getString(R.string.r18g_discovery_child_need_boost), 2);
                return;
            }
            writeChild(which, isChecked);
            Common.showToast(getString(R.string.string_428), 2);
            Local.setSettings(Shaft.sSettings);
        });
        row.setOnClickListener(v -> button.performClick());
    }

    private boolean readChild(Child which) {
        switch (which) {
            case NEW_WORKS:
                return Shaft.sSettings.isR18gNewWorksOnly();
            case RECENT_HOT:
                return Shaft.sSettings.isR18gRecentHotOnly();
            case SITE_RECOMMEND:
            default:
                return Shaft.sSettings.isR18gSiteRecommendOnly();
        }
    }

    private void writeChild(Child which, boolean value) {
        switch (which) {
            case NEW_WORKS:
                Shaft.sSettings.setR18gNewWorksOnly(value);
                break;
            case RECENT_HOT:
                Shaft.sSettings.setR18gRecentHotOnly(value);
                break;
            case SITE_RECOMMEND:
            default:
                Shaft.sSettings.setR18gSiteRecommendOnly(value);
                break;
        }
    }

    /** 总开关关着时三个子开关置灰。 */
    private void applyChildAlpha(boolean boostOn) {
        final float alpha = boostOn ? 1f : 0.45f;
        baseBind.r18gNewWorksOnlyRela.setAlpha(alpha);
        baseBind.r18gRecentHotOnlyRela.setAlpha(alpha);
        baseBind.r18gSiteRecommendOnlyRela.setAlpha(alpha);
    }
}
