package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * <pre>
 * 订单利率计算组件
 * 小贷订单利率等于用户定价
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class InterestRateProcessor extends BaseLendProcessor<LendContext> {

    @Override
    protected ExecuteStatus doProcess(LendContext context) {
        final LoanBO loan = ObjectUtil.getWithoutNull(context.getLoan(), "借款申请对象不能为空");
        final BigDecimal riskIntRate = ObjectUtil.getWithoutNull(loan.getRiskIntRate(), String.format("风险利率为空, billNo:%s", loan.getBillNo()));
        final BigDecimal interestRate = loan.getInterestRate();
        if (interestRate != null) {
            ExceptionUtils.checkArgument(interestRate.compareTo(BigDecimal.ZERO) > 0 && interestRate.compareTo(riskIntRate) <= 0,
                    String.format("借款利率非法, billNo:%s, interestRate:%s", loan.getBillNo(), interestRate));
        } else {
            loan.setInterestRate(riskIntRate);
        }

        return ExecuteStatus.CONTINUE;
    }


}
