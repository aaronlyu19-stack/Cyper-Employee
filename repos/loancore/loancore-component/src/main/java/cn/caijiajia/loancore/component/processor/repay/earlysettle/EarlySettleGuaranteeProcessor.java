package cn.caijiajia.loancore.component.processor.repay.earlysettle;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.adapter.repay.EarlySettleAdvFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.context.EarlySettleContext;
import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 担保费计算
 */
@Component
public class EarlySettleGuaranteeProcessor extends BaseCommonProcessor<EarlySettleContext> {
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private EarlySettleAdvFunctionAdapter earlySettleAdvFunctionAdapter;

    @Override
    protected ExecuteStatus doProcess(EarlySettleContext context) {
        if (context.getRepayOrderContext().getLendConfig().getGuarantee() != Indicator.Y) {
            return ExecuteStatus.CONTINUE;
        }
        List<RepayGuaranteeFee> guaranteeFees = earlySettleAdvFunctionAdapter.calculateGuaranteeFee(context);
        //更新context
        repayMapperProxy.copyGuaranteeFee2TermWihBigDecimalBO(guaranteeFees, context.getTermWihBigDecimalBOS());
        return ExecuteStatus.CONTINUE;
    }
}
