package cn.caijiajia.paymentengine.common.configuration;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.function.Function;

/**
 * @author wuqingwu
 * @date 2022年08月04日10:20:11
 */
@Getter
@Setter
public class AssetBankConfig {

    Map<String, AssetBankSetting> assetBankOptionMap;



    /**
     * 该配置是否有效
     */
    private static boolean validatedAssetBankConfig(PaymentengineConfigs configs) {
        AssetBankConfig config = configs.getAssetBankConfig();
        return config != null && MapUtils.isNotEmpty(config.getAssetBankOptionMap());
    }

    
    /**
     * 是否需要查询资方卡进行回灌
     * 注：需要显式配置才可启用
     */
    public static boolean needQueryFundCardInfo(BankEnum assetBank, String assetId, PaymentengineConfigs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedQueryFundCardInfo, configs);
    }

    /**
     * 是否需要实时查询资方卡
     * 注：需要显式配置才可启用
     */
    public static boolean needRealTimeQueryFundCardInfo(BankEnum assetBank, String assetId, PaymentengineConfigs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedRealTimeQueryFundCardInfo, configs);
    }

    /**
     * 是否跳转资方页面视图进行绑卡
     * 注：需要显式配置才可启用
     */
    public static boolean needFundViewBIndCard(BankEnum assetBank, String assetId, PaymentengineConfigs configs) {
        return assetBankSettingEnabled(assetBank, assetId, AssetBankSetting::getNeedFundViewBIndCard, configs);
    }



    /**
     * 是否显式开启指定配置
     */
    private static boolean assetBankSettingEnabled(BankEnum assetBank, Function<AssetBankConfig.AssetBankSetting, Boolean> assetBankFunction, PaymentengineConfigs configs) {
        if (validatedAssetBankConfig(configs) && assetBank != null) {
            AssetBankSetting assetBankSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name());
            return assetBankSetting != null && BooleanUtils.isTrue(assetBankFunction.apply(assetBankSetting));
        }
        return false;
    }

    /**
     * 是否显式开启指定配置
     */
    private static boolean assetBankSettingEnabled(BankEnum assetBank, String assetId, Function<AssetBankConfig.AssetBankSetting, Boolean> assetBankFunction, PaymentengineConfigs configs) {
        if (StringUtils.isBlank(assetId)) {
            return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
        }

        if (validatedAssetBankConfig(configs) && assetBank != null) {
            AssetBankSetting assetBankSetting = configs.getAssetBankConfig().getAssetBankOptionMap().get(assetBank.name() + "-" + assetId);
            if (assetBankSetting == null) {
                return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
            }
            Boolean resolvedValue = assetBankFunction.apply(assetBankSetting);
            if (resolvedValue == null) {
                return assetBankSettingEnabled(assetBank, assetBankFunction, configs);
            }
            return resolvedValue;
        }
        return false;
    }



    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetBankSetting {

        /**
         * 是否需要查询资方卡进行回灌
         */
        Boolean needQueryFundCardInfo;

        /**
         * 是否需要实时查询资方卡
         */
        Boolean needRealTimeQueryFundCardInfo;

        /**
         * 是否跳转资方页面视图进行绑卡
         */
        Boolean needFundViewBIndCard;

    }

}
