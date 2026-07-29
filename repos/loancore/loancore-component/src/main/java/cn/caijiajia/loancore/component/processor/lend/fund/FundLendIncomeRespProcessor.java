package cn.caijiajia.loancore.component.processor.lend.fund;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 返回借据状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundLendIncomeRespProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private FundLoanQueryService loanQueryService;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final LoanBO loan = context.getLoan();
        final LoanFundDO loanDO = loanQueryService.findLoan(loan.getUid(), loan.getBillNo());
        final LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                .setLendStatus(loanDO.getLoanStatus().name())
                .setBillNo(loanDO.getBillNo())
                .setExtBizOrderId(loanDO.getExBizOrderId());
        context.setResult(lendIncomeResp);
        return ExecuteStatus.CONTINUE;
    }


}
