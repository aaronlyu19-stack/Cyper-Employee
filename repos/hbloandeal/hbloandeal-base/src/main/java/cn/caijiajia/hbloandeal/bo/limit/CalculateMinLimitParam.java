package cn.caijiajia.hbloandeal.bo.limit;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-15 13:37
 * @Description: 计算最小借款限额参数
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculateMinLimitParam {

    /**
     * 资方列表
     */
    private List<String> assetBanks;

    /**
     * 有效分期 3,6,12
     */
    private List<Integer> effectiveStages;

    /**
     * 路由到的资方拆单信息 key:资方名 value:分期列表和上下限
     */
    private Map<String, LendRule> routeAssetInfoMaps;

    /**
     * LD分期与最小额度映射
     */
    private Map<Integer, Integer> ldStageMinAmountMapping;

    /**
     * 不同资方对应默认最低限额
     */
    private Map<String, Integer> defaultAmountMaps;

}
