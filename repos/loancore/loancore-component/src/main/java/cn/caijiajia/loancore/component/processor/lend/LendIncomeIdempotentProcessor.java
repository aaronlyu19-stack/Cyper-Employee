package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanRegStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 放款入账幂等检查组件
 * 检查放款流水号是否重复,如果重复构建幂等响应
 * 1.放款中和放款失败,返回loanReg状态
 * 2.放款成功,返回loan状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendIncomeIdempotentProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private LoanQueryService loanQueryService;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
        LoanRegDO loanReg = loanQueryService.findLoanReg(loanBO.getUid(), loanBO.getExBizOrderId());
        if (loanReg == null) {
            final LoanRegDO loanRegByBillNo = loanQueryService.findAddLoanReg(loanBO.getUid(), loanBO.getBillNo());
            ExceptionUtils.checkArgument(loanRegByBillNo == null, ErrorResponseEnum.LEND_ORDER_HAS_EXIST);
        }
        if (loanReg != null) {
            final LoanRegStatus loanRegStatus = loanReg.getLoanRegStatus();
            if (LoanRegStatus.S.equals(loanRegStatus)) {
                final LoanDO loan = ObjectUtil.getWithoutNull(loanQueryService.findLoan(loanBO.getUid(), loanReg.getBillNo()), ErrorResponseEnum.LOAN_NOT_EXIST);
                final LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                        .setLendStatus(loan.getLoanStatus().name())
                        .setBillNo(loan.getBillNo())
                        .setExtBizOrderId(loan.getExBizOrderId());
                context.setResult(lendIncomeResp);
            } else {
                final LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                        .setLendStatus(loanRegStatus.name())
                        .setBillNo(loanReg.getBillNo())
                        .setExtBizOrderId(loanReg.getExBizOrderId());
                context.setResult(lendIncomeResp);
            }
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

}
