package cn.caijiajia.repayengine.service.configuration.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.service.configuration.Configs;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/12
 */
@Data
public class RepayEngineAssetBankConfig {

    private SettingItem defaultSetting;

    private Map<String, SettingItem> assetBankSettingMap;

    public static SettingItem fetchSettingItem(Configs configs, BankEnum assetBank) {
        if (configs.getRepayEngineAssetBankConfig() == null) {
            return SettingItem.builder().notFoundOverTimeInterval(30).build();
        }
        return configs.getRepayEngineAssetBankConfig().fetchSettingItem(assetBank);
    }

    private static void assembleSettingItem(SettingItem target, SettingItem source) {
        if (target.getNotFoundOverTimeInterval() == null) {
            target.setNotFoundOverTimeInterval(source.getNotFoundOverTimeInterval());
        }
    }

    public SettingItem fetchSettingItem(BankEnum assetBank) {
        if (assetBank == null) {
            return defaultSetting;
        }
        SettingItem settingItem = MapUtils.getObject(assetBankSettingMap, assetBank.name());
        if (settingItem == null) {
            return defaultSetting;
        }
        assembleSettingItem(settingItem, defaultSetting);
        return settingItem;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SettingItem {
        /**
         * 资方扣款返回「未找到订单」状态，超时置失败时间间隔
         */
        private Integer notFoundOverTimeInterval;
    }
}
