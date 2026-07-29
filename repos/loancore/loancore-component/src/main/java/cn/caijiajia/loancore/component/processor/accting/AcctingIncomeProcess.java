package cn.caijiajia.loancore.component.processor.accting;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 计提入账
 * @description: AcctingIncomeProcess
 * @author: zfl
 * @create: 2026-01-04 15:02
 **/
@Component
public class AcctingIncomeProcess extends BaseCommonProcessor<AcctingIncomeContext> {

    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LedgerManager ledgerManager;
    @Override
    protected ExecuteStatus doProcess(AcctingIncomeContext context) {

        LoanDO loanDO = context.getLoanDO();
        List<TermDO> termDOList = context.getTermDOList();
        List<TermExtDO> termExtDOList = context.getTermExtDOList();
        TermDO thisTerm = context.getThisTerm();
        TermExtDO thisTermExt = context.getThisTermExt();
        // 记录变更前借据分期快照
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
        TermDO preTermDO = LoanQueryMapper.INSTANCE.snapshotTermDO(thisTerm);
        TermExtDO preTermExtDO = LoanQueryMapper.INSTANCE.snapshotTermExtDO(thisTermExt);
        // 计提数据更新
        Map<String, TermExtDO> termExtDOMap = termExtDOList.stream()
                .collect(Collectors.toMap(TermExtDO::getTermId, termExtDO -> termExtDO));
        loanCodeOperationService.updateLoanAndTermByLoanCode(context.getBusinessDate(),context.getLoanCodeDOS(),
                context.getLoanCodeConfigMap(), loanDO, termDOList,termExtDOMap);
        // 更新借据变更序列号
        LedgerSeqDO ledgerSeqDO = context.getCurrentLedgerSeqMap().get(thisTerm.getBillNo());
        LedgerManager.plusEventId(ledgerSeqDO);
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(
                context.getBizSerial() ,
                LoanEventEnum.ACCTING,
                preLoanDO,
                loanDO,
                ledgerSeqDO,
                Lists.newArrayList(thisTerm.getTermNo()),
                LocalDate.now()
        );
        // 创建分期日志记录
        final TermLogDO termLogDO = ledgerManager.generateTermLog(loanLog, preTermDO,
                thisTerm, null, preTermExtDO, thisTermExt);
        // 创建分期扩展日志记录
        TermExtLogDO termExtLogDO = ledgerManager.generateTermExtLog(preTermExtDO, thisTermExt, termLogDO);

        CutDayResult cutDayResult = CutDayResult.builder()
                .loanCodeDOS(context.getLoanCodeDOS())
                .loanLogDO(loanLog)
                .termLogDOS(Lists.newArrayList(termLogDO))
                .termExtLogDOList(Lists.newArrayList(termExtLogDO))
                .build();
        context.setCutDayResult(cutDayResult);
        return ExecuteStatus.CONTINUE;
    }
}
