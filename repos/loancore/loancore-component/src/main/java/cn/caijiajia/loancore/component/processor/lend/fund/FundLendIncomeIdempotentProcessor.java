package cn.caijiajia.loancore.component.processor.lend.fund;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 放款入账幂等检查组件
 * 1.放款成功,返回loanFund状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundLendIncomeIdempotentProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private FundLoanQueryService fundLoanQueryService;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
        final LoanFundDO loanFund = fundLoanQueryService.findLoanFund(loanBO.getUid(), loanBO.getBillNo());
        if (loanFund != null) {
            final LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                    .setLendStatus(loanFund.getLoanStatus().name())
                    .setBillNo(loanFund.getBillNo())
                    .setExtBizOrderId(loanFund.getExBizOrderId());
            context.setResult(lendIncomeResp);
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

}
