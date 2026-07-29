package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 根据放款申请时生成的业务对象和放款tc,保存借据相关对象
 *  * 1.生成贷款订单支付流水(cls_order)
 *  * 2.生成贷款登记信息(cls_loan_reg)
 *  * 3.生成贷款定价及费用定价(cls_loan_def)
 *  * 4.信贷账户account检查 todo
 * 借据相关: loan, loan_ext, term, term_ext
 * 台账相关: loan_log, term_log
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendIncomeProcessor extends BaseLendProcessor<LendIncomeContext> {
    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private LendUtilService lendUtilService;
    @Autowired
    private LedgerManager ledgerManager;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(context.getLoan().getUid(), context.getLoan().getBillNo());
        LoanSaveDTO loanSaveDTO = lendUtilService.transferIncomeObj(context, ledgerSeq);
        loanRepositoryProxy.saveLoan(loanSaveDTO);
        return ExecuteStatus.CONTINUE;
    }


}
