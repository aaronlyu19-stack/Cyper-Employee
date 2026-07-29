package cn.caijiajia.loancore.component.processor.accting;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * AcctingIncomeCheckProcessor
 */
@Component
public class AcctingIncomeCheckProcessor extends BaseCommonProcessor<AcctingIncomeContext> {
    @Autowired
    private AcctingService acctingService;
    @Override
    protected ExecuteStatus doProcess(AcctingIncomeContext context) {
        // 找到借据当前期
        LoanDO loanDO = context.getLoanDO();
        LocalDate bizDate = context.getBusinessDate();
        List<TermExtDO> termExtDOList = context.getTermExtDOList();
        TermDO thisTerm = acctingService.getThisTerm(context.getTermDOList(), bizDate);
        context.setThisTerm(thisTerm);
        if (thisTerm == null) {
            return ExecuteStatus.STOP;
        }
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termExtDOList), String.format("用户:%s, 借据:%s, 借据前期扩展信息不能为空",
                loanDO.getUid(), loanDO.getBillNo()));
        Optional<TermExtDO> first = termExtDOList.stream()
                .filter(termExtDO -> termExtDO.getTermId().equals(thisTerm.getTermId())).findFirst();
        TermExtDO thisTermExt = first.orElseThrow(() -> new RuntimeException("获取当前期失败"));
        context.setThisTermExt(thisTermExt);
        // 借据当前期计算更新
        acctingService.updateLoanThisTermDate(thisTerm, loanDO);
        /*
        跳出计提处理：
        1. 无当前期
        2. 当前期已结束
        3. 当前期处在还款锁定中
        4. 应还金额已全部计提
         */
        if (thisTerm.getTermStatus().isEnd()
                || thisTermExt.getOriUnAcctingInt() == 0
                || Indicator.isTrue(thisTerm.getPayFlag())) {
            return ExecuteStatus.STOP;
        }
        // 计息天数
        int usedDays = acctingService.getCalcInterestDays(bizDate, thisTerm, loanDO, context.getTermDOList());
        context.setUsedDays(usedDays);
        if (usedDays <= 0) {// 防止当日重跑或者跑历史天数日切，理论上不会出现，先做忽略处理
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }
}
