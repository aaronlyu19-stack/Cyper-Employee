package cn.caijiajia.repayengine.service.clearing.strategy;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 清分试算策略工厂
 *
 * @author: wuqingwu
 * @create: 2026/01/28
 */
@Component
public class ClearingTrialStrategyFactory {

    private final Map<SplitBizType, AbstractClearingTrialStrategy> strategyMap = new ConcurrentHashMap<>();

    @Autowired
    public ClearingTrialStrategyFactory(List<AbstractClearingTrialStrategy> strategies) {
        for (AbstractClearingTrialStrategy strategy : strategies) {
            strategyMap.put(strategy.getSplitBizType(), strategy);
        }
    }

    /**
     * 根据分账业务类型获取对应的策略
     *
     * @param splitBizType 分账业务类型
     * @return 清分试算策略
     */
    public AbstractClearingTrialStrategy getStrategy(SplitBizType splitBizType) {
        AbstractClearingTrialStrategy strategy = strategyMap.get(splitBizType);
        if (strategy == null) {
            throw REExceptionUtils.newServerException(
                ErrorCode.ERROR,
                "不支持的分账业务类型: " + splitBizType);
        }
        return strategy;
    }
}
