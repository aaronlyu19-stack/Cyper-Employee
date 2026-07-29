package cn.caijiajia.loancore.component.processor.logincome.forward;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.manager.LoanSyncManager;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 逾期结转数据保存处理器
 * 专门负责保存出账和逾期结转产生的额外log数据
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class LogShiftDataSaveProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private LoanSyncManager loanSyncManager;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 构建保存对象
        LoanSaveDTO loanSaveDTO = new LoanSaveDTO()
                .setExBizOrderId(context.getPreLoanDO().getExBizOrderId())
                .setLoan(context.getPreLoanDO())
                .setTermList(context.getPreTermDOList())
                .setTermExtDOList(context.getPreTermExtDOList())
                .setAccountingCodeList(context.getLoanCodeDOS())
                .setLoanLog(context.getLoanLogDOs())
                .setTermLogList(context.getTermLogDOs())
                .setTermExtLogDOList(context.getTermExtLogDOList())
                .setLedgerSeq(context.getPreLedgerSeqDO())
                .setLoanExt(context.getLoanExtDO());

        // 保存借据及相关数据
        loanRepositoryProxy.saveLoan(loanSaveDTO);

        log.info("逾期结转数据保存完成");
        return ExecuteStatus.CONTINUE;
    }
}
