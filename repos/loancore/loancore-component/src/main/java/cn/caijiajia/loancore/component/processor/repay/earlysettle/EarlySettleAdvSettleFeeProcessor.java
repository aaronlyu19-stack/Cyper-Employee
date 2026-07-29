package cn.caijiajia.loancore.component.processor.repay.earlysettle;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.adapter.repay.EarlySettleAdvFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.context.EarlySettleContext;
import cn.caijiajia.loancore.function.bo.RepayEarlySettleAdvSettleFee;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 提前结清手续费计算
 */
@Component
public class EarlySettleAdvSettleFeeProcessor extends BaseCommonProcessor<EarlySettleContext> {
    @Autowired
    private EarlySettleAdvFunctionAdapter earlySettleAdvFunctionAdapter;

    @Override
    protected ExecuteStatus doProcess(EarlySettleContext context) {
        List<RepayEarlySettleAdvSettleFee> calculate = earlySettleAdvFunctionAdapter.calculateAdvSettleFee(context, bafflePrincipleInterest(context));
        return ExecuteStatus.CONTINUE;
    }


    private List<TermPrincipalInterest> bafflePrincipleInterest(EarlySettleContext context) {
        return null;
    }


}
