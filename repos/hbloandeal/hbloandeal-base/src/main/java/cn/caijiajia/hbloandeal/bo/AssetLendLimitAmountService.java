package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.configuration.AssetBankLimitConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-12 15:43
 * @Description:
 */
@Service
public class AssetLendLimitAmountService {

    @Autowired
    private Configs configs;

    /**
     * 获取不同资方默认最低限额配置
     *
     * @param assetBanks
     * @return
     */
    public Map<String, Integer> getAssetLendMinAmount(String token, List<AssetBank> assetBanks) {
        HashSet<AssetBank> assetBankSets = Sets.newHashSet(assetBanks);
        // 拆单
        if (StringUtils.isNotEmpty(token)) {
            AssetBankLimitConfig assetBankLimitConfig = configs.getAssetBankLimitConfig();
            return assetBankSets.stream().collect(
                    Collectors.toMap(assetBank -> (assetBank == null || StringUtils.isEmpty(assetBank.getAssetBank())) ? BankConstants.DEFAULT_BANK_NAME : assetBank.getAssetBank(),
                            assetBank -> assetBankLimitConfig.getAssetBankLimit(assetBank.getAssetBank()).getMinAmount())
            );
        }
        // 非拆单
        else {
            final Map<String, Integer> minLendAmountConfigMap = configs.getLendEngineMinLendAmountConfig().getMinLendAmountConfigMap();
            Integer defaultMinLendAmount = minLendAmountConfigMap.get(BankConstants.DEFAULT_BANK_NAME);
            if (CollectionUtils.isEmpty(assetBanks)) {
                Map<String, Integer> defaultAmountMap = Maps.newHashMap();
                defaultAmountMap.put(BankConstants.DEFAULT_BANK_NAME, defaultMinLendAmount);
                return defaultAmountMap;
            }
            // 资方为空 设置默认资方key
            return assetBankSets.stream().collect(
                    Collectors.toMap(assetBank -> (assetBank == null || StringUtils.isEmpty(assetBank.getAssetBank())) ? BankConstants.DEFAULT_BANK_NAME : assetBank.getAssetBank(),
                            assetBank -> minLendAmountConfigMap.getOrDefault(assetBank.getAssetBank(), defaultMinLendAmount))
            );
        }
    }

    /**
     * 获取拆单最大额度
     *
     * @param token
     * @param assetBanks
     * @return
     */
    public Map<String, Integer> getAssetSplitLendMaxAmount(String token, List<AssetBank> assetBanks) {
        // 非拆单
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        AssetBankLimitConfig assetBankLimitConfig = configs.getAssetBankLimitConfig();
        return Sets.newHashSet(assetBanks).stream().collect(
                Collectors.toMap(assetBank -> (assetBank == null || StringUtils.isEmpty(assetBank.getAssetBank())) ? BankConstants.DEFAULT_BANK_NAME : assetBank.getAssetBank(),
                        assetBank -> assetBankLimitConfig.getAssetBankLimit(assetBank.getAssetBank()).getMaxAmount())
        );
    }
}
