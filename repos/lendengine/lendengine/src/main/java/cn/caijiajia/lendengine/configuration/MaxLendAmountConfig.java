package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.util.Args;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/9/28 17:03
 * @Description:
 */
@Data
public class MaxLendAmountConfig {

    // 产线上应该提供一套默认配置default，然后也可以根据业务类型配置
    private Map<String, MaxLendAmountUnit> maxLendAmountConfigMap = new HashMap<>();

    //如果根据bizType取不到，则取默认的
    public Integer getMaxLendAmount(String bizType) {
        Args.notNull(maxLendAmountConfigMap, "maxLendAmountConfigMap");
        MaxLendAmountUnit maxLendAmountUnit = maxLendAmountConfigMap.get(bizType);
        if (maxLendAmountUnit == null)
            maxLendAmountUnit = maxLendAmountConfigMap.get("default");
        Args.notEmpty(maxLendAmountUnit, "maxLendAmountUnit");
        return maxLendAmountUnit.getMaxLendAmount();
    }

    //如果根据bizType取不到，则取默认的
    public String getOverTips(String bizType) {
        Args.notNull(maxLendAmountConfigMap, "maxLendAmountConfigMap");
        MaxLendAmountUnit maxLendAmountUnit = maxLendAmountConfigMap.get(bizType);
        if (maxLendAmountUnit == null)
            maxLendAmountUnit = maxLendAmountConfigMap.get("default");
        Args.notEmpty(maxLendAmountUnit, "maxLendAmountUnit");
        return maxLendAmountUnit.getOverTips();
    }

    @Data
    public static class MaxLendAmountUnit {
        private Integer maxLendAmount;
        private String overTips;
    }
}
