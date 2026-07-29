package cn.caijiajia.paymentengine.service.base;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.enums.DepositTypeEnum;
import cn.caijiajia.paymentengine.service.deposit.IDepositResolver;
import cn.caijiajia.paymentengine.service.resolver.SettlementCollectDepositResolver;
import cn.caijiajia.paymentengine.service.resolver.SettlementSubmitDepositResolver;
import cn.caijiajia.paymentengine.service.resolver.TradeDepositResolver;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:44
 */
@Component
public class DepositResolverFactory {
    private static final Map<String, IDepositResolver> DEPOSITSERVICES = new HashMap<>();

    @Resource(name = "tradeDepositResolver")
    private TradeDepositResolver tradeDepositResolver;

    @Resource(name = "settlementSubmitDepositResolver")
    private SettlementSubmitDepositResolver settlementSubmitDepositResolver;

    @Resource(name = "settlementCollectDepositResolver")
    private SettlementCollectDepositResolver settlementCollectDepositResolver;

    @PostConstruct
    public void start() {
        DEPOSITSERVICES.put(DepositTypeEnum.BY_TRADE.name(), tradeDepositResolver);
        DEPOSITSERVICES.put(DepositTypeEnum.BY_SETTLEMENT_SUBMIT.name(), settlementSubmitDepositResolver);
        DEPOSITSERVICES.put(DepositTypeEnum.BY_SETTLEMENT_COLLECT.name(), settlementCollectDepositResolver);
    }

    public IDepositResolver getDepositResolver(String depositType) throws CjjServerException {
        Args.notNull(depositType, "depositType");
        IDepositResolver resolver = DEPOSITSERVICES.get(depositType);
        if (resolver == null) {
            throw ExceptionUtils.innerError(String.format("没有找到%s的depositService实现类：", depositType));
        }
        return resolver;

    }
}
