package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.util.Args;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @description 最小借款金额
 * @create 2018-11-20 下午2:15
 */
@Data
public class MinLendAmountConfig {
    private String lendingTips;
    private String defaultTips;

    private Map<String, Integer> minLendAmountConfigMap = new HashMap<>();

    //如果根据assetBank(资方)取不到，则取默认的
    public Integer getMinLendAmount(String assetBank) {
        Args.notNull(minLendAmountConfigMap, "minLendAmountConfigMap");
        Integer minLendAmount = minLendAmountConfigMap.get(assetBank);
        if (minLendAmount == null)
            minLendAmount = minLendAmountConfigMap.get("default");
        Args.notEmpty(minLendAmount, "minLendAmount");
        return minLendAmount;
    }

}
