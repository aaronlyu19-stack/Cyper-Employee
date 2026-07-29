package cn.caijiajia.loancore.component.processor.accting;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 计提计算
 * AcctingGenerateLoanChangeBoProcessor
 */
@Component
public class AcctingCalculatorProcessor extends BaseCommonProcessor<AcctingIncomeContext> {

    @Autowired
    private AcctingService acctingService;
    @Override
    protected ExecuteStatus doProcess(AcctingIncomeContext context) {
        TermDO thisTerm = context.getThisTerm();
        TermExtDO thisTermExt = context.getThisTermExt();
        LocalDate bizDate = context.getBusinessDate();
        int usedDays = context.getUsedDays();
        // 计提计算基数(在贷本金)
        int acctCalcAmt = context.getTermDOList().stream()
                .filter(termDO -> IntegerUtil.compare(termDO.getTermNo(), thisTerm.getTermNo()) >= 0)
                .mapToInt(TermDO::getUnpaidPrin).sum();
        LoanDO loanDO = context.getLoanDO();
        // 计算计提金额
        int changeAcctingAmt =  acctingService.calcAcctingNoGuaAmt(bizDate, acctCalcAmt, loanDO.getIntRate(), usedDays, thisTerm, context.getLoanExtDO(), thisTermExt);
        if (changeAcctingAmt == 0) {
            return ExecuteStatus.STOP;
        }
        context.setChangeAcctingAmt(changeAcctingAmt);
        LoanBO loanBO = LoanQueryMapper.INSTANCE.convertLoan(loanDO);
        // 记录变更前分期快照
        TermBO thisTermBo = LoanQueryMapper.INSTANCE.convertTerm(thisTerm, thisTermExt);
        TermBO preTermBo = LoanQueryMapper.INSTANCE.convertTerm(thisTerm, thisTermExt);
        // 更新当前期计提金额
        thisTermBo.setAcctingInterest(IntegerUtil.sum(thisTermBo.getAcctingInterest(), changeAcctingAmt));
        thisTermBo.setUnAcctingInterest(IntegerUtil.minus(thisTermBo.getUnAcctingInterest(), changeAcctingAmt));
        loanDO.setLastAcctingDate(bizDate);

        LoanChangeBO loanChangeBO = acctingService.buildLoanChangeBo(loanBO, thisTermBo, preTermBo);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }


}
