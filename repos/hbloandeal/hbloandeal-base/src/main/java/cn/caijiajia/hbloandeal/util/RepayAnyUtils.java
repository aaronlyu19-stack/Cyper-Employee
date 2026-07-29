package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.SwitchEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.SwitchConfig;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @ClassName RepayAnyUtils
 * @Author wangzhenbin
 * @Date 2019/3/20 9:31 AM
 * @Version 1.0
 **/
public class RepayAnyUtils {

    /**
     * 判断是否启用随借随还
     *
     * @param configs
     * @return
     */
    public static boolean enabled(Configs configs) {
        if (configs == null) {
            return false;
        }
        if (!SwitchConfig.onOff(SwitchEnum.REPAY_ANY, configs)) {
            return false;
        }

        return AppVersionConfig.supported(AppVersionEnum.REPAY_ANY, configs);
    }

    /**
     * 判断资金方是否支持随借随还
     *
     * @param assetBank
     * @param configs
     * @return
     */
    public static boolean assetBankSupported(String assetBank, Configs configs) {
        if (StringUtils.isBlank(assetBank) || configs == null) {
            return false;
        }
        List<String> banks = TradeUtils.safeGet("REPAY_ANY", configs.getProductSupportBank());
        return TradeUtils.contains(banks, assetBank);
    }
}
