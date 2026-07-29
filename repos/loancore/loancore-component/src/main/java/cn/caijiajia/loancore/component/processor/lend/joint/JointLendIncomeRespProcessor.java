package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.JointSubLoan;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendIncomeContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/14 10:24 AM
 */
@Component
public class JointLendIncomeRespProcessor extends BaseLendProcessor<JointLendIncomeContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    
    @Override
    protected ExecuteStatus doProcess(JointLendIncomeContext jointContext) {
        LoanBO loan = jointContext.getLoan();
        LoanDO loanDO = loanQueryService.findLoan(loan.getUid(), loan.getBillNo());
        List<SubLoanDO> subLoanDOList =loanQueryService.findSubLoanByMainBill(loan.getUid(), loan.getBillNo());
        ExceptionUtils.checkNotEmpty(subLoanDOList, ErrorResponseEnum.LEND_JOINT_LOAN_SUB_INFO_ERROR);
        List<JointSubLoan> jointSubLoans = subLoanDOList.stream().map(subLoanDO -> JointSubLoan.builder()
                .subBillNo(subLoanDO.getSubBillNo()).subAssetId(subLoanDO.getAssetId()).build()).collect(Collectors.toList());
        LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                .setLendStatus(loanDO.getLoanStatus().name())
                .setBillNo(loanDO.getBillNo())
                .setJointSubLoans(jointSubLoans)
                .setExtBizOrderId(loanDO.getExBizOrderId());
        jointContext.setResult(lendIncomeResp);
        return ExecuteStatus.CONTINUE;
    }
}
