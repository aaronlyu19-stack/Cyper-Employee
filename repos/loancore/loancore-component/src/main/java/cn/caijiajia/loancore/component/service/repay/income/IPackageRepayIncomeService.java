package cn.caijiajia.loancore.component.service.repay.income;

import cn.caijiajia.loancore.component.bo.repay.PackageRepayIncomeBO;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.config.parameter.bean.RepayOrderParameter;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeComponentOrder;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:各场景下还款入账实现——单场景多订单
 *
 * @author 1+7
 * @date 2024/9/25 3:28 PM
 */
@Service
public interface IPackageRepayIncomeService {

    /**
     * 还款入账-多订单
     *
     * @param incomeBO
     * @return
     */
    int repayIncome(PackageRepayIncomeBO incomeBO);

    RepayIncomeImplType incomeType();

    /**
     * 基于逾期状态，获取本次入账顺序
     *
     * @param overdueStage        逾期状态
     * @param repayOrderParameter 入账顺序配置
     * @return
     */
    default RepayIncomeRule getRepayIncomeRule(String overdueStage, RepayOrderParameter repayOrderParameter) {
        //TODO 确认用loan的逾期状态 还是本次还款的分期的逾期状态，待进一步讨论；非提前结清下场景下，目前按分期逐个入账，成分优先或分期优先并无差别
        List<RepayIncomeComponentOrder> incomeComponentOrders = repayOrderParameter.getRepayOrderIncomeList().stream().
                filter(e -> e.getMaxOverDueStage().name().compareTo(overdueStage) >= 0 && e.getMinOverDueStage().name().compareTo(overdueStage) <= 0).
                map(e -> RepayIncomeComponentOrder.builder().componentType(e.getComponentType()).priority(e.getPriority()).build())
                .collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(incomeComponentOrders),"incomeComponentOrders is empty!");
        return RepayIncomeRule.builder()
                .repayIncomeType(repayOrderParameter.getRepayIncomeType())
                .incomeComponentOrders(incomeComponentOrders)
                .build();
    }

    /**
     * 基于条件获取入账顺序配置，按订单分组
     *
     * @param incomeBO
     * @param earlySettle
     * @return
     */
    default Map<String, RepayOrderParameter> getRepayOrderParameterConfig(PackageRepayIncomeBO incomeBO, boolean earlySettle) {
        return incomeBO.getRepayIncomeRuleMap().entrySet().stream().collect(
                Collectors.toMap(
                        Map.Entry::getKey,
                        e -> ParameterGatewayProxy.getRepayOrderParameters(e.getValue().getRepayOrderParameterNos(), e.getValue().getRepayOrderParameters(), earlySettle)
                ));
    }

}
