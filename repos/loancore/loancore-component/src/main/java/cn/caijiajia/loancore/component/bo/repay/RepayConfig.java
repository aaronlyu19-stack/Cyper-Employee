package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.config.parameter.bean.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款配置
 * 包括账务车间和产品配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/22
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayConfig {
    /**
     * 提前结清计算方式
     */
    private EarlySettleParameter earlySettleParameter;
    /**
     * 提前结清手续费配置。
     */
    private FeeParameter earlySettleFeeParameter;
    /**
     * 提前还当期参数
     */
    private EarlyRepayPlanParameter earlyRepayPlanParameter;

    private List<RepayOrderCondition> repayOrderParameterNos;
    /**
     * 还款顺序参数
     */
    private Map<String, RepayOrderParameter> repayOrderParameters;
    /**
     * 客账依赖资方还款试算场景
     */
    private List<String> trialWithBankCondition;
    /**
     * 客账入账回灌资账场景
     */
    private List<String> incomeWithBankCondition;
}

