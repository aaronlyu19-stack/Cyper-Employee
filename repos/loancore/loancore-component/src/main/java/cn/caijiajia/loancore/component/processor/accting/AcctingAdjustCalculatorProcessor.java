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

/**
 * 计提调整计算
 * AcctingAdjustCalculatorProcessor
 */
@Component
public class AcctingAdjustCalculatorProcessor extends BaseCommonProcessor<AcctingIncomeContext> {

    @Autowired
    private AcctingService acctingService;
    @Override
    protected ExecuteStatus doProcess(AcctingIncomeContext context) {
        TermDO thisTerm = context.getThisTerm();
        TermExtDO thisTermExt = context.getThisTermExt();
        // 计提计算基数(在贷本金)
        LoanDO loanDO = context.getLoanDO();
        // 计算计提金额
        int changeAcctingAmt =  context.getChangeAcctingAmt();
        if(changeAcctingAmt <= thisTermExt.getUnAcctingInt()){
            return ExecuteStatus.CONTINUE;
        }
        int adjustUnAcctingAmt = IntegerUtil.minus(changeAcctingAmt, thisTermExt.getUnAcctingInt());
        context.setAdjustUnAcctingAmt(adjustUnAcctingAmt);
        LoanBO loanBO = LoanQueryMapper.INSTANCE.convertLoan(loanDO);
        // 记录变更前分期快照
        TermBO thisTermBo = LoanQueryMapper.INSTANCE.convertTerm(thisTerm, thisTermExt);
        TermBO preTermBo = LoanQueryMapper.INSTANCE.convertTerm(thisTerm, thisTermExt);
        // 更新当前期计提金额
        thisTermBo.setAdjUnAcctingInt(IntegerUtil.minus(thisTermBo.getAdjUnAcctingInt(), adjustUnAcctingAmt));
        thisTermBo.setAdjAcctingInt(IntegerUtil.plus(thisTermBo.getAdjAcctingInt(), adjustUnAcctingAmt));

        LoanChangeBO loanChangeBO = acctingService.buildLoanChangeBo(loanBO, thisTermBo, preTermBo);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }


}
