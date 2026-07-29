package cn.caijiajia.loancore.component.processor.repay.earlysettle;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.adapter.repay.EarlySettleAdvFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.context.EarlySettleContext;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 利息计算
 */
@Component
public class EarlySettleInterestProcessor extends BaseCommonProcessor<EarlySettleContext> {
    @Autowired
    private EarlySettleAdvFunctionAdapter earlySettleAdvFunctionAdapter;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    @Override
    protected ExecuteStatus doProcess(EarlySettleContext context) {
        List<RepayInterest> repayInterests = earlySettleAdvFunctionAdapter.calculateInterest(context);
        //更新context
        repayMapperProxy.copyInterest2TermWihBigDecimalBO(repayInterests, context.getTermWihBigDecimalBOS());
        return ExecuteStatus.CONTINUE;
    }


}
