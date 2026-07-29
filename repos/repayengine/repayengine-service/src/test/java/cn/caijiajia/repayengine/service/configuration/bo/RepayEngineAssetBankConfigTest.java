package cn.caijiajia.repayengine.service.configuration.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.service.configuration.Configs;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/12
 */
public class RepayEngineAssetBankConfigTest {

    @Test
    public void fetchSettingItem() {
        RepayEngineAssetBankConfig config = new RepayEngineAssetBankConfig();
        Map<String, RepayEngineAssetBankConfig.SettingItem> assetBankSettingMap = Maps.newHashMap();
        assetBankSettingMap.put(BankEnum.ZRB.name(), RepayEngineAssetBankConfig.SettingItem.builder().notFoundOverTimeInterval(10).build());
        assetBankSettingMap.put(BankEnum.ZYB.name(), RepayEngineAssetBankConfig.SettingItem.builder().build());
        config.setAssetBankSettingMap(assetBankSettingMap);
        config.setDefaultSetting(RepayEngineAssetBankConfig.SettingItem.builder().notFoundOverTimeInterval(5).build());

        Assert.assertEquals(10, config.fetchSettingItem(BankEnum.ZRB).getNotFoundOverTimeInterval().intValue());
        Assert.assertEquals(5, config.fetchSettingItem(BankEnum.ZYB).getNotFoundOverTimeInterval().intValue());
        Assert.assertEquals(5, config.fetchSettingItem(BankEnum.BOSC).getNotFoundOverTimeInterval().intValue());
        Assert.assertEquals(5, config.fetchSettingItem(null).getNotFoundOverTimeInterval().intValue());
    }

    @Test
    public void fetchSettingItem2() {
        Assert.assertEquals(30, RepayEngineAssetBankConfig.fetchSettingItem(new Configs(), null).getNotFoundOverTimeInterval().intValue());
    }
}
